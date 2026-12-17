package org.moddy.bodyguard.entity;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntFunction;
import java.util.function.Supplier;

public enum BodyguardVariant implements StringRepresentable {

    // Variante, nombre corto, ID, Vida, Daño, Velocidad, Armadura, Dureza, Res. Empuje, Inmune fuego, Inmune caída, ítem reparación, bloque base, sonidos
    IRON(
            "iron_core", "iron", 0, 67.0D, 10.08D, 0.42D, 6.72D, 1.0D, 0.40D, false, false,
            () -> Items.IRON_INGOT, () -> Blocks.IRON_BLOCK,
            SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH, SoundEvents.IRON_GOLEM_STEP, SoundEvents.IRON_GOLEM_REPAIR
    ),
    COPPER(
            "copper_core", "copper", 1, 50.0D, 6.72D, 0.47D, 3.36D, 0.0D, 0.20D, false, false,
            () -> Items.COPPER_INGOT, () -> Blocks.COPPER_BLOCK.weathering().unaffected(),
            SoundEvents.COPPER_GOLEM_HURT, SoundEvents.COPPER_GOLEM_DEATH, SoundEvents.COPPER_GOLEM_STEP, SoundEvents.IRON_GOLEM_REPAIR
    ),
    GOLD(
            "gold_core", "gold", 2, 40.0D, 8.4D, 0.54D, 1.68D, 0.0D, 0.15D, false, false,
            () -> Items.GOLD_INGOT, () -> Blocks.GOLD_BLOCK,
            SoundEvents.IRON_GOLEM_HURT, SoundEvents.IRON_GOLEM_DEATH, SoundEvents.IRON_GOLEM_STEP, SoundEvents.IRON_GOLEM_REPAIR
    ),
    DIAMOND(
            "diamond_core", "diamond", 3, 101.0D, 15.12D, 0.44D, 13.44D, 4.0D, 0.60D, false, true,
            () -> Items.DIAMOND, () -> Blocks.DIAMOND_BLOCK,
            SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE
    ),
    EMERALD(
            "emerald_core", "emerald", 4, 59.0D, 8.4D, 0.45D, 5.04D, 1.0D, 0.25D, false, true,
            () -> Items.EMERALD, () -> Blocks.EMERALD_BLOCK,
            SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_BLOCK_RESONATE
    ),
    NETHERITE(
            "netherite_core", "netherite", 5, 134.0D, 20.16D, 0.42D, 20.16D, 8.0D, 1.00D, true, true,
            () -> Items.NETHERITE_INGOT, () -> Blocks.NETHERITE_BLOCK,
            SoundEvents.IRON_GOLEM_HURT, SoundEvents.ANVIL_DESTROY, SoundEvents.IRON_GOLEM_STEP, SoundEvents.ANVIL_USE
    );

    private static final IntFunction<BodyguardVariant> BY_ID = ByIdMap.continuous(
            BodyguardVariant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
    );

    private final String name;
    private final String shortName;
    private final int id;
    private final double maxHealth;
    private final double attackDamage;
    private final double movementSpeed;
    private final double armor;
    private final double armorToughness;
    private final double knockbackResistance;
    private final boolean fireImmune;
    private final boolean fallDamageImmune;
    private final Supplier<Item> repairItem;
    private final Supplier<Block> coreBlock;
    private final SoundEvent hurtSound;
    private final SoundEvent deathSound;
    private final SoundEvent stepSound;
    private final SoundEvent repairSound;

    BodyguardVariant(
            String name,
            String shortName,
            int id,
            double maxHealth,
            double attackDamage,
            double movementSpeed,
            double armor,
            double armorToughness,
            double knockbackResistance,
            boolean fireImmune,
            boolean fallDamageImmune,
            Supplier<Item> repairItem,
            Supplier<Block> coreBlock,
            SoundEvent hurtSound,
            SoundEvent deathSound,
            SoundEvent stepSound,
            SoundEvent repairSound
    ) {
        this.name = name;
        this.shortName = shortName;
        this.id = id;
        this.maxHealth = maxHealth;
        this.attackDamage = attackDamage;
        this.movementSpeed = movementSpeed;
        this.armor = armor;
        this.armorToughness = armorToughness;
        this.knockbackResistance = knockbackResistance;
        this.fireImmune = fireImmune;
        this.fallDamageImmune = fallDamageImmune;
        this.repairItem = repairItem;
        this.coreBlock = coreBlock;
        this.hurtSound = hurtSound;
        this.deathSound = deathSound;
        this.stepSound = stepSound;
        this.repairSound = repairSound;
    }

    public int getId() { return this.id; }
    public String getShortName() { return this.shortName; }
    public double getMaxHealth() { return this.maxHealth; }
    public double getAttackDamage() { return this.attackDamage; }
    public double getMovementSpeed() { return this.movementSpeed; }
    public double getArmor() { return this.armor; }
    public double getArmorToughness() { return this.armorToughness; }
    public double getKnockbackResistance() { return this.knockbackResistance; }
    public boolean isFireImmune() { return this.fireImmune; }
    public boolean isFallDamageImmune() { return this.fallDamageImmune; }
    public Item getRepairItem() { return this.repairItem.get(); }
    public Block getCoreBlock() { return this.coreBlock.get(); }
    public SoundEvent getHurtSound() { return this.hurtSound; }
    public SoundEvent getDeathSound() { return this.deathSound; }
    public SoundEvent getStepSound() { return this.stepSound; }
    public SoundEvent getRepairSound() { return this.repairSound; }

    public String getTranslationKey() {
        return "entity.bodyguard_reinvented.bodyguard." + this.shortName;
    }

    public String getTexturePath() {
        return "textures/entity/" + this.shortName + "_bodyguard.png";
    }

    @Override
    public @NotNull String getSerializedName() { return this.name; }

    public static BodyguardVariant byId(int id) {
        return BY_ID.apply(id);
    }
}
