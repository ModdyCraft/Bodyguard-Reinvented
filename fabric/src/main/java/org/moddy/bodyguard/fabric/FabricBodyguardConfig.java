package org.moddy.bodyguard.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.loader.api.FabricLoader;
import org.moddy.bodyguard.BodyguardConstants;
import org.moddy.bodyguard.platform.BodyguardConfigValues;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Zero-dependency TOML config reader/writer for Fabric using the exact same
 * {@code config/bodyguard_reinvented-common.toml} schema as Forge and NeoForge.
 */
public final class FabricBodyguardConfig implements BodyguardConfigValues {

    public static final FabricBodyguardConfig INSTANCE = new FabricBodyguardConfig();
    private static final Logger LOGGER = LogUtils.getLogger();

    private volatile int maxBodyguardsPerPlayer = 3;
    private volatile boolean dropEquipmentOnDeath = true;
    private volatile boolean preventFriendlyFire = true;
    private volatile boolean attackCreepers = false;
    private volatile boolean shieldBlockingEnabled = true;

    private volatile boolean regenEnabled = true;
    private volatile int regenIntervalTicks = 200;
    private volatile double regenHealthThreshold = 0.88D;
    private volatile double regenHealPercentage = 0.10D;
    private volatile double manualHealPercentage = 0.25D;

    private FabricBodyguardConfig() {
    }

    public void load() {
        Path configPath = FabricLoader.getInstance()
                .getConfigDir()
                .resolve(BodyguardConstants.MODID + "-common.toml");

        if (Files.exists(configPath)) {
            try {
                Map<String, String> values = parseToml(Files.readAllLines(configPath, StandardCharsets.UTF_8));
                this.maxBodyguardsPerPlayer = clampInt(getInt(values, "general.maxBodyguardsPerPlayer", 3), 1, 50);
                this.dropEquipmentOnDeath = getBool(values, "general.dropEquipmentOnDeath", true);
                this.preventFriendlyFire = getBool(values, "general.preventFriendlyFire", true);
                this.attackCreepers = getBool(values, "general.attackCreepers", false);
                this.shieldBlockingEnabled = getBool(values, "general.shieldBlockingEnabled", true);

                this.regenEnabled = getBool(values, "healing.regenEnabled", true);
                this.regenIntervalTicks = clampInt(getInt(values, "healing.regenIntervalTicks", 200), 20, 12000);
                this.regenHealthThreshold = clampDouble(getDouble(values, "healing.regenHealthThreshold", 0.88D), 0.05D, 1.0D);
                this.regenHealPercentage = clampDouble(getDouble(values, "healing.regenHealPercentage", 0.10D), 0.01D, 1.0D);
                this.manualHealPercentage = clampDouble(getDouble(values, "healing.manualHealPercentage", 0.25D), 0.05D, 1.0D);
            } catch (IOException e) {
                LOGGER.warn("No se pudo leer la configuracion de Bodyguard en {}, usando valores por defecto.", configPath, e);
            }
        } else {
            save(configPath);
        }
    }

    private void save(Path configPath) {
        String content = String.format(Locale.ROOT, """
                [general]
                \t# Maximum number of active bodyguards a single player can own at once across all dimensions.
                \t# Range: 1 ~ 50
                \tmaxBodyguardsPerPlayer = %d
                \t# If true, bodyguards always drop all equipped weapons, shields, and armor when they die.
                \tdropEquipmentOnDeath = %b
                \t# If true, players cannot accidentally damage their own bodyguards, and allied bodyguards cannot hurt each other.
                \tpreventFriendlyFire = %b
                \t# If true, bodyguards will proactively target Creepers. Disabled by default to prevent base explosions.
                \tattackCreepers = %b
                \t# If true, bodyguards actively raise equipped shields to block projectiles and melee attacks.
                \tshieldBlockingEnabled = %b

                [healing]
                \t# Enable passive health regeneration for bodyguards.
                \tregenEnabled = %b
                \t# Interval in ticks between passive regeneration ticks (20 ticks = 1 second).
                \t# Range: 20 ~ 12000
                \tregenIntervalTicks = %d
                \t# Bodyguards only passively regenerate when their health ratio is below this value.
                \t# Range: 0.05 ~ 1.0
                \tregenHealthThreshold = %s
                \t# Fraction of max health restored on each passive regeneration tick.
                \t# Range: 0.01 ~ 1.0
                \tregenHealPercentage = %s
                \t# Fraction of max health restored when repaired manually with the variant's material.
                \t# Range: 0.05 ~ 1.0
                \tmanualHealPercentage = %s
                """,
                this.maxBodyguardsPerPlayer,
                this.dropEquipmentOnDeath,
                this.preventFriendlyFire,
                this.attackCreepers,
                this.shieldBlockingEnabled,
                this.regenEnabled,
                this.regenIntervalTicks,
                this.regenHealthThreshold,
                this.regenHealPercentage,
                this.manualHealPercentage
        );

        try {
            Files.createDirectories(configPath.getParent());
            Files.writeString(configPath, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("No se pudo guardar la configuracion por defecto de Bodyguard en {}.", configPath, e);
        }
    }

    private static Map<String, String> parseToml(List<String> lines) {
        Map<String, String> result = new HashMap<>();
        String section = "";
        for (String rawLine : lines) {
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).trim();
                continue;
            }
            int eq = line.indexOf('=');
            if (eq > 0) {
                String key = line.substring(0, eq).trim();
                String val = line.substring(eq + 1).trim();
                String fullKey = section.isEmpty() ? key : section + "." + key;
                result.put(fullKey, val);
                result.putIfAbsent(key, val);
            }
        }
        return result;
    }

    private static String stripComment(String line) {
        int hash = line.indexOf('#');
        return hash >= 0 ? line.substring(0, hash) : line;
    }

    private static int getInt(Map<String, String> map, String key, int fallback) {
        String value = map.get(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static double getDouble(Map<String, String> map, String key, double fallback) {
        String value = map.get(key);
        if (value == null) {
            return fallback;
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    private static boolean getBool(Map<String, String> map, String key, boolean fallback) {
        String value = map.get(key);
        if (value == null) {
            return fallback;
        }
        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }
        return fallback;
    }

    private static int clampInt(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static double clampDouble(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    @Override
    public int maxBodyguardsPerPlayer() {
        return this.maxBodyguardsPerPlayer;
    }

    @Override
    public boolean dropEquipmentOnDeath() {
        return this.dropEquipmentOnDeath;
    }

    @Override
    public boolean preventFriendlyFire() {
        return this.preventFriendlyFire;
    }

    @Override
    public boolean attackCreepers() {
        return this.attackCreepers;
    }

    @Override
    public boolean shieldBlockingEnabled() {
        return this.shieldBlockingEnabled;
    }

    @Override
    public boolean regenEnabled() {
        return this.regenEnabled;
    }

    @Override
    public int regenIntervalTicks() {
        return this.regenIntervalTicks;
    }

    @Override
    public double regenHealthThreshold() {
        return this.regenHealthThreshold;
    }

    @Override
    public double regenHealPercentage() {
        return this.regenHealPercentage;
    }

    @Override
    public double manualHealPercentage() {
        return this.manualHealPercentage;
    }
}
