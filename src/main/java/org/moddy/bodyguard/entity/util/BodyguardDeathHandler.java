package org.moddy.bodyguard.entity.util;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardDeathHandler {

    /**
     * Maneja los drops cuando el guardaespaldas muere, garantizando la recuperación
     * del equipamiento del jugador si está habilitado en la configuración.
     */
    public static void handleDeath(BodyguardEntity bodyguard, DamageSource damageSource) {
        Level level = bodyguard.level();

        if (!level.isClientSide()) {
            if (BodyguardConfig.DROP_EQUIPMENT_ON_DEATH.get()) {
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack equipped = bodyguard.getItemBySlot(slot);
                    if (!equipped.isEmpty()) {
                        ItemEntity droppedGear = new ItemEntity(
                                level,
                                bodyguard.getX(),
                                bodyguard.getY() + 0.5D,
                                bodyguard.getZ(),
                                equipped.copy()
                        );
                        level.addFreshEntity(droppedGear);
                        // Limpiar la ranura para evitar duplicación con los drops nativos de Mob
                        bodyguard.setItemSlot(slot, ItemStack.EMPTY);
                    }
                }
            }

            // Soltar 1 de lana blanca base del mob
            ItemStack woolDrop = new ItemStack(Items.WOOL.white(), 1);
            ItemEntity itemEntity = new ItemEntity(
                    level,
                    bodyguard.getX(),
                    bodyguard.getY() + 0.5D,
                    bodyguard.getZ(),
                    woolDrop
            );

            level.addFreshEntity(itemEntity);
        }
    }
}
