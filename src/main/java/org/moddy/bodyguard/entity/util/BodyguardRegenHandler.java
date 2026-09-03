package org.moddy.bodyguard.entity.util;

import net.minecraft.world.entity.LivingEntity;

public class BodyguardRegenHandler {

    // 200 ticks = 10 segundos
    private static final int REGEN_INTERVAL_TICKS = 200;
    private static final float HEALTH_THRESHOLD = 0.88f; // Menor al 88%
    private static final float HEAL_PERCENTAGE = 0.10f;  // Curar 10%

    /**
     * Procesa la lógica de regeneración de la entidad.
     *
     * @param entity La entidad a curar
     * @param currentTimer El valor actual del temporizador
     * @return El nuevo valor del temporizador para actualizarlo en la entidad
     */
    public static int handleRegeneration(LivingEntity entity, int currentTimer) {
        // Solo ejecutar en el servidor
        if (entity.level().isClientSide()) {
            return currentTimer;
        }

        currentTimer++;

        if (currentTimer >= REGEN_INTERVAL_TICKS) {
            currentTimer = 0; // Reiniciar contador

            if (entity.isAlive()) {
                float maxHealth = entity.getMaxHealth();
                float currentHealth = entity.getHealth();

                // Verificar si la vida es menor al 88%
                if (currentHealth < (maxHealth * HEALTH_THRESHOLD)) {
                    float healAmount = maxHealth * HEAL_PERCENTAGE;

                    System.out.println("Curando a la entidad: " + healAmount);
                    entity.heal(healAmount);
                }
            }
        }

        return currentTimer;
    }
}