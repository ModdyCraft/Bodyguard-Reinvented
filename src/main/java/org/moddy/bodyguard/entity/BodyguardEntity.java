package org.moddy.bodyguard.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.CrossbowAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.api.BodyguardRegistry;
import org.moddy.bodyguard.api.BodyguardType;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.data.BodyguardTrackerData;
import org.moddy.bodyguard.entity.util.BodyguardDeathHandler;
import org.moddy.bodyguard.entity.util.BodyguardDismantleHandler;
import org.moddy.bodyguard.entity.util.BodyguardGoalHandler;
import org.moddy.bodyguard.entity.util.BodyguardRegenHandler;
import org.moddy.bodyguard.entity.util.BodyguardWeaponHandler;
import org.moddy.bodyguard.menu.BodyguardMenu;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;

public class BodyguardEntity extends TamableAnimal implements CrossbowAttackMob {

    private static final EntityDataAccessor<String> DATA_TYPE_ID =
            SynchedEntityData.defineId(BodyguardEntity.class, EntityDataSerializers.STRING);

    private static final EntityDataAccessor<Integer> DATA_MODE_ID =
            SynchedEntityData.defineId(BodyguardEntity.class, EntityDataSerializers.INT);

    private static final EntityDataAccessor<Boolean> DATA_CHARGING_CROSSBOW =
            SynchedEntityData.defineId(BodyguardEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDataAccessor<Boolean> DATA_CHARGING_TRIDENT =
            SynchedEntityData.defineId(BodyguardEntity.class, EntityDataSerializers.BOOLEAN);

    private static final EntityDimensions SITTING_DIMENSIONS =
            EntityDimensions.scalable(0.6F, 1.325F).withEyeHeight(1.025F);

    private static final Identifier SHIELD_SLOW_MODIFIER_ID =
            Identifier.fromNamespaceAndPath(Bodyguard.MODID, "shield_blocking_slowdown");

    private static final AttributeModifier SHIELD_SLOW_MODIFIER = new AttributeModifier(
            SHIELD_SLOW_MODIFIER_ID,
            -0.35D,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
    );

    private static final double PATROL_ENGAGE_RADIUS_SQR = 14.0D * 14.0D;

    private int regenTimer = 0;
    private boolean registeredInTracker = false;
    private int shieldDisableTicks = 0;
    private int shieldGuardTicks = 0;
    private int shieldRecastCooldown = 0;
    private int lowHealthParticleTicks = 0;
    private @Nullable BlockPos guardHome;
    private final Set<UUID> guiViewers = new HashSet<>();

    public BodyguardEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
    }

    @Override
    protected @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        if (pose == Pose.SITTING) {
            return SITTING_DIMENSIONS;
        }
        return super.getDefaultDimensions(pose);
    }

    @Override
    protected @NotNull Component getTypeName() {
        return Component.translatable(this.getBodyguardType().getTranslationKey());
    }

    @Override
    public boolean fireImmune() {
        return this.getBodyguardType().isFireImmune() || super.fireImmune();
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, @NotNull DamageSource damageSource) {
        if (this.getBodyguardType().isFallDamageImmune()) {
            return false;
        }
        return super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
    }

    @Override
    public boolean doHurtTarget(@NotNull ServerLevel level, @NotNull Entity target) {
        boolean hit = super.doHurtTarget(level, target);
        if (hit && target instanceof LivingEntity livingTarget) {
            this.getBodyguardType().getBehavior().onAttack(this, livingTarget, level);
        }
        return hit;
    }

    @Override
    public boolean hurtServer(@NotNull ServerLevel level, @NotNull DamageSource source, float amount) {
        if (BodyguardConfig.PREVENT_FRIENDLY_FIRE.get() && isAlliedAttacker(source.getEntity())) {
            return false;
        }

        if (!this.getBodyguardType().getBehavior().onHurt(this, source, amount, level)) {
            return false;
        }

        boolean wasBlocking = this.isBlocking();
        ItemStack blockingItem = wasBlocking ? this.getItemBlockingWith() : null;
        boolean hadTotemInOffhand = this.getOffhandItem().is(Items.TOTEM_OF_UNDYING);

        boolean hurt = super.hurtServer(level, source, amount);

        // Avisar al dueño si un Tótem de Inmortalidad salvó al guardaespaldas
        if (hadTotemInOffhand && !this.getOffhandItem().is(Items.TOTEM_OF_UNDYING) && this.isAlive()) {
            if (this.getOwner() instanceof Player ownerPlayer) {
                ownerPlayer.sendOverlayMessage(Component.translatable("message.bodyguard.totem_saved", this.getDisplayName()));
            }
        }

        if (wasBlocking) {
            float disableSeconds = source.getDirectEntity() instanceof LivingEntity attacker
                    ? attacker.getSecondsToDisableBlocking()
                    : 0.0F;
            if (disableSeconds > 0.0F && blockingItem != null) {
                BlocksAttacks blocksAttacks = blockingItem.get(DataComponents.BLOCKS_ATTACKS);
                float scale = blocksAttacks != null ? blocksAttacks.disableCooldownScale() : 1.0F;
                int cooldown = Math.round(disableSeconds * scale * 20.0F);
                this.shieldDisableTicks = Math.max(cooldown, 20);
                this.shieldGuardTicks = 0;
                this.stopUsingItem();
            } else if (!hurt) {
                // Golpe bloqueado con éxito: abrir rápidamente ventana de contraataque
                this.shieldGuardTicks = Math.min(this.shieldGuardTicks, 4);
                this.shieldRecastCooldown = 12;
            }
        } else if (hurt && this.canUseShield() && source.getEntity() instanceof LivingEntity) {
            // Reaccionar levantando el escudo tras recibir un golpe
            boolean lowHealth = this.getHealth() < this.getMaxHealth() * 0.45F;
            this.shieldGuardTicks = Math.max(this.shieldGuardTicks, lowHealth ? 26 : 16);
        }

        return hurt;
    }

    public @Nullable InteractionHand getShieldHand() {
        if (this.getOffhandItem().has(DataComponents.BLOCKS_ATTACKS)) {
            return InteractionHand.OFF_HAND;
        }
        if (this.getMainHandItem().has(DataComponents.BLOCKS_ATTACKS)) {
            return InteractionHand.MAIN_HAND;
        }
        return null;
    }

    public boolean hasShield() {
        return getShieldHand() != null;
    }

    public boolean canUseShield() {
        return hasShield() && this.shieldDisableTicks <= 0;
    }

    public boolean isUsingShield() {
        return this.isUsingItem() && this.getUseItem().has(DataComponents.BLOCKS_ATTACKS);
    }

    public boolean shouldHoldShieldInMelee() {
        return this.shieldGuardTicks > 0 && this.canUseShield();
    }

    public void onMeleeAttackPerformed() {
        if (this.canUseShield() && this.shieldRecastCooldown <= 0) {
            boolean lowHealth = this.getHealth() < this.getMaxHealth() * 0.45F;
            this.shieldGuardTicks = lowHealth ? 24 : 15;
            this.shieldRecastCooldown = lowHealth ? 26 : 32;
        }
    }

    public boolean isHoldingRangedWeapon() {
        return BodyguardWeaponHandler.isRangedWeapon(this.getMainHandItem());
    }

    public boolean isChargingCrossbow() {
        return this.entityData.get(DATA_CHARGING_CROSSBOW);
    }

    @Override
    public void setChargingCrossbow(boolean isCharging) {
        this.entityData.set(DATA_CHARGING_CROSSBOW, isCharging);
    }

    @Override
    public void onCrossbowAttackPerformed() {
        this.noActionTime = 0;
    }

    @Override
    public @NotNull ItemStack getProjectile(@NotNull ItemStack weaponStack) {
        return new ItemStack(Items.ARROW);
    }

    @Override
    public void performRangedAttack(@NotNull LivingEntity target, float power) {
        if (this.isHolding(stack -> stack.getItem() instanceof CrossbowItem)) {
            this.performCrossbowAttack(this, 1.6F);
            return;
        }

        InteractionHand bowHand = ProjectileUtil.getWeaponHoldingHand(this, item -> item instanceof BowItem);
        ItemStack bowStack = this.getItemInHand(bowHand);
        ItemStack arrowStack = this.getProjectile(bowStack);
        AbstractArrow arrow = ProjectileUtil.getMobArrow(this, arrowStack, power, bowStack);
        if (bowStack.getItem() instanceof BowItem bow) {
            arrow = bow.customArrow(arrow);
        }

        double xd = target.getX() - this.getX();
        double yd = target.getY(0.3333333333333333D) - arrow.getY();
        double zd = target.getZ() - this.getZ();
        double distanceToTarget = Math.sqrt(xd * xd + zd * zd);

        if (this.level() instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileUsingShoot(
                    arrow,
                    serverLevel,
                    arrowStack,
                    xd,
                    yd + distanceToTarget * arrow.getTrajectoryCorrectionFactor(),
                    zd,
                    1.6F,
                    this.rangedAttackUncertainty(serverLevel)
            );
        }

        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    public boolean isChargingTrident() {
        return this.entityData.get(DATA_CHARGING_TRIDENT);
    }

    public void setChargingTrident(boolean charging) {
        this.entityData.set(DATA_CHARGING_TRIDENT, charging);
    }

    public void throwTridentAt(@NotNull LivingEntity target) {
        ItemStack mainHand = this.getMainHandItem();
        ItemStack tridentCopy = mainHand.is(Items.TRIDENT) ? mainHand.copy() : new ItemStack(Items.TRIDENT);
        ThrownTrident trident = new ThrownTrident(this.level(), this, tridentCopy);
        trident.pickup = AbstractArrow.Pickup.DISALLOWED;

        double xd = target.getX() - this.getX();
        double yd = target.getY(0.3333333333333333D) - trident.getY();
        double zd = target.getZ() - this.getZ();
        double distanceToTarget = Math.sqrt(xd * xd + zd * zd);

        if (this.level() instanceof ServerLevel serverLevel) {
            Projectile.spawnProjectileUsingShoot(
                    trident,
                    serverLevel,
                    tridentCopy,
                    xd,
                    yd + distanceToTarget * trident.getTrajectoryCorrectionFactor(),
                    zd,
                    1.6F,
                    this.rangedAttackUncertainty(serverLevel)
            );
        }

        this.playSound(SoundEvents.DROWNED_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    @Override
    public void thunderHit(@NotNull ServerLevel level, @NotNull LightningBolt lightningBolt) {
        if (this.getBodyguardType().getBehavior().onThunderHit(this, level, lightningBolt)) {
            return;
        }
        super.thunderHit(level, lightningBolt);
    }

    public @Nullable BlockPos getGuardHome() {
        return this.guardHome;
    }

    public void setGuardHome(@Nullable BlockPos pos) {
        this.guardHome = pos != null ? pos.immutable() : null;
    }

    public boolean isWithinPatrolRange(LivingEntity target) {
        if (this.getMode() != BodyguardMode.PATROL || this.guardHome == null) {
            return true;
        }
        return target.distanceToSqr(Vec3.atBottomCenterOf(this.guardHome)) <= PATROL_ENGAGE_RADIUS_SQR;
    }

    private boolean isAlliedAttacker(@Nullable Entity attacker) {
        if (attacker == null) {
            return false;
        }
        if (attacker instanceof LivingEntity living && this.isOwnedBy(living)) {
            return true;
        }
        EntityReference<LivingEntity> myOwner = this.getOwnerReference();
        if (myOwner != null && attacker instanceof TamableAnimal otherTamable) {
            EntityReference<LivingEntity> otherOwner = otherTamable.getOwnerReference();
            return otherOwner != null && myOwner.getUUID().equals(otherOwner.getUUID());
        }
        return false;
    }

    @Override
    public boolean canAttack(@NotNull LivingEntity target) {
        if (this.getMode() == BodyguardMode.PASSIVE) {
            return false;
        }
        if (isAlliedAttacker(target)) {
            return false;
        }
        return super.canAttack(target);
    }

    @Override
    public boolean wantsToAttack(@NotNull LivingEntity target, @NotNull LivingEntity owner) {
        if (this.getMode() == BodyguardMode.PASSIVE) {
            return false;
        }
        if (target == owner || isAlliedAttacker(target)) {
            return false;
        }
        if (target instanceof Creeper && !BodyguardConfig.ATTACK_CREEPERS.get()) {
            return false;
        }
        return super.wantsToAttack(target, owner);
    }

    @Override
    public boolean wantsToPickUp(@NotNull ServerLevel level, @NotNull ItemStack stack) {
        if (this.isOrderedToSit() || this.getMode() == BodyguardMode.STAY) {
            return false;
        }
        if (BodyguardWeaponHandler.isOffhandGear(stack)) {
            return this.getOffhandItem().isEmpty();
        }
        return isArmor(stack) || BodyguardWeaponHandler.isWeapon(stack);
    }

    @Override
    public @NotNull EquipmentSlot getEquipmentSlotForItem(@NotNull ItemStack stack) {
        if (BodyguardWeaponHandler.isOffhandGear(stack)) {
            return EquipmentSlot.OFFHAND;
        }
        return super.getEquipmentSlotForItem(stack);
    }

    @Override
    protected boolean canReplaceCurrentItem(@NotNull ItemStack candidate, @NotNull ItemStack existing, @NotNull EquipmentSlot slot) {
        if (existing.isEmpty()) {
            return true;
        }

        if (slot == EquipmentSlot.OFFHAND) {
            return false;
        }

        if (BodyguardWeaponHandler.isWeapon(candidate) && BodyguardWeaponHandler.isWeapon(existing)) {
            double candidateScore = getWeaponScore(candidate);
            double existingScore = getWeaponScore(existing);
            return candidateScore > existingScore;
        }

        if (isArmor(candidate) && isArmor(existing)) {
            double candidateScore = getArmorScore(candidate, slot);
            double existingScore = getArmorScore(existing, slot);
            return candidateScore > existingScore;
        }

        return super.canReplaceCurrentItem(candidate, existing, slot);
    }

    private static boolean isArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    private double getWeaponScore(ItemStack stack) {
        double base = BodyguardWeaponHandler.isRangedWeapon(stack)
                ? 8.0D
                : getAttributeValue(stack, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
        return base + getEnchantmentScore(stack) * 1.5D;
    }

    private double getArmorScore(ItemStack stack, EquipmentSlot slot) {
        double armor = getAttributeValue(stack, slot, Attributes.ARMOR);
        double toughness = getAttributeValue(stack, slot, Attributes.ARMOR_TOUGHNESS);
        return armor + toughness * 1.5D + getEnchantmentScore(stack) * 1.5D;
    }

    private static double getEnchantmentScore(ItemStack stack) {
        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        if (enchantments.isEmpty()) {
            return 0.0D;
        }
        double score = 0.0D;
        for (var entry : enchantments.entrySet()) {
            score += entry.getIntValue();
        }
        return score;
    }

    private double getAttributeValue(ItemStack stack, EquipmentSlot slot, Holder<Attribute> attribute) {
        ItemAttributeModifiers modifiers = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        double total = 0.0D;

        for (var entry : modifiers.modifiers()) {
            if (entry.slot().test(slot) && entry.attribute().equals(attribute)) {
                total += entry.modifier().amount();
            }
        }
        return total;
    }

    public static AttributeSupplier.Builder createAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 6.0D)
                .add(Attributes.ARMOR, 4.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_TYPE_ID, BodyguardRegistry.IRON.getId().toString());
        builder.define(DATA_MODE_ID, BodyguardMode.FOLLOW.getId());
        builder.define(DATA_CHARGING_CROSSBOW, false);
        builder.define(DATA_CHARGING_TRIDENT, false);
    }

    /**
     * Returns this bodyguard's registered {@link BodyguardType} (built-in or addon-provided).
     */
    public @NotNull BodyguardType getBodyguardType() {
        return BodyguardRegistry.parseOrDefault(this.entityData.get(DATA_TYPE_ID));
    }

    /**
     * Assigns a {@link BodyguardType}, applying its base stats and default localized name.
     */
    public void setBodyguardType(@NotNull BodyguardType type) {
        this.entityData.set(DATA_TYPE_ID, type.getId().toString());
        this.applyTypeAttributes(type, true);
        this.setCustomName(Component.translatable(type.getTranslationKey()));
    }

    /**
     * Legacy compatibility helper for built-in {@link BodyguardVariant} values.
     * Prefer {@link #getBodyguardType()} for full addon support.
     */
    public BodyguardVariant getVariant() {
        int legacyId = this.getBodyguardType().getLegacyVariantId();
        return BodyguardVariant.byId(Math.max(0, legacyId));
    }

    /**
     * Legacy compatibility helper for built-in {@link BodyguardVariant} values.
     * Prefer {@link #setBodyguardType(BodyguardType)} for full addon support.
     */
    public void setVariant(BodyguardVariant variant) {
        this.setBodyguardType(BodyguardRegistry.fromVariant(variant));
    }

    public BodyguardMode getMode() {
        return BodyguardMode.byId(this.entityData.get(DATA_MODE_ID));
    }

    public void setMode(BodyguardMode mode) {
        BodyguardMode oldMode = this.getMode();
        this.entityData.set(DATA_MODE_ID, mode.getId());
        boolean shouldSit = mode == BodyguardMode.STAY;
        this.setOrderedToSit(shouldSit);
        this.setPose(shouldSit ? Pose.SITTING : Pose.STANDING);
        this.refreshDimensions();

        if (mode == BodyguardMode.PATROL) {
            this.setGuardHome(this.blockPosition());
        }
        if (shouldSit) {
            this.jumping = false;
            this.navigation.stop();
        }
        if (mode == BodyguardMode.PASSIVE || shouldSit) {
            this.setTarget(null);
        }
        if (this.level() instanceof ServerLevel && oldMode != mode) {
            this.getBodyguardType().getBehavior().onModeChanged(this, oldMode, mode);
        }
    }

    private void applyTypeAttributes(BodyguardType type, boolean resetHealth) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance armor = this.getAttribute(Attributes.ARMOR);
        AttributeInstance toughness = this.getAttribute(Attributes.ARMOR_TOUGHNESS);
        AttributeInstance knockbackRes = this.getAttribute(Attributes.KNOCKBACK_RESISTANCE);

        if (health != null) health.setBaseValue(type.getMaxHealth());
        if (damage != null) damage.setBaseValue(type.getAttackDamage());
        if (speed != null) speed.setBaseValue(type.getMovementSpeed());
        if (armor != null) armor.setBaseValue(type.getArmor());
        if (toughness != null) toughness.setBaseValue(type.getArmorToughness());
        if (knockbackRes != null) knockbackRes.setBaseValue(type.getKnockbackResistance());

        if (resetHealth) {
            this.setHealth((float) type.getMaxHealth());
        } else if (this.getHealth() > this.getMaxHealth()) {
            this.setHealth(this.getMaxHealth());
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        BodyguardGoalHandler.registerGoals(this);
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        // Reclamar guardaespaldas sin dueño (invocados con Spawn Egg o /summon)
        if (!this.isTame() && hand == InteractionHand.MAIN_HAND && player.getItemInHand(hand).isEmpty()) {
            if (this.level() instanceof ServerLevel serverLevel) {
                int maxBodyguards = BodyguardConfig.MAX_BODYGUARDS_PER_PLAYER.get();
                int activeCount = BodyguardTrackerData.get(serverLevel).getActiveCount(serverLevel, player.getUUID());
                if (activeCount >= maxBodyguards) {
                    player.sendOverlayMessage(Component.translatable("message.bodyguard.limit_reached", maxBodyguards));
                    return InteractionResult.SUCCESS;
                }
                this.tame(player);
                BodyguardTrackerData.get(serverLevel).register(player.getUUID(), this.getUUID());
                this.registeredInTracker = true;
                player.sendOverlayMessage(Component.translatable("message.bodyguard.claimed"));
            }
            return InteractionResult.SUCCESS;
        }

        // Hook personalizado de interacción para addons
        InteractionResult customInteract = this.getBodyguardType().getBehavior().onInteract(this, player, hand);
        if (customInteract != InteractionResult.PASS) {
            return customInteract;
        }

        InteractionResult healResult = BodyguardRegenHandler.tryManualHeal(this, player, hand);
        if (healResult != InteractionResult.PASS) {
            return healResult;
        }

        InteractionResult dismantleResult = BodyguardDismantleHandler.tryDismantle(this, player, hand);
        if (dismantleResult != InteractionResult.PASS) {
            return dismantleResult;
        }

        if (this.isOwnedBy(player) && hand == InteractionHand.MAIN_HAND) {
            // Shift + clic derecho abre la GUI de gestión (incluso sosteniendo armas o armaduras)
            if (player.isShiftKeyDown()) {
                if (player instanceof ServerPlayer serverPlayer) {
                    serverPlayer.openMenu(
                            new SimpleMenuProvider(
                                    (containerId, playerInv, p) -> new BodyguardMenu(containerId, playerInv, this),
                                    this.getDisplayName()
                            ),
                            buf -> buf.writeVarInt(this.getId())
                    );
                }
                return InteractionResult.SUCCESS;
            }

            // Clic derecho con mano vacía alterna el modo rápidamente
            if (player.getItemInHand(hand).isEmpty()) {
                if (!this.level().isClientSide()) {
                    BodyguardMode nextMode = this.getMode().next();
                    this.setMode(nextMode);
                    player.sendOverlayMessage(Component.translatable(nextMode.getTranslationKey()));
                }
                return InteractionResult.SUCCESS;
            }
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void die(@NotNull DamageSource damageSource) {
        if (this.level() instanceof ServerLevel serverLevel) {
            this.getBodyguardType().getBehavior().onDeath(this, damageSource, serverLevel);
        }
        unregisterFromTracker();
        BodyguardDeathHandler.handleDeath(this, damageSource);
        super.die(damageSource);
    }

    @Override
    public void remove(@NotNull RemovalReason reason) {
        if (reason.shouldDestroy()) {
            unregisterFromTracker();
        }
        super.remove(reason);
    }

    public void unregisterFromTracker() {
        if (this.level() instanceof ServerLevel serverLevel) {
            EntityReference<LivingEntity> ownerRef = this.getOwnerReference();
            if (ownerRef != null) {
                BodyguardTrackerData.get(serverLevel).unregister(ownerRef.getUUID(), this.getUUID());
            } else {
                BodyguardTrackerData.get(serverLevel).unregister(this.getUUID());
            }
            this.registeredInTracker = false;
        }
    }

    public void openGuiFor(Player player) {
        this.guiViewers.add(player.getUUID());
        this.navigation.stop();
        this.jumping = false;
    }

    public void closeGuiFor(Player player) {
        this.guiViewers.remove(player.getUUID());
    }

    public boolean isGuiOpen() {
        return !this.guiViewers.isEmpty();
    }

    public @Nullable Player getGuiViewer() {
        if (this.guiViewers.isEmpty()) {
            return null;
        }
        for (UUID viewerId : this.guiViewers) {
            Player player = this.level().getPlayerByUUID(viewerId);
            if (player != null) {
                return player;
            }
        }
        return null;
    }

    private void pruneGuiViewers(ServerLevel serverLevel) {
        if (this.guiViewers.isEmpty()) {
            return;
        }
        Iterator<UUID> it = this.guiViewers.iterator();
        while (it.hasNext()) {
            UUID id = it.next();
            Player player = serverLevel.getPlayerByUUID(id);
            if (player == null
                    || !player.isAlive()
                    || !(player.containerMenu instanceof BodyguardMenu menu)
                    || menu.getBodyguard() != this) {
                it.remove();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();

        // Sincronizar pose/hitbox de sentado tanto en cliente como en servidor
        Pose desiredPose = this.isOrderedToSit() ? Pose.SITTING : Pose.STANDING;
        if (this.getPose() != desiredPose && this.isAlive() && !this.isSleeping()) {
            this.setPose(desiredPose);
            this.refreshDimensions();
        }

        if (this.level().isClientSide()) {
            if (this.isAlive()) {
                this.getBodyguardType().getBehavior().onClientTick(this);
            }
            return;
        }

        if (this.level() instanceof ServerLevel serverLevel) {
            pruneGuiViewers(serverLevel);

            if (!this.registeredInTracker && this.isAlive()) {
                EntityReference<LivingEntity> ownerRef = this.getOwnerReference();
                if (ownerRef != null) {
                    UUID ownerId = ownerRef.getUUID();
                    BodyguardTrackerData.get(serverLevel).register(ownerId, this.getUUID());
                    this.registeredInTracker = true;
                }
            }

            if (this.shieldDisableTicks > 0) {
                this.shieldDisableTicks--;
                if (this.isUsingShield()) {
                    this.stopUsingItem();
                }
            }
            if (this.shieldGuardTicks > 0) {
                this.shieldGuardTicks--;
            }
            if (this.shieldRecastCooldown > 0) {
                this.shieldRecastCooldown--;
            }
            if (this.isUsingShield() && !this.hasShield()) {
                this.stopUsingItem();
            }

            // Ralentización realista al avanzar con el escudo levantado
            updateShieldSlowdownModifier();

            // Hook de comportamiento personalizado en cada tick de servidor
            if (this.isAlive()) {
                this.getBodyguardType().getBehavior().onTick(this, serverLevel);
            }

            // Indicador visual sutil cuando tiene poca vida (< 30%)
            if (this.isAlive() && this.getHealth() < this.getMaxHealth() * 0.30F) {
                this.lowHealthParticleTicks++;
                if (this.lowHealthParticleTicks >= 18) {
                    this.lowHealthParticleTicks = 0;
                    serverLevel.sendParticles(
                            ParticleTypes.SMOKE,
                            this.getX(),
                            this.getY() + this.getBbHeight() * 0.7D,
                            this.getZ(),
                            2,
                            0.25D,
                            0.2D,
                            0.25D,
                            0.01D
                    );
                }
            } else {
                this.lowHealthParticleTicks = 0;
            }
        }

        this.regenTimer = BodyguardRegenHandler.handleRegeneration(this, this.regenTimer);
    }

    private void updateShieldSlowdownModifier() {
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) {
            return;
        }
        boolean shouldSlow = this.isUsingShield();
        boolean hasModifier = speed.hasModifier(SHIELD_SLOW_MODIFIER_ID);
        if (shouldSlow && !hasModifier) {
            speed.addTransientModifier(SHIELD_SLOW_MODIFIER);
        } else if (!shouldSlow && hasModifier) {
            speed.removeModifier(SHIELD_SLOW_MODIFIER_ID);
        }
    }

    @Override
    protected @Nullable SoundEvent getHurtSound(@NotNull DamageSource source) {
        return this.getBodyguardType().getHurtSound();
    }

    @Override
    protected @Nullable SoundEvent getDeathSound() {
        return this.getBodyguardType().getDeathSound();
    }

    @Override
    protected void playStepSound(@NotNull BlockPos pos, @NotNull BlockState blockState) {
        this.playSound(this.getBodyguardType().getStepSound(), 0.45F, 1.0F);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);
        BodyguardType type = this.getBodyguardType();
        output.putString("BodyguardType", type.getId().toString());
        output.putInt("Variant", type.getLegacyVariantId());
        output.putInt("Mode", this.getMode().getId());
        output.putInt("RegenTimer", this.regenTimer);
        if (this.guardHome != null) {
            output.putBoolean("HasGuardHome", true);
            output.putInt("GuardHomeX", this.guardHome.getX());
            output.putInt("GuardHomeY", this.guardHome.getY());
            output.putInt("GuardHomeZ", this.guardHome.getZ());
        } else {
            output.putBoolean("HasGuardHome", false);
        }
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);
        String savedTypeId = input.getStringOr("BodyguardType", "");
        BodyguardType type = !savedTypeId.isEmpty()
                ? BodyguardRegistry.parseOrDefault(savedTypeId)
                : BodyguardRegistry.byLegacyId(input.getIntOr("Variant", BodyguardVariant.IRON.getId()));

        this.entityData.set(DATA_TYPE_ID, type.getId().toString());
        this.applyTypeAttributes(type, false);
        if (!this.hasCustomName()) {
            this.setCustomName(Component.translatable(type.getTranslationKey()));
        }

        int defaultModeId = this.isOrderedToSit() ? BodyguardMode.STAY.getId() : BodyguardMode.FOLLOW.getId();
        BodyguardMode mode = BodyguardMode.byId(input.getIntOr("Mode", defaultModeId));
        this.entityData.set(DATA_MODE_ID, mode.getId());
        boolean shouldSit = mode == BodyguardMode.STAY;
        this.setOrderedToSit(shouldSit);
        this.setPose(shouldSit ? Pose.SITTING : Pose.STANDING);
        this.refreshDimensions();

        if (input.getBooleanOr("HasGuardHome", false)) {
            this.guardHome = new BlockPos(
                    input.getIntOr("GuardHomeX", this.blockPosition().getX()),
                    input.getIntOr("GuardHomeY", this.blockPosition().getY()),
                    input.getIntOr("GuardHomeZ", this.blockPosition().getZ())
            );
        } else {
            this.guardHome = mode == BodyguardMode.PATROL ? this.blockPosition() : null;
        }

        this.regenTimer = Math.max(0, input.getIntOr("RegenTimer", 0));
    }

    @Override
    public boolean isFood(@NotNull ItemStack stack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob otherParent) {
        return null;
    }
}
