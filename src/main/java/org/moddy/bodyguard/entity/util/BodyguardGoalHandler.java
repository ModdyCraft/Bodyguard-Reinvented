package org.moddy.bodyguard.entity.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardMode;
import org.moddy.bodyguard.entity.ai.BodyguardCrossbowAttackGoal;
import org.moddy.bodyguard.entity.ai.BodyguardHoldStillForGuiGoal;
import org.moddy.bodyguard.entity.ai.BodyguardMeleeAttackGoal;
import org.moddy.bodyguard.entity.ai.BodyguardPatrolGoal;
import org.moddy.bodyguard.entity.ai.BodyguardShieldGoal;
import org.moddy.bodyguard.entity.ai.BodyguardTridentAttackGoal;

public class BodyguardGoalHandler {

    public static void registerGoals(BodyguardEntity entity) {
        // --- GOALS DE ACCIÓN ---
        entity.goalSelector.addGoal(1, new FloatGoal(entity));
        entity.goalSelector.addGoal(1, new BodyguardHoldStillForGuiGoal(entity));
        entity.goalSelector.addGoal(2, new BodyguardShieldGoal(entity));
        entity.goalSelector.addGoal(2, new SitWhenOrderedToGoal(entity));

        // Combate a distancia (arco / ballesta / tridente) y cuerpo a cuerpo con coordinación de escudo
        entity.goalSelector.addGoal(3, new BodyguardCrossbowAttackGoal(entity, 1.0D, 15.0F));
        entity.goalSelector.addGoal(3, new RangedBowAttackGoal<>(entity, 1.0D, 20, 15.0F));
        entity.goalSelector.addGoal(3, new BodyguardTridentAttackGoal(entity, 1.0D, 18.0F));
        entity.goalSelector.addGoal(3, new BodyguardMeleeAttackGoal(entity, 1.2D, true));

        // Patrulla en su puesto de guardia cuando está en modo PATROL
        entity.goalSelector.addGoal(4, new BodyguardPatrolGoal(entity, 0.95D));

        // Seguir al dueño manteniendo distancia (no interfiere con el modo PATROL)
        entity.goalSelector.addGoal(4, new FollowOwnerGoal(entity, 1.0D, 10.0F, 6.0F) {
            @Override
            public boolean canUse() {
                return entity.getMode() != BodyguardMode.PATROL && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return entity.getMode() != BodyguardMode.PATROL && super.canContinueToUse();
            }
        });

        entity.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(entity, 1.0D) {
            @Override
            public boolean canUse() {
                return entity.getMode() != BodyguardMode.PATROL && super.canUse();
            }
        });
        entity.goalSelector.addGoal(6, new LookAtPlayerGoal(entity, Player.class, 8.0F));
        entity.goalSelector.addGoal(7, new RandomLookAroundGoal(entity));

        // --- TARGET SELECTOR (OBJETIVOS DE ATAQUE) ---
        // 1. Defender al dueño si alguien lo ataca
        entity.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(entity));

        // 2. Atacar al objetivo que el dueño golpeó
        entity.targetSelector.addGoal(2, new OwnerHurtTargetGoal(entity));

        // 3. Defenderse si un mob neutral o enemigo lo ataca directamente
        entity.targetSelector.addGoal(3, new HurtByTargetGoal(entity));

        // 4. Atacar automáticamente mobs hostiles visibles cercanos (evitando Creepers por defecto)
        entity.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(
                entity,
                LivingEntity.class,
                10,
                true,
                false,
                (target, level) -> entity.getMode() != BodyguardMode.PASSIVE
                        && target instanceof Enemy
                        && (!(target instanceof Creeper) || BodyguardConfig.ATTACK_CREEPERS.get())
                        && entity.isWithinPatrolRange(target)
        ));
    }
}
