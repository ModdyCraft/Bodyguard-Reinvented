package org.moddy.bodyguard.event;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Bodyguard.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class BodyguardSpawnEvent {

    private static final int MAX_BODYGUARDS_PER_PLAYER = 3;

    private static final Map<Block, BodyguardVariant> CORE_BLOCKS = new HashMap<>() {{
        put(Blocks.IRON_BLOCK, BodyguardVariant.IRON);
        put(Blocks.COPPER_BLOCK, BodyguardVariant.COPPER);
        put(Blocks.GOLD_BLOCK, BodyguardVariant.GOLD);
        put(Blocks.DIAMOND_BLOCK, BodyguardVariant.DIAMOND);
        put(Blocks.EMERALD_BLOCK, BodyguardVariant.EMERALD);
        put(Blocks.NETHERITE_BLOCK, BodyguardVariant.NETHERITE);
    }};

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

        if (!CORE_BLOCKS.containsKey(centerState.getBlock())) {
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

            // Busca guardaespaldas en un área amplia alrededor que pertenezcan al jugador
            AABB searchBox = player.getBoundingBox().inflate(256.0D); // Radio de búsqueda de 256 bloques
            List<BodyguardEntity> existingBodyguards = serverLevel.getEntitiesOfClass(
                    BodyguardEntity.class,
                    searchBox,
                    bodyguard -> bodyguard.isOwnedBy(player) && bodyguard.isAlive()
            );

            // Si ya alcanzó o superó el límite de 3, cancela la invocación
            if (existingBodyguards.size() >= MAX_BODYGUARDS_PER_PLAYER) {
                player.displayClientMessage(
                        Component.translatable("message.bodyguard.limit_reached", MAX_BODYGUARDS_PER_PLAYER),
                        true
                );
                return;
            }
        }

        // --- ESTRUCTURA VÁLIDA Y DENTRO DEL LÍMITE ---

        // 1. Limpiar bloques de la estructura
        level.destroyBlock(headPos, false);
        level.destroyBlock(centerPos, false);
        level.destroyBlock(basePos, false);
        level.destroyBlock(arm1Pos, false);
        level.destroyBlock(arm2Pos, false);

        BodyguardVariant variant = CORE_BLOCKS.get(centerState.getBlock());

        if (level instanceof ServerLevel serverLevel) {
            BodyguardEntity bodyguard = Bodyguard.BODYGUARD.get().create(serverLevel);

            if (bodyguard != null) {
                // Posicionar centrado en la base del bloque inferior
                bodyguard.moveTo(
                        centerPos.getX() + 0.5D,
                        centerPos.getY() - 1.0D,
                        centerPos.getZ() + 0.5D,
                        0.0F, 0.0F
                );

                // Asignar variante
                bodyguard.setVariant(variant);

                // Asignar dueño si fue invocado por un jugador
                if (event.getEntity() instanceof Player player) {
                    bodyguard.tame(player);
                }

                // Notificar la invocación (Firma adaptada a 1.20.1)
                bodyguard.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(centerPos), MobSpawnType.TRIGGERED, null, null);

                // Añadir al mundo
                serverLevel.addFreshEntity(bodyguard);
            }
        }
    }

    private static boolean isWool(BlockState state) {
        return state.is(net.minecraft.tags.BlockTags.WOOL);
    }
}