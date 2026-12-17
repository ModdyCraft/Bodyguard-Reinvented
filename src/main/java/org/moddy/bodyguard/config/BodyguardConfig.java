package org.moddy.bodyguard.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class BodyguardConfig {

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
}
