package org.moddy.bodyguard.entity.ai;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import org.jetbrains.annotations.NotNull;
import org.moddy.bodyguard.entity.BodyguardEntity;

/**
 * Coordina los ataques cuerpo a cuerpo con la defensa de escudo y cede el paso
 * cuando el guardaespaldas está equipado con un arco o ballesta.
 */
public class BodyguardMeleeAttackGoal extends MeleeAttackGoal {

    private final BodyguardEntity bodyguard;

    public BodyguardMeleeAttackGoal(BodyguardEntity bodyguard, double speedModifier, boolean followingTargetEvenIfNotSeen) {
        super(bodyguard, speedModifier, followingTargetEvenIfNotSeen);
        this.bodyguard = bodyguard;
    }

    @Override
    public boolean canUse() {
        if (this.bodyguard.isHoldingRangedWeapon()) {
            return false;
        }
        return super.canUse();
    }

    @Override
    public boolean canContinueToUse() {
        if (this.bodyguard.isHoldingRangedWeapon()) {
            return false;
        }
        return super.canContinueToUse();
    }

    @Override
    protected void checkAndPerformAttack(@NotNull LivingEntity target) {
        if (!this.canPerformAttack(target)) {
            return;
        }

        // Si está en mitad de una ventana táctica de bloqueo cuerpo a cuerpo, esperar antes de atacar
        if (this.bodyguard.shouldHoldShieldInMelee()) {
            return;
        }

        // Bajar el escudo justo antes de atacar (por ejemplo al llegar cuerpo a cuerpo contra un arquero)
        if (this.bodyguard.isUsingShield()) {
            this.bodyguard.stopUsingItem();
        }

        super.checkAndPerformAttack(target);
        this.bodyguard.onMeleeAttackPerformed();
    }
}
