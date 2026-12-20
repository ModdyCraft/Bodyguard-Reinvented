package org.moddy.bodyguard.platform;

public interface BodyguardConfigValues {

    int maxBodyguardsPerPlayer();

    boolean dropEquipmentOnDeath();

    boolean preventFriendlyFire();

    boolean attackCreepers();

    boolean shieldBlockingEnabled();

    boolean regenEnabled();

    int regenIntervalTicks();

    double regenHealthThreshold();

    double regenHealPercentage();

    double manualHealPercentage();
}
