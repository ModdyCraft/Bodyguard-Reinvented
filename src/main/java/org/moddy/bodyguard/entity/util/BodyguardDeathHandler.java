package org.moddy.bodyguard.entity.util;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardDeathHandler {

    /**
     * Maneja las recompensas / drops específicos cuando el guardaespaldas muere.
     */
    public static void handleDeath(BodyguardEntity bodyguard, DamageSource damageSource) {
        Level level = bodyguard.level();

        // Solo ejecutar en el servidor para evitar duplicación visual de ítems
        if (!level.isClientSide()) {
            // Soltar 1 de lana blanca (o la lana base del mob)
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