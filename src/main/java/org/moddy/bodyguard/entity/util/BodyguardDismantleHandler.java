package org.moddy.bodyguard.entity.util;

import net.minecraft.core.BlockPos;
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
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardVariant;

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

        if (!level.isClientSide()) {
            BlockPos pos = bodyguard.blockPosition();
            BodyguardVariant variant = bodyguard.getVariant();
            Block blockToDrop = variant.getCoreBlock();

            // A. Soltar el bloque de la variante
            ItemStack dropStack = new ItemStack(blockToDrop);
            ItemEntity itemEntity = new ItemEntity(
                    level,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.5D,
                    pos.getZ() + 0.5D,
                    dropStack
            );
            level.addFreshEntity(itemEntity);

            // B. Soltar armaduras, armas y objetos en mano secundaria equipados
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack equipped = bodyguard.getItemBySlot(slot);
                if (!equipped.isEmpty()) {
                    ItemEntity droppedGear = new ItemEntity(
                            level,
                            pos.getX() + 0.5D,
                            pos.getY() + 0.5D,
                            pos.getZ() + 0.5D,
                            equipped.copy()
                    );
                    level.addFreshEntity(droppedGear);
                    bodyguard.setItemSlot(slot, ItemStack.EMPTY);
                }
            }

            // C. Desgastar tijeras en supervivencia
            if (!player.getAbilities().instabuild) {
                heldItem.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }

            // D. Sonido de esquilado
            level.playSound(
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
