package org.moddy.bodyguard.entity;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.entity.util.BodyguardArmorHandler;
import org.moddy.bodyguard.entity.util.BodyguardDeathHandler;
import org.moddy.bodyguard.entity.util.BodyguardDismantleHandler;
import org.moddy.bodyguard.entity.util.BodyguardWeaponHandler;

public class BodyguardEntity extends TamableAnimal {

    private static final EntityDataAccessor<Integer> DATA_VARIANT_ID =
            SynchedEntityData.defineId(BodyguardEntity.class, EntityDataSerializers.INT);

    public BodyguardEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
    }

    // 1. Inmunidad al Fuego (Lava, Fuego, Bloques de Magma)
    @Override
    public boolean fireImmune() {
        // Si la variante actual tiene la propiedad fireImmune en true, es inmune al fuego
        if (this.getVariant().isFireImmune()) {
            return true;
        }
        return super.fireImmune();
    }

    // 2. Inmunidad al Daño por Caída
    @Override
    public boolean causeFallDamage(float fallDistance, float damageMultiplier, @NotNull DamageSource damageSource) {
        // Si isFallDamage() devuelve false (o si la variante previene el daño de caída), cancelamos el daño
        if (!this.getVariant().isFallDamage()) {
            return false;
        }
        return super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
    }

    // 2. Definir qué tipos de ítems acepta (Espadas y Armaduras)
    @Override
    public boolean wantsToPickUp(@NotNull ItemStack stack) {
        // Si la entidad está sentada, opcionalmente podrías retornar false para que no recoja del suelo
        if (this.isOrderedToSit()) {
            return false;
        }

        // Acepta herramientas/armas y piezas de armadura
        return stack.getItem() instanceof ArmorItem || stack.getItem() instanceof SwordItem;
    }

    @Override
    protected boolean canReplaceCurrentItem(@NotNull ItemStack candidate, @NotNull ItemStack existing) {
        if (existing.isEmpty()) {
            return true;
        }

        // 1. Comparativa de Espadas (Daño de ataque)
        if (candidate.getItem() instanceof SwordItem && existing.getItem() instanceof SwordItem) {
            double candidateDamage = getAttributeValue(candidate, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
            double existingDamage = getAttributeValue(existing, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
            return candidateDamage > existingDamage;
        }

        // 2. Comparativa de Armaduras (Defensa)
        if (candidate.getItem() instanceof ArmorItem candidateArmor && existing.getItem() instanceof ArmorItem) {
            EquipmentSlot slot = candidateArmor.getEquipmentSlot();
            double candidateArmorDef = getAttributeValue(candidate, slot, Attributes.ARMOR);
            double existingArmorDef = getAttributeValue(existing, slot, Attributes.ARMOR);
            return candidateArmorDef > existingArmorDef;
        }

        return super.canReplaceCurrentItem(candidate, existing);
    }

    // Método auxiliar para obtener el valor numérico de un atributo de cualquier ItemStack en 1.21.1
    private double getAttributeValue(ItemStack stack, EquipmentSlot slot, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
        var modifiers = stack.getItem().getDefaultAttributeModifiers(stack);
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
                .add(Attributes.ARMOR, 4.0D);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_VARIANT_ID, BodyguardVariant.IRON.getId());
    }

    public BodyguardVariant getVariant() {
        return BodyguardVariant.byId(this.entityData.get(DATA_VARIANT_ID));
    }

    public void setVariant(BodyguardVariant variant) {
        this.entityData.set(DATA_VARIANT_ID, variant.getId());
        this.applyVariantAttributes(variant);
    }

    private void applyVariantAttributes(BodyguardVariant variant) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance armor = this.getAttribute(Attributes.ARMOR);

        if (health != null) health.setBaseValue(variant.getMaxHealth());
        if (damage != null) damage.setBaseValue(variant.getAttackDamage());
        if (speed != null) speed.setBaseValue(variant.getMovementSpeed());
        if (armor != null) armor.setBaseValue(variant.getArmor());

        this.setHealth((float) variant.getMaxHealth());
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();

        // --- GOALS DE ACCIÓN ---
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new SitWhenOrderedToGoal(this));
        this.goalSelector.addGoal(3, new MeleeAttackGoal(this, 1.2D, true));

        // Seguir al dueño manteniendo distancia (Min: 3.0 bloques, Máx: 10.0 bloques)
        this.goalSelector.addGoal(4, new FollowOwnerGoal(this, 1.0D, 3.0F, 10.0F));

        this.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(this, 1.0D));
        this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(7, new RandomLookAroundGoal(this));

        // --- TARGET SELECTOR (OBJETIVOS DE ATAQUE) ---
        // 1. Defender al dueño si alguien lo ataca
        this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
        // 2. Atacar a lo que el dueño esté atacando
        this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
        // 3. Defenderse si la entidad es atacada
        // this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
        // 4. Atacar automáticamente mobs hostiles (Monstruos/Enemy) cercanos
        this.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(this, LivingEntity.class, 10, true, false,
                target -> target instanceof Enemy));
    }

    @Override
    public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        // 2. Intentar equipar pieza de armadura dada por el dueño
        InteractionResult armorResult = BodyguardArmorHandler.tryEquipArmor(this, player, hand);
        if (armorResult != InteractionResult.PASS) {
            return armorResult;
        }

        // 1. Intentar desmantelar con tijeras
        InteractionResult dismantleResult = BodyguardDismantleHandler.tryDismantle(this, player, hand);
        if (dismantleResult != InteractionResult.PASS) {
            return dismantleResult;
        }

        // 3. Intentar equipar arma en la mano principal
        InteractionResult weaponResult = BodyguardWeaponHandler.tryEquipWeapon(this, player, hand);
        if (weaponResult != InteractionResult.PASS) {
            return weaponResult;
        }

        // Solo permite ordenar sentarse/seguir si ya posee un dueño
        if (this.isOwnedBy(player)) {
            if (!this.level().isClientSide) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                this.setTarget(null);
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void die(@NotNull DamageSource damageSource) {
        // 1. Ejecutar la lógica personalizada de soltar lana
        BodyguardDeathHandler.handleDeath(this, damageSource);

        // 2. Ejecutar la lógica de muerte nativa de Minecraft (drops por defecto, animaciones, etc.)
        super.die(damageSource);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putInt("Variant", this.getVariant().getId());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Variant")) {
            this.setVariant(BodyguardVariant.byId(compound.getInt("Variant")));
        }
    }

    @Override
    public boolean isFood(@NotNull ItemStack pStack) {
        return false;
    }

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(@NotNull ServerLevel level, @NotNull AgeableMob otherParent) {
        return null;
    }
}