package org.moddy.bodyguard.entity.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.Level;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardArmorHandler {

    /**
     * Intenta equipar una pieza de armadura entregada por el dueño.
     */
    public static InteractionResult tryEquipArmor(BodyguardEntity bodyguard, Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);

        // 1. Verificar si el ítem en la mano tiene el componente Equippable de armadura humanoide
        Equippable equippable = heldItem.get(DataComponents.EQUIPPABLE);
        if (equippable == null || equippable.slot().getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
            return InteractionResult.PASS;
        }

        // 2. Solo el dueño puede equiparlo
        if (!bodyguard.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        // 3. Obtener la ranura correspondiente (HEAD, CHEST, LEGS, FEET)
        EquipmentSlot slot = equippable.slot();
        ItemStack currentEquipped = bodyguard.getItemBySlot(slot);

        Level level = bodyguard.level();

        if (!level.isClientSide()) {
            // A. Si ya tenía una armadura equipada en esa ranura, soltarla al mundo
            if (!currentEquipped.isEmpty()) {
                ItemEntity droppedItem = new ItemEntity(
                        level,
                        bodyguard.getX(),
                        bodyguard.getY() + 0.5D,
                        bodyguard.getZ(),
                        currentEquipped.copy()
                );
                level.addFreshEntity(droppedItem);
            }

            // B. Equipar 1 unidad del nuevo ítem en la ranura del guardaespaldas
            ItemStack newArmorPiece = heldItem.copy();
            newArmorPiece.setCount(1);
            bodyguard.setItemSlot(slot, newArmorPiece);

            // C. Consumir el ítem de la mano del jugador (si no está en modo Creativo)
            if (!player.getAbilities().instabuild) {
                heldItem.shrink(1);
            }

            // D. Reproducir el sonido correspondiente a la armadura equipada
            SoundEvent equipSound = equippable.equipSound().orElse(SoundEvents.ARMOR_EQUIP_GENERIC).value();
            level.playSound(
                    null,
                    bodyguard.blockPosition(),
                    equipSound,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );
        }

        return InteractionResult.SUCCESS;
    }
}