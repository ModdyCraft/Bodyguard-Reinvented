package org.moddy.bodyguard.entity;

import com.google.common.collect.Multimap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.moddy.bodyguard.entity.util.*;

import javax.annotation.Nullable;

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
    public boolean causeFallDamage(float fallDistance, float damageMultiplier, @NotNull DamageSource damageSource) {
        if (!this.getVariant().isFallDamage()) {
            return false;
        }
        return super.causeFallDamage(fallDistance, damageMultiplier, damageSource);
    }

    @Override
    public boolean wantsToPickUp(@NotNull ItemStack stack) {
        if (this.isOrderedToSit()) {
            return false;
        }
        return stack.getItem() instanceof ArmorItem || stack.getItem() instanceof SwordItem;
    }

    @Override
    protected boolean canReplaceCurrentItem(@NotNull ItemStack candidate, @NotNull ItemStack existing) {
        if (existing.isEmpty()) {
            return true;
        }

        // 1. Comparativa de Espadas
        if (candidate.getItem() instanceof SwordItem candidateSword && existing.getItem() instanceof SwordItem existingSword) {
            double candidateDamage = candidateSword.getDamage() + getAttributeValue(candidate, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
            double existingDamage = existingSword.getDamage() + getAttributeValue(existing, EquipmentSlot.MAINHAND, Attributes.ATTACK_DAMAGE);
            return candidateDamage > existingDamage;
        }

        // 2. Comparativa de Armaduras
        if (candidate.getItem() instanceof ArmorItem candidateArmor && existing.getItem() instanceof ArmorItem existingArmor) {
            EquipmentSlot slot = candidateArmor.getEquipmentSlot();

            // Verificar que ambas piezas sean del mismo slot (ej. no comparar casco con pechera)
            if (slot == existingArmor.getEquipmentSlot()) {
                double candidateDef = candidateArmor.getDefense() + getAttributeValue(candidate, slot, Attributes.ARMOR);
                double existingDef = existingArmor.getDefense() + getAttributeValue(existing, slot, Attributes.ARMOR);
                return candidateDef > existingDef;
            }
        }

        return super.canReplaceCurrentItem(candidate, existing);
    }

    private double getAttributeValue(ItemStack stack, EquipmentSlot slot, Attribute attribute) {
        Multimap<Attribute, AttributeModifier> modifiers = stack.getAttributeModifiers(slot);
        double total = 0.0D;

        if (modifiers.containsKey(attribute)) {
            for (AttributeModifier modifier : modifiers.get(attribute)) {
                total += modifier.getAmount();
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
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(DATA_VARIANT_ID, BodyguardVariant.IRON.getId());
    }

    public BodyguardVariant getVariant() {
        return BodyguardVariant.byId(this.entityData.get(DATA_VARIANT_ID));
    }

    public void setVariant(BodyguardVariant variant) {
        this.entityData.set(DATA_VARIANT_ID, variant.getId());
        this.applyVariantAttributes(variant);

        String rawName = variant.getSerializedName().replace("_core", "").replace("_", " ");
        StringBuilder formattedName = new StringBuilder();

        for (String word : rawName.split("\\s+")) {
            if (!word.isEmpty()) {
                formattedName.append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1).toLowerCase())
                        .append(" ");
            }
        }

        String finalName = formattedName.toString().trim() + " Bodyguard";
        this.setCustomName(Component.literal(finalName));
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
        BodyguardDeathHandler.handleDeath(this, damageSource);
        super.die(damageSource);
    }

    @Override
    public void tick() {
        super.tick();
        this.regenTimer = BodyguardRegenHandler.handleRegeneration(this, this.regenTimer);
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