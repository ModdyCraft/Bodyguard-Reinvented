package org.moddy.bodyguard.entity;

import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

import java.util.function.IntFunction;

public enum BodyguardVariant implements StringRepresentable {

    IRON("iron_core", 0, 67.0D, 10.08D, 0.42D, 6.72D, false, false),        // Vida (33.5♥), Daño, Velocidad, Armadura, Inmune al fuego, daño de caida
    COPPER("copper_core", 1, 50.0D, 6.72D, 0.47D, 3.36D, false, false),       // Vida (25♥)
    GOLD("gold_core", 2, 40.0D, 8.4D, 0.54D, 1.68D, false, false),          // Vida (20♥)
    DIAMOND("diamond_core", 3, 101.0D, 15.12D, 0.44D, 13.44D, false, true),    // Vida (50.5♥)
    EMERALD("emerald_core", 4, 59.0D, 8.4D, 0.45D, 5.04D, false, true),      // Vida (29.5♥)
    NETHERITE("netherite_core", 5, 134.0D, 20.16D, 0.42D, 20.16D, true, true); // Vida (67♥)

    private static final IntFunction<BodyguardVariant> BY_ID = ByIdMap.continuous(
            BodyguardVariant::getId, values(), ByIdMap.OutOfBoundsStrategy.ZERO
    );

    private final String name;
    private final int id;
    private final double maxHealth;
    private final double attackDamage;
    private final double movementSpeed;
    private final double armor;
    private final boolean fireImmune;
    private final boolean fallDamage;

    BodyguardVariant(String name, int id, double maxHealth, double attackDamage, double movementSpeed, double armor, boolean fireImmune, boolean fallDamage) {
        this.name = name;
        this.id = id;
        this.maxHealth = maxHealth;
        this.attackDamage = attackDamage;
        this.movementSpeed = movementSpeed;
        this.armor = armor;
        this.fireImmune = fireImmune;
        this.fallDamage = fallDamage;
    }

    public int getId() { return this.id; }
    public double getMaxHealth() { return this.maxHealth; }
    public double getAttackDamage() { return this.attackDamage; }
    public double getMovementSpeed() { return this.movementSpeed; }
    public double getArmor() { return this.armor; }
    public boolean isFireImmune() { return this.fireImmune; }
    public boolean isFallDamage() { return this.fallDamage; }

    @Override
    public @NotNull String getSerializedName() { return this.name; }

    public static BodyguardVariant byId(int id) {
        return BY_ID.apply(id);
    }
}