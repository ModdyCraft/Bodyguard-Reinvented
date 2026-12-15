package org.moddy.bodyguard.entity.util;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardWeaponHandler {

    /**
     * Evalúa e intenta equipar un arma o herramienta en la mano principal del guardaespaldas.
     */
    public static InteractionResult tryEquipWeapon(BodyguardEntity bodyguard, Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);

        // 1. Validar si el ítem sostenido es una espada, hacha, maza o tridente
        if (!isWeapon(heldItem)) {
            return InteractionResult.PASS;
        }

        // 2. Solo el dueño puede cambiarle el arma
        if (!bodyguard.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        Level level = bodyguard.level();

        if (!level.isClientSide()) {
            ItemStack currentWeapon = bodyguard.getMainHandItem();

            // A. Si ya tiene un objeto en la mano principal, soltarlo al mundo
            if (!currentWeapon.isEmpty()) {
                ItemEntity droppedItem = new ItemEntity(
                        level,
                        bodyguard.getX(),
                        bodyguard.getY() + 0.5D,
                        bodyguard.getZ(),
                        currentWeapon.copy()
                );
                level.addFreshEntity(droppedItem);
            }

            // B. Equipar 1 unidad del nuevo arma en la mano principal
            ItemStack newWeapon = heldItem.copy();
            newWeapon.setCount(1);
            bodyguard.setItemSlot(EquipmentSlot.MAINHAND, newWeapon);

            // C. Consumir el ítem de la mano del jugador (si no está en Creativo)
            if (!player.getAbilities().instabuild) {
                heldItem.shrink(1);
            }

            // D. Reproducir sonido de equipamiento
            level.playSound(
                    null,
                    bodyguard.blockPosition(),
                    SoundEvents.ARMOR_EQUIP_GENERIC.value(),
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );
        }

        return InteractionResult.SUCCESS;
    }

    /**
     * Helper para comprobar si un ítem cuenta como arma de combate principal.
     */
    private static boolean isWeapon(ItemStack stack) {
        return stack.is(ItemTags.SWORDS) ||
                stack.is(ItemTags.AXES) ||
                stack.is(ItemTags.PICKAXES) ||
                stack.is(ItemTags.SHOVELS) ||
                stack.is(ItemTags.HOES) ||
                stack.getItem() instanceof MaceItem ||
                stack.getItem() instanceof TridentItem;
    }
}