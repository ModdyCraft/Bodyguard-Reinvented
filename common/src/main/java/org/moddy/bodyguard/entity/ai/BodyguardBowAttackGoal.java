package org.moddy.bodyguard.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.BowItem;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.util.BodyguardWeaponHandler;

import java.util.EnumSet;

/**
 * Multi-loader bow attack goal for {@link BodyguardEntity} (compatible with vanilla
 * {@code TamableAnimal} without requiring {@code Monster} or loader-specific patches).
 */
public class BodyguardBowAttackGoal extends Goal {

    private final BodyguardEntity bodyguard;
    private final double speedModifier;
    private final int attackIntervalMin;
    private final float attackRadiusSqr;
    private int attackTime = -1;
    private int seeTime;
    private boolean strafingClockwise;
    private boolean strafingBackwards;
    private int strafingTime = -1;

    public BodyguardBowAttackGoal(BodyguardEntity bodyguard, double speedModifier, int attackIntervalMin, float attackRadius) {
        this.bodyguard = bodyguard;
        this.speedModifier = speedModifier;
        this.attackIntervalMin = attackIntervalMin;
        this.attackRadiusSqr = attackRadius * attackRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return this.bodyguard.getTarget() != null && isHoldingBow();
    }

    @Override
    public boolean canContinueToUse() {
        return (canUse() || !this.bodyguard.getNavigation().isDone()) && isHoldingBow();
    }

    private boolean isHoldingBow() {
        return this.bodyguard.isHolding(stack -> stack.getItem() instanceof BowItem);
    }

    @Override
    public void start() {
        super.start();
        this.bodyguard.setAggressive(true);
    }

    @Override
    public void stop() {
        super.stop();
        this.bodyguard.setAggressive(false);
        this.seeTime = 0;
        this.attackTime = -1;
        if (this.bodyguard.isUsingItem() && !this.bodyguard.isUsingShield()) {
            this.bodyguard.stopUsingItem();
        }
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

        double distanceSqr = this.bodyguard.distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean hasLineOfSight = this.bodyguard.getSensing().hasLineOfSight(target);
        boolean wasSeeing = this.seeTime > 0;
        if (hasLineOfSight != wasSeeing) {
            this.seeTime = 0;
        }

        if (hasLineOfSight) {
            this.seeTime++;
        } else {
            this.seeTime--;
        }

        boolean canMove = !this.bodyguard.isOrderedToSit();
        if (!canMove) {
            this.bodyguard.getNavigation().stop();
            this.bodyguard.getMoveControl().strafe(0.0F, 0.0F);
        } else if (!(distanceSqr > this.attackRadiusSqr) && this.seeTime >= 20) {
            this.bodyguard.getNavigation().stop();
            this.strafingTime++;
        } else {
            this.bodyguard.getNavigation().moveTo(target, this.speedModifier);
            this.strafingTime = -1;
        }

        if (canMove && this.strafingTime >= 20) {
            if (this.bodyguard.getRandom().nextFloat() < 0.3D) {
                this.strafingClockwise = !this.strafingClockwise;
            }
            if (this.bodyguard.getRandom().nextFloat() < 0.3D) {
                this.strafingBackwards = !this.strafingBackwards;
            }
            this.strafingTime = 0;
        }

        if (canMove && this.strafingTime > -1) {
            if (distanceSqr > this.attackRadiusSqr * 0.75F) {
                this.strafingBackwards = false;
            } else if (distanceSqr < this.attackRadiusSqr * 0.25F) {
                this.strafingBackwards = true;
            }

            this.bodyguard.getMoveControl().strafe(
                    this.strafingBackwards ? -0.5F : 0.5F,
                    this.strafingClockwise ? 0.5F : -0.5F
            );
            this.bodyguard.lookAt(target, 30.0F, 30.0F);
        } else {
            this.bodyguard.getLookControl().setLookAt(target, 30.0F, 30.0F);
        }

        if (this.bodyguard.isUsingItem() && !this.bodyguard.isUsingShield()) {
            if (!hasLineOfSight && this.seeTime < -60) {
                this.bodyguard.stopUsingItem();
            } else if (hasLineOfSight) {
                int pullTicks = this.bodyguard.getTicksUsingItem();
                if (pullTicks >= 20) {
                    this.bodyguard.stopUsingItem();
                    this.bodyguard.performRangedAttack(target, BowItem.getPowerForTime(pullTicks));
                    this.attackTime = this.attackIntervalMin;
                }
            }
        } else if (--this.attackTime <= 0 && this.seeTime >= -60 && !this.bodyguard.isUsingShield()) {
            this.bodyguard.startUsingItem(
                    BodyguardWeaponHandler.getWeaponHoldingHand(this.bodyguard, item -> item instanceof BowItem)
            );
        }
    }
}
