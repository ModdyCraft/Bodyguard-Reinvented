package org.moddy.bodyguard.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.TridentItem;
import org.moddy.bodyguard.entity.BodyguardEntity;

import java.util.EnumSet;

/**
 * Permite al guardaespaldas lanzar tridentes a media y larga distancia (6-18 bloques),
 * conservando su tridente equipado y cambiando a combate cuerpo a cuerpo cuando el enemigo se acerca.
 */
public class BodyguardTridentAttackGoal extends Goal {

    private static final double MIN_THROW_DIST_SQR = 6.0D * 6.0D;
    private static final int CHARGE_TICKS = 14;
    private static final int THROW_COOLDOWN_TICKS = 35;

    private final BodyguardEntity bodyguard;
    private final double speedModifier;
    private final double maxThrowDistSqr;
    private int chargeTimer = 0;
    private int cooldownTimer = 0;

    public BodyguardTridentAttackGoal(BodyguardEntity bodyguard, double speedModifier, float maxRange) {
        this.bodyguard = bodyguard;
        this.speedModifier = speedModifier;
        this.maxThrowDistSqr = maxRange * maxRange;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.cooldownTimer > 0) {
            this.cooldownTimer--;
            return false;
        }
        return hasValidRangedTridentTarget();
    }

    @Override
    public boolean canContinueToUse() {
        return hasValidRangedTridentTarget();
    }

    private boolean hasValidRangedTridentTarget() {
        if (!(this.bodyguard.getMainHandItem().getItem() instanceof TridentItem)) {
            return false;
        }
        LivingEntity target = this.bodyguard.getTarget();
        if (target == null || !target.isAlive()) {
            return false;
        }
        double distSqr = this.bodyguard.distanceToSqr(target);
        return distSqr >= MIN_THROW_DIST_SQR
                && distSqr <= this.maxThrowDistSqr
                && this.bodyguard.getSensing().hasLineOfSight(target);
    }

    @Override
    public void start() {
        this.chargeTimer = 0;
        this.bodyguard.setChargingTrident(true);
    }

    @Override
    public void stop() {
        this.chargeTimer = 0;
        this.bodyguard.setChargingTrident(false);
        this.bodyguard.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.bodyguard.getTarget();
        if (target == null) {
            return;
        }

        this.bodyguard.getLookControl().setLookAt(target, 30.0F, 30.0F);
        if (!this.bodyguard.isOrderedToSit()) {
            double distSqr = this.bodyguard.distanceToSqr(target);
            if (distSqr > 12.0D * 12.0D) {
                this.bodyguard.getNavigation().moveTo(target, this.speedModifier);
            } else {
                this.bodyguard.getNavigation().stop();
            }
        }

        this.chargeTimer++;
        if (this.chargeTimer >= CHARGE_TICKS) {
            if (this.bodyguard.isUsingShield()) {
                this.bodyguard.stopUsingItem();
            }
            this.bodyguard.throwTridentAt(target);
            this.chargeTimer = 0;
            this.cooldownTimer = THROW_COOLDOWN_TICKS;
            this.bodyguard.setChargingTrident(false);
        }
    }
}
