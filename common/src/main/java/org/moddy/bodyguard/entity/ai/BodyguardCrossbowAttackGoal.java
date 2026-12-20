package org.moddy.bodyguard.entity.ai;

import net.minecraft.core.component.DataComponents;
import net.minecraft.util.TimeUtil;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.phys.Vec3;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.util.BodyguardWeaponHandler;

import java.util.EnumSet;

/**
 * Permite al guardaespaldas cargar y disparar ballestas de forma nativa,
 * manteniendo distancia o disparando desde su posición cuando está en modo Quedarse (STAY).
 */
public class BodyguardCrossbowAttackGoal extends Goal {

    private static final UniformInt PATHFINDING_DELAY_RANGE = TimeUtil.rangeOfSeconds(1, 2);

    private final BodyguardEntity bodyguard;
    private final double speedModifier;
    private final float attackRadiusSqr;
    private CrossbowState crossbowState = CrossbowState.UNCHARGED;
    private int seeTime;
    private int attackDelay;
    private int updatePathDelay;

    public BodyguardCrossbowAttackGoal(BodyguardEntity bodyguard, double speedModifier, float attackRadius) {
        this.bodyguard = bodyguard;
        this.speedModifier = speedModifier;
        this.attackRadiusSqr = attackRadius * attackRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        return isValidTarget() && isHoldingCrossbow();
    }

    @Override
    public boolean canContinueToUse() {
        return isValidTarget() && isHoldingCrossbow() && (canUse() || !this.bodyguard.getNavigation().isDone());
    }

    private boolean isHoldingCrossbow() {
        return this.bodyguard.isHolding(stack -> stack.getItem() instanceof CrossbowItem);
    }

    private boolean isValidTarget() {
        LivingEntity target = this.bodyguard.getTarget();
        return target != null && target.isAlive();
    }

    @Override
    public void stop() {
        super.stop();
        this.bodyguard.setAggressive(false);
        this.seeTime = 0;
        this.crossbowState = CrossbowState.UNCHARGED;
        if (this.bodyguard.isUsingItem() && !this.bodyguard.isUsingShield()) {
            this.bodyguard.stopUsingItem();
            this.bodyguard.setChargingCrossbow(false);
            this.bodyguard.getUseItem().set(DataComponents.CHARGED_PROJECTILES, ChargedProjectiles.EMPTY);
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

        boolean hasLineOfSight = this.bodyguard.getSensing().hasLineOfSight(target);
        if (hasLineOfSight != (this.seeTime > 0)) {
            this.seeTime = 0;
        }

        if (hasLineOfSight) {
            this.seeTime++;
        } else {
            this.seeTime--;
        }

        double distanceToSqr = this.bodyguard.distanceToSqr(target);
        boolean canMove = !this.bodyguard.isOrderedToSit();
        boolean tooClose = canMove && distanceToSqr < 4.5D * 4.5D && hasLineOfSight;
        boolean needsToMove = canMove && (distanceToSqr > this.attackRadiusSqr || this.seeTime < 5) && this.attackDelay == 0;

        if (tooClose) {
            // Retroceso táctico si un enemigo cuerpo a cuerpo se acerca demasiado
            this.updatePathDelay--;
            if (this.updatePathDelay <= 0) {
                Vec3 away = DefaultRandomPos.getPosAway(this.bodyguard, 7, 3, target.position());
                if (away != null) {
                    this.bodyguard.getNavigation().moveTo(away.x, away.y, away.z, this.speedModifier * 0.9D);
                }
                this.updatePathDelay = 12;
            }
        } else if (needsToMove) {
            this.updatePathDelay--;
            if (this.updatePathDelay <= 0) {
                this.bodyguard.getNavigation().moveTo(
                        target,
                        this.crossbowState == CrossbowState.UNCHARGED ? this.speedModifier : this.speedModifier * 0.5D
                );
                this.updatePathDelay = PATHFINDING_DELAY_RANGE.sample(this.bodyguard.getRandom());
            }
        } else {
            this.updatePathDelay = 0;
            this.bodyguard.getNavigation().stop();
        }

        this.bodyguard.getLookControl().setLookAt(target, 30.0F, 30.0F);

        if (this.crossbowState == CrossbowState.UNCHARGED) {
            if (!needsToMove && !this.bodyguard.isUsingShield()) {
                this.bodyguard.startUsingItem(BodyguardWeaponHandler.getWeaponHoldingHand(this.bodyguard, item -> item instanceof CrossbowItem));
                this.crossbowState = CrossbowState.CHARGING;
                this.bodyguard.setChargingCrossbow(true);
            }
        } else if (this.crossbowState == CrossbowState.CHARGING) {
            if (!this.bodyguard.isUsingItem()) {
                this.crossbowState = CrossbowState.UNCHARGED;
                this.bodyguard.setChargingCrossbow(false);
                return;
            }

            int pullTime = this.bodyguard.getTicksUsingItem();
            ItemStack useItem = this.bodyguard.getUseItem();
            if (pullTime >= CrossbowItem.getChargeDuration(useItem, this.bodyguard)) {
                this.bodyguard.releaseUsingItem();
                this.crossbowState = CrossbowState.CHARGED;
                this.attackDelay = 12 + this.bodyguard.getRandom().nextInt(15);
                this.bodyguard.setChargingCrossbow(false);
            }
        } else if (this.crossbowState == CrossbowState.CHARGED) {
            this.attackDelay--;
            if (this.attackDelay <= 0) {
                this.crossbowState = CrossbowState.READY_TO_ATTACK;
            }
        } else if (this.crossbowState == CrossbowState.READY_TO_ATTACK && hasLineOfSight) {
            this.bodyguard.performRangedAttack(target, 1.0F);
            this.crossbowState = CrossbowState.UNCHARGED;
        }
    }

    private enum CrossbowState {
        UNCHARGED,
        CHARGING,
        CHARGED,
        READY_TO_ATTACK
    }
}
