package org.moddy.bodyguard.forge;

import net.minecraftforge.common.ForgeConfigSpec;
import org.moddy.bodyguard.platform.BodyguardConfigValues;

public final class ForgeBodyguardConfig implements BodyguardConfigValues {

    public static final ForgeBodyguardConfig INSTANCE = new ForgeBodyguardConfig();

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.IntValue MAX_BODYGUARDS_PER_PLAYER;
    public static final ForgeConfigSpec.BooleanValue DROP_EQUIPMENT_ON_DEATH;
    public static final ForgeConfigSpec.BooleanValue PREVENT_FRIENDLY_FIRE;
    public static final ForgeConfigSpec.BooleanValue ATTACK_CREEPERS;
    public static final ForgeConfigSpec.BooleanValue SHIELD_BLOCKING_ENABLED;

    public static final ForgeConfigSpec.BooleanValue REGEN_ENABLED;
    public static final ForgeConfigSpec.IntValue REGEN_INTERVAL_TICKS;
    public static final ForgeConfigSpec.DoubleValue REGEN_HEALTH_THRESHOLD;
    public static final ForgeConfigSpec.DoubleValue REGEN_HEAL_PERCENTAGE;
    public static final ForgeConfigSpec.DoubleValue MANUAL_HEAL_PERCENTAGE;

    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("general");

        MAX_BODYGUARDS_PER_PLAYER = BUILDER
                .comment("Maximum number of active bodyguards a single player can own at once across all dimensions.")
                .defineInRange("maxBodyguardsPerPlayer", 3, 1, 50);

        DROP_EQUIPMENT_ON_DEATH = BUILDER
                .comment("If true, bodyguards always drop all equipped weapons, shields, and armor when they die.")
                .define("dropEquipmentOnDeath", true);

        PREVENT_FRIENDLY_FIRE = BUILDER
                .comment("If true, players cannot accidentally damage their own bodyguards, and allied bodyguards cannot hurt each other.")
                .define("preventFriendlyFire", true);

        ATTACK_CREEPERS = BUILDER
                .comment("If true, bodyguards will proactively target Creepers. Disabled by default to prevent base explosions.")
                .define("attackCreepers", false);

        SHIELD_BLOCKING_ENABLED = BUILDER
                .comment("If true, bodyguards actively raise equipped shields to block projectiles and melee attacks.")
                .define("shieldBlockingEnabled", true);

        BUILDER.pop();

        BUILDER.push("healing");

        REGEN_ENABLED = BUILDER
                .comment("Enable passive health regeneration for bodyguards.")
                .define("regenEnabled", true);

        REGEN_INTERVAL_TICKS = BUILDER
                .comment("Interval in ticks between passive regeneration ticks (20 ticks = 1 second).")
                .defineInRange("regenIntervalTicks", 200, 20, 12000);

        REGEN_HEALTH_THRESHOLD = BUILDER
                .comment("Bodyguards only passively regenerate when their health ratio is below this value.")
                .defineInRange("regenHealthThreshold", 0.88D, 0.05D, 1.0D);

        REGEN_HEAL_PERCENTAGE = BUILDER
                .comment("Fraction of max health restored on each passive regeneration tick.")
                .defineInRange("regenHealPercentage", 0.10D, 0.01D, 1.0D);

        MANUAL_HEAL_PERCENTAGE = BUILDER
                .comment("Fraction of max health restored when repaired manually with the variant's material.")
                .defineInRange("manualHealPercentage", 0.25D, 0.05D, 1.0D);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    private ForgeBodyguardConfig() {
    }

    @Override
    public int maxBodyguardsPerPlayer() {
        return MAX_BODYGUARDS_PER_PLAYER.get();
    }

    @Override
    public boolean dropEquipmentOnDeath() {
        return DROP_EQUIPMENT_ON_DEATH.get();
    }

    @Override
    public boolean preventFriendlyFire() {
        return PREVENT_FRIENDLY_FIRE.get();
    }

    @Override
    public boolean attackCreepers() {
        return ATTACK_CREEPERS.get();
    }

    @Override
    public boolean shieldBlockingEnabled() {
        return SHIELD_BLOCKING_ENABLED.get();
    }

    @Override
    public boolean regenEnabled() {
        return REGEN_ENABLED.get();
    }

    @Override
    public int regenIntervalTicks() {
        return REGEN_INTERVAL_TICKS.get();
    }

    @Override
    public double regenHealthThreshold() {
        return REGEN_HEALTH_THRESHOLD.get();
    }

    @Override
    public double regenHealPercentage() {
        return REGEN_HEAL_PERCENTAGE.get();
    }

    @Override
    public double manualHealPercentage() {
        return MANUAL_HEAL_PERCENTAGE.get();
    }
}
