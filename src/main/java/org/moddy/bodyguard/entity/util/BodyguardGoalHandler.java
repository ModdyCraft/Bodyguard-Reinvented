package org.moddy.bodyguard.entity.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public class BodyguardGoalHandler {

    public static void registerGoals(TamableAnimal entity) {
        // --- GOALS DE ACCIÓN ---
        entity.goalSelector.addGoal(1, new FloatGoal(entity));
        entity.goalSelector.addGoal(2, new SitWhenOrderedToGoal(entity));
        entity.goalSelector.addGoal(3, new MeleeAttackGoal(entity, 1.2D, true));

        // Seguir al dueño manteniendo distancia (empieza a seguir a 10 bloques, se detiene a 6)
        entity.goalSelector.addGoal(4, new FollowOwnerGoal(entity, 1.0D, 10.0F, 6.0F));

        entity.goalSelector.addGoal(5, new WaterAvoidingRandomStrollGoal(entity, 1.0D));
        entity.goalSelector.addGoal(6, new LookAtPlayerGoal(entity, Player.class, 8.0F));
        entity.goalSelector.addGoal(7, new RandomLookAroundGoal(entity));

        // --- TARGET SELECTOR (OBJETIVOS DE ATAQUE) ---
        // 1. Defender al dueño si alguien lo ataca
        entity.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(entity));

        // 4. Atacar automáticamente mobs hostiles cercanos
        entity.targetSelector.addGoal(4, new NearestAttackableTargetGoal<>(
                entity,
                LivingEntity.class,
                10,
                false,
                false,
                (target, level) -> target instanceof Enemy
        ));
    }
}