package org.moddy.bodyguard.config;

import org.moddy.bodyguard.platform.BodyguardServices;

public final class BodyguardConfig {

    private BodyguardConfig() {
    }

    public static int maxBodyguardsPerPlayer() {
        return BodyguardServices.PLATFORM.getConfig().maxBodyguardsPerPlayer();
    }

    public static boolean dropEquipmentOnDeath() {
        return BodyguardServices.PLATFORM.getConfig().dropEquipmentOnDeath();
    }

    public static boolean preventFriendlyFire() {
        return BodyguardServices.PLATFORM.getConfig().preventFriendlyFire();
    }

    public static boolean attackCreepers() {
        return BodyguardServices.PLATFORM.getConfig().attackCreepers();
    }

    public static boolean shieldBlockingEnabled() {
        return BodyguardServices.PLATFORM.getConfig().shieldBlockingEnabled();
    }

    public static boolean regenEnabled() {
        return BodyguardServices.PLATFORM.getConfig().regenEnabled();
    }

    public static int regenIntervalTicks() {
        return BodyguardServices.PLATFORM.getConfig().regenIntervalTicks();
    }

    public static double regenHealthThreshold() {
        return BodyguardServices.PLATFORM.getConfig().regenHealthThreshold();
    }

    public static double regenHealPercentage() {
        return BodyguardServices.PLATFORM.getConfig().regenHealPercentage();
    }

    public static double manualHealPercentage() {
        return BodyguardServices.PLATFORM.getConfig().manualHealPercentage();
    }
}
