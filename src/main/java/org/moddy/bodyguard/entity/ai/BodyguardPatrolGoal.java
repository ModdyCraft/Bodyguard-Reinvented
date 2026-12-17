package org.moddy.bodyguard.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardMode;

import java.util.EnumSet;

/**
 * Mantiene al guardaespaldas patrullando alrededor de su puesto de guardia cuando está en modo PATROL,
 * regresando automáticamente a su zona si un combate lo alejó.
 */
public class BodyguardPatrolGoal extends Goal {

    private static final double MAX_ROAM_RADIUS = 7.0D;
    private static final double RETURN_DIST_SQR = 10.0D * 10.0D;

    private final BodyguardEntity bodyguard;
    private final double speedModifier;
    private int patrolCooldown = 0;

    public BodyguardPatrolGoal(BodyguardEntity bodyguard, double speedModifier) {
        this.bodyguard = bodyguard;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (this.bodyguard.getMode() != BodyguardMode.PATROL || this.bodyguard.getTarget() != null) {
            return false;
        }
        BlockPos home = this.bodyguard.getGuardHome();
        if (home == null) {
            return false;
        }

        double distSqr = this.bodyguard.distanceToSqr(Vec3.atBottomCenterOf(home));
        if (distSqr > RETURN_DIST_SQR) {
            return true;
        }

        if (this.patrolCooldown > 0) {
            this.patrolCooldown--;
            return false;
        }

        return this.bodyguard.getNavigation().isDone() && this.bodyguard.getRandom().nextInt(30) == 0;
    }

    @Override
    public boolean canContinueToUse() {
        return this.bodyguard.getMode() == BodyguardMode.PATROL
                && this.bodyguard.getTarget() == null
                && !this.bodyguard.getNavigation().isDone();
    }

    @Override
    public void start() {
        BlockPos home = this.bodyguard.getGuardHome();
        if (home == null) {
            return;
        }

        Vec3 homeVec = Vec3.atBottomCenterOf(home);
        double distSqr = this.bodyguard.distanceToSqr(homeVec);

        if (distSqr > RETURN_DIST_SQR) {
            this.bodyguard.getNavigation().moveTo(homeVec.x, homeVec.y, homeVec.z, this.speedModifier * 1.1D);
        } else {
            Vec3 target = DefaultRandomPos.getPosTowards(this.bodyguard, (int) MAX_ROAM_RADIUS, 4, homeVec, Math.PI / 2.0D);
            if (target != null && target.distanceToSqr(homeVec) <= MAX_ROAM_RADIUS * MAX_ROAM_RADIUS) {
                this.bodyguard.getNavigation().moveTo(target.x, target.y, target.z, this.speedModifier);
            }
        }

        this.patrolCooldown = 40 + this.bodyguard.getRandom().nextInt(60);
    }

    @Override
    public void stop() {
        this.bodyguard.getNavigation().stop();
    }
}
