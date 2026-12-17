package org.moddy.bodyguard.entity;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.entity.util.BodyguardArmorHandler;
import org.moddy.bodyguard.entity.util.BodyguardDeathHandler;
import org.moddy.bodyguard.entity.util.BodyguardDismantleHandler;
import org.moddy.bodyguard.entity.util.BodyguardGoalHandler;
import org.moddy.bodyguard.entity.util.BodyguardRegenHandler;
import org.moddy.bodyguard.entity.util.BodyguardWeaponHandler;

public class BodyguardEntity extends TamableAnimal {

    private static final EntityDataAccessor<Integer> DATA_VARIANT_ID =
            SynchedEntityData.defineId(BodyguardEntity.class, EntityDataSerializers.INT);

    private int regenTimer = 0;

    public BodyguardEntity(EntityType<? extends TamableAnimal> type, Level level) {
        super(type, level);
        this.setCanPickUpLoot(true);
    }

    @Override
    public boolean fireImmune() {
        return this.getVariant().isFireImmune() || super.fireImmune();
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float damageMultiplier, @NotNull DamageSource damageSource) {
        if (!this.getVariant().isFallDamage()) {
            return false;
        }
        return super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
    }

    @Override
    public boolean wantsToPickUp(@NotNull ServerLevel level, @NotNull ItemStack stack) {
        if (this.isOrderedToSit()) {
            return false;
        }
        return isArmor(stack) || stack.is(ItemTags.SWORDS);
    }

    @Override
    protected boolean canReplaceCurrentItem(@NotNull ItemStack candidate, @NotNull ItemStack existing, @NotNull EquipmentSlot slot) {
        if (existing.isEmpty()) {
            return true;
        }

        if (candidate.is(ItemTags.SWORDS) && existing.is(ItemTags.SWORDS)) {
            double candidateDamage = getAttributeValue(candidate, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
            double existingDamage = getAttributeValue(existing, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
            return candidateDamage > existingDamage;
        }

        if (isArmor(candidate) && isArmor(existing)) {
            double candidateArmorDef = getAttributeValue(candidate, slot, Attributes.ARMOR);
            double existingArmorDef = getAttributeValue(existing, slot, Attributes.ARMOR);
            return candidateArmorDef > existingArmorDef;
        }

        return super.canReplaceCurrentItem(candidate, existing, slot);
    }

    private static boolean isArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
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
        this.applyVariantAttributes(variant, true);
        this.setCustomName(Component.literal(formatVariantName(variant)));
    }

    private static String formatVariantName(BodyguardVariant variant) {
        String rawName = variant.getSerializedName().replace("_core", "").replace("_", " ");
        StringBuilder formattedName = new StringBuilder();

        for (String word : rawName.split("\\s+")) {
            if (!word.isEmpty()) {
                formattedName.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        return formattedName.toString().trim() + " Bodyguard";
    }

    private void applyVariantAttributes(BodyguardVariant variant, boolean resetHealth) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance damage = this.getAttribute(Attributes.ATTACK_DAMAGE);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        AttributeInstance armor = this.getAttribute(Attributes.ARMOR);

        if (health != null) health.setBaseValue(variant.getMaxHealth());
        if (damage != null) damage.setBaseValue(variant.getAttackDamage());
        if (speed != null) speed.setBaseValue(variant.getMovementSpeed());
        if (armor != null) armor.setBaseValue(variant.getArmor());

        if (resetHealth) {
            this.setHealth((float) variant.getMaxHealth());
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
        InteractionResult armorResult = BodyguardArmorHandler.tryEquipArmor(this, player, hand);
        if (armorResult != InteractionResult.PASS) {
            return armorResult;
        }

        InteractionResult dismantleResult = BodyguardDismantleHandler.tryDismantle(this, player, hand);
        if (dismantleResult != InteractionResult.PASS) {
            return dismantleResult;
        }

        InteractionResult weaponResult = BodyguardWeaponHandler.tryEquipWeapon(this, player, hand);
        if (weaponResult != InteractionResult.PASS) {
            return weaponResult;
        }

        if (this.isOwnedBy(player)) {
            if (!this.level().isClientSide()) {
                this.setOrderedToSit(!this.isOrderedToSit());
                this.jumping = false;
                this.navigation.stop();
                this.setTarget(null);
            }
            return InteractionResult.SUCCESS;
        }

        return super.mobInteract(player, hand);
    }

    @Override
    public void die(@NotNull DamageSource damageSource) {
        BodyguardDeathHandler.handleDeath(this, damageSource);
        super.die(damageSource);
    }

    @Override
    public void tick() {
        super.tick();
        this.regenTimer = BodyguardRegenHandler.handleRegeneration(this, this.regenTimer);
    }

    @Override
    protected void addAdditionalSaveData(@NotNull ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putInt("Variant", this.getVariant().getId());
    }

    @Override
    protected void readAdditionalSaveData(@NotNull ValueInput input) {
        super.readAdditionalSaveData(input);
        BodyguardVariant variant = BodyguardVariant.byId(input.getIntOr("Variant", BodyguardVariant.IRON.getId()));
        this.entityData.set(DATA_VARIANT_ID, variant.getId());
        this.applyVariantAttributes(variant, false);
        if (!this.hasCustomName()) {
            this.setCustomName(Component.literal(formatVariantName(variant)));
        }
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