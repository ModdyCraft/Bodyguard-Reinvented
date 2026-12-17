package org.moddy.bodyguard.entity.util;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.moddy.bodyguard.api.BodyguardType;
import org.moddy.bodyguard.entity.BodyguardEntity;

public class BodyguardDismantleHandler {

    public static InteractionResult tryDismantle(BodyguardEntity bodyguard, Player player, InteractionHand hand) {
        ItemStack heldItem = player.getItemInHand(hand);

        // 1. Verificar si sostiene tijeras
        if (!heldItem.is(Items.SHEARS)) {
            return InteractionResult.PASS;
        }

        // 2. Verificar si es el dueño
        if (!bodyguard.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }

        Level level = bodyguard.level();

        if (level instanceof ServerLevel serverLevel) {
            BlockPos pos = bodyguard.blockPosition();
            BodyguardType type = bodyguard.getBodyguardType();
            Block blockToDrop = type.getCoreBlock();

            // Hook de API para comportamientos personalizados al desmantelar
            type.getBehavior().onDismantle(bodyguard, player, serverLevel);

            // A. Soltar el bloque núcleo del tipo
            ItemStack dropStack = new ItemStack(blockToDrop);
            ItemEntity itemEntity = new ItemEntity(
                    serverLevel,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D,
                    dropStack
            );
            serverLevel.addFreshEntity(itemEntity);

            // B. Soltar armaduras, armas y objetos en mano secundaria equipados
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack equipped = bodyguard.getItemBySlot(slot);
                if (!equipped.isEmpty()) {
                    ItemEntity droppedGear = new ItemEntity(
                            serverLevel,
                            pos.getX() + 0.5D,
                            pos.getY() + 0.5D,
                            pos.getZ() + 0.5D,
                            equipped.copy()
                    );
                    serverLevel.addFreshEntity(droppedGear);
                    bodyguard.setItemSlot(slot, ItemStack.EMPTY);
                }
            }

            // C. Desgastar tijeras en supervivencia
            if (!player.getAbilities().instabuild) {
                heldItem.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }

            // D. Sonido de esquilado
            serverLevel.playSound(
                    null,
                    pos,
                    SoundEvents.SHEEP_SHEAR,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );

            // E. Eliminar del registro global y descartar la entidad
            bodyguard.unregisterFromTracker();
            bodyguard.discard();
        }

        return InteractionResult.SUCCESS;
    }
}
