package org.moddy.bodyguard.entity.util;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.moddy.bodyguard.api.BodyguardType;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardRegenHandler {

    /**
     * Procesa la regeneración pasiva del guardaespaldas usando los parámetros configurados
     * y el multiplicador definido por el {@link org.moddy.bodyguard.api.BodyguardBehavior} del tipo.
     */
    public static int handleRegeneration(LivingEntity entity, int currentTimer) {
        if (entity.level().isClientSide() || !BodyguardConfig.REGEN_ENABLED.get()) {
            return currentTimer;
        }

        int intervalTicks = BodyguardConfig.REGEN_INTERVAL_TICKS.get();
        if (entity instanceof BodyguardEntity bodyguard) {
            float multiplier = bodyguard.getBodyguardType().getBehavior().getRegenIntervalMultiplier(bodyguard);
            intervalTicks = Math.max(20, Math.round(intervalTicks * Math.max(0.1F, multiplier)));
        }
        currentTimer++;

        if (currentTimer >= intervalTicks) {
            currentTimer = 0;

            if (entity.isAlive()) {
                float maxHealth = entity.getMaxHealth();
                float currentHealth = entity.getHealth();
                float threshold = BodyguardConfig.REGEN_HEALTH_THRESHOLD.get().floatValue();

                if (currentHealth < (maxHealth * threshold)) {
                    float healAmount = maxHealth * BodyguardConfig.REGEN_HEAL_PERCENTAGE.get().floatValue();
                    entity.heal(healAmount);

                    if (entity.level() instanceof ServerLevel serverLevel) {
                        serverLevel.sendParticles(
                                ParticleTypes.HEART,
                                entity.getX(),
                                entity.getY() + entity.getBbHeight() * 0.75D,
                                entity.getZ(),
                                3,
                                0.3D,
                                0.25D,
                                0.3D,
                                0.02D
                        );
                    }
                }
            }
        }

        return currentTimer;
    }

    /**
     * Permite al dueño curar manualmente al guardaespaldas usando el material de reparación de su tipo.
     */
    public static InteractionResult tryManualHeal(BodyguardEntity bodyguard, Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);
        BodyguardType type = bodyguard.getBodyguardType();

        if (!heldItem.is(type.getRepairItem())) {
            return InteractionResult.PASS;
        }

        if (!bodyguard.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        float maxHealth = bodyguard.getMaxHealth();
        if (bodyguard.getHealth() >= maxHealth) {
            return InteractionResult.PASS;
        }

        Level level = bodyguard.level();
        if (!level.isClientSide()) {
            float healAmount = maxHealth * BodyguardConfig.MANUAL_HEAL_PERCENTAGE.get().floatValue();
            bodyguard.heal(healAmount);

            if (!player.getAbilities().instabuild) {
                heldItem.shrink(1);
            }

            level.playSound(
                    null,
                    bodyguard.blockPosition(),
                    type.getRepairSound(),
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );

            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.HEART,
                        bodyguard.getX(),
                        bodyguard.getY() + bodyguard.getBbHeight() * 0.75D,
                        bodyguard.getZ(),
                        6,
                        0.35D,
                        0.3D,
                        0.35D,
                        0.05D
                );
            }

            player.sendOverlayMessage(Component.translatable(
                    "message.bodyguard.healed",
                    String.format("%.1f", bodyguard.getHealth()),
                    String.format("%.1f", maxHealth)
            ));
        }

        return InteractionResult.SUCCESS;
    }
}
