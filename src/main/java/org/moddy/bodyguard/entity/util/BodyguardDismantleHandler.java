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
import net.minecraft.world.level.block.Blocks;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardVariant;

import java.util.HashMap;
import java.util.Map;

public class BodyguardDismantleHandler {

    private static final Map<BodyguardVariant, Block> VARIANT_TO_BLOCK = new HashMap<>() {{
        put(BodyguardVariant.IRON, Blocks.IRON_BLOCK);
        put(BodyguardVariant.COPPER, Blocks.COPPER_BLOCK);
        put(BodyguardVariant.GOLD, Blocks.GOLD_BLOCK);
        put(BodyguardVariant.DIAMOND, Blocks.DIAMOND_BLOCK);
        put(BodyguardVariant.EMERALD, Blocks.EMERALD_BLOCK);
        put(BodyguardVariant.NETHERITE, Blocks.NETHERITE_BLOCK);
    }};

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
            Block blockToDrop = VARIANT_TO_BLOCK.getOrDefault(variant, Blocks.IRON_BLOCK);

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

            // Soltar armaduras y armas equipadas al desmantelar
            for (EquipmentSlot slot : EquipmentSlot.values()) {
                ItemStack equipped = bodyguard.getItemBySlot(slot);
                if (!equipped.isEmpty()) {
                    ItemEntity equippedDrop = new ItemEntity(
                            level,
                            pos.getX() + 0.5D,
                            pos.getY() + 0.5D,
                            pos.getZ() + 0.5D,
                            equipped.copy()
                    );
                    level.addFreshEntity(equippedDrop);
                }
            }

            // B. Desgastar tijeras en supervivencia (Sintaxis adaptada a 1.20.1)
            if (!player.getAbilities().instabuild) {
                heldItem.hurtAndBreak(1, player, (p) -> p.broadcastBreakEvent(hand));
            }

            // C. Sonido de esquilado
            level.playSound(
                    null,
                    pos,
                    SoundEvents.SHEEP_SHEAR,
                    SoundSource.PLAYERS,
                    1.0F,
                    1.0F
            );

            // D. Eliminar la entidad
            bodyguard.discard();
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}