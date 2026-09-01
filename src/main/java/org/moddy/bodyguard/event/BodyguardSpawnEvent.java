package org.moddy.bodyguard.event;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardVariant;

import java.util.List;

@Mod.EventBusSubscriber(modid = Bodyguard.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BodyguardSpawnEvent {

    private static final int MAX_BODYGUARDS_PER_PLAYER = 3;

    /**
     * Resuelve la variante del guardaespaldas según el bloque central.
     * Evaluado en tiempo de ejecución para evitar el choque en la fase <clinit>.
     */
    private static BodyguardVariant getVariantForBlock(Block block) {
        if (block == Blocks.IRON_BLOCK) return BodyguardVariant.IRON;
        if (block == Blocks.COPPER_BLOCK) return BodyguardVariant.COPPER;
        if (block == Blocks.GOLD_BLOCK) return BodyguardVariant.GOLD;
        if (block == Blocks.DIAMOND_BLOCK) return BodyguardVariant.DIAMOND;
        if (block == Blocks.EMERALD_BLOCK) return BodyguardVariant.EMERALD;
        if (block == Blocks.NETHERITE_BLOCK) return BodyguardVariant.NETHERITE;
        return null;
    }

    @SubscribeEvent
    public static void onBlockPlace(BlockEvent.EntityPlaceEvent event) {
        LevelAccessor level = event.getLevel();

        if (level.isClientSide() || !(event.getPlacedBlock().getBlock() instanceof CarvedPumpkinBlock)) {
            return;
        }

        BlockPos headPos = event.getPos();
        BlockPos centerPos = headPos.below();
        BlockPos basePos = centerPos.below();

        BlockState centerState = level.getBlockState(centerPos);
        BodyguardVariant variant = getVariantForBlock(centerState.getBlock());

        // Si el bloque central no corresponde a ninguna variante válida, cancelar
        if (variant == null) {
            return;
        }

        if (!isWool(level.getBlockState(basePos))) {
            return;
        }

        BlockPos arm1Pos = centerPos.east();
        BlockPos arm2Pos = centerPos.west();

        boolean validArms = isWool(level.getBlockState(arm1Pos)) && isWool(level.getBlockState(arm2Pos));

        if (!validArms) {
            arm1Pos = centerPos.north();
            arm2Pos = centerPos.south();
            validArms = isWool(level.getBlockState(arm1Pos)) && isWool(level.getBlockState(arm2Pos));
        }

        if (!validArms) {
            return;
        }

        // --- VALIDACIÓN DEL LÍMITE DE GUARDAESPALDAS ---
        if (event.getEntity() instanceof Player player && level instanceof ServerLevel serverLevel) {

            // Busca guardaespaldas en un área amplia que pertenezcan al jugador
            AABB searchBox = player.getBoundingBox().inflate(256.0D);
            List<BodyguardEntity> existingBodyguards = serverLevel.getEntitiesOfClass(
                    BodyguardEntity.class,
                    searchBox,
                    bodyguard -> bodyguard.isOwnedBy(player) && bodyguard.isAlive()
            );

            // Si alcanzó el límite, cancela la invocación y notifica al jugador
            if (existingBodyguards.size() >= MAX_BODYGUARDS_PER_PLAYER) {
                player.displayClientMessage(
                        Component.translatable("message.bodyguard.limit_reached", MAX_BODYGUARDS_PER_PLAYER),
                        true
                );
                return;
            }
        }

        // --- ESTRUCTURA VÁLIDA Y DENTRO DEL LÍMITE ---

        // 1. Destruir bloques de la estructura sin dropear ítems
        level.destroyBlock(headPos, false);
        level.destroyBlock(centerPos, false);
        level.destroyBlock(basePos, false);
        level.destroyBlock(arm1Pos, false);
        level.destroyBlock(arm2Pos, false);

        if (level instanceof ServerLevel serverLevel) {
            BodyguardEntity bodyguard = Bodyguard.BODYGUARD.get().create(serverLevel);

            if (bodyguard != null) {
                // Posicionar centrado sobre la base del bloque inferior
                bodyguard.moveTo(
                        centerPos.getX() + 0.5D,
                        centerPos.getY() - 1.0D,
                        centerPos.getZ() + 0.5D,
                        0.0F, 0.0F
                );

                // Asignar variante obtenida
                bodyguard.setVariant(variant);

                // Asignar dueño si fue invocado por un jugador
                if (event.getEntity() instanceof Player player) {
                    bodyguard.tame(player);
                }

                // Finalizar invocación
                bodyguard.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(centerPos), MobSpawnType.TRIGGERED, null, null);

                // Añadir al mundo
                serverLevel.addFreshEntity(bodyguard);
            }
        }
    }

    private static boolean isWool(BlockState state) {
        return state.is(BlockTags.WOOL);
    }
}