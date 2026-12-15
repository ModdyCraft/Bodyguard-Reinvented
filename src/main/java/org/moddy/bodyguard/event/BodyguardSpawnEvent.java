package org.moddy.bodyguard.event;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardVariant;

import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Bodyguard.MODID)
public class BodyguardSpawnEvent {

    private static final int MAX_BODYGUARDS_PER_PLAYER = 3;

    private static final Map<Block, BodyguardVariant> CORE_BLOCKS = Map.of(
            Blocks.IRON_BLOCK, BodyguardVariant.IRON,
            Blocks.COPPER_BLOCK.weathering().unaffected(), BodyguardVariant.COPPER,
            Blocks.GOLD_BLOCK, BodyguardVariant.GOLD,
            Blocks.DIAMOND_BLOCK, BodyguardVariant.DIAMOND,
            Blocks.EMERALD_BLOCK, BodyguardVariant.EMERALD,
            Blocks.NETHERITE_BLOCK, BodyguardVariant.NETHERITE
    );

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

            AABB searchBox = player.getBoundingBox().inflate(256.0D);
            List<BodyguardEntity> existingBodyguards = serverLevel.getEntitiesOfClass(
                    BodyguardEntity.class,
                    searchBox,
                    bodyguard -> bodyguard.isOwnedBy(player) && bodyguard.isAlive()
            );

            if (existingBodyguards.size() >= MAX_BODYGUARDS_PER_PLAYER) {
                player.sendOverlayMessage(
                        Component.translatable("message.bodyguard.limit_reached", MAX_BODYGUARDS_PER_PLAYER)
                );
                return;
            }
        }

        // --- ESTRUCTURA VÁLIDA Y DENTRO DEL LÍMITE ---
        level.destroyBlock(headPos, false);
        level.destroyBlock(centerPos, false);
        level.destroyBlock(basePos, false);
        level.destroyBlock(arm1Pos, false);
        level.destroyBlock(arm2Pos, false);

        BodyguardVariant variant = CORE_BLOCKS.get(centerState.getBlock());

        if (level instanceof ServerLevel serverLevel) {
            BodyguardEntity bodyguard = Bodyguard.BODYGUARD.get().create(serverLevel, EntitySpawnReason.TRIGGERED);

            if (bodyguard != null) {
                bodyguard.snapTo(
                        centerPos.getX() + 0.5D,
                        centerPos.getY() - 1.0D,
                        centerPos.getZ() + 0.5D,
                        0.0F,
                        0.0F
                );

                bodyguard.setVariant(variant);

                if (event.getEntity() instanceof Player player) {
                    bodyguard.tame(player);
                }

                bodyguard.finalizeSpawn(
                        serverLevel,
                        serverLevel.getCurrentDifficultyAt(centerPos),
                        EntitySpawnReason.TRIGGERED,
                        null
                );

                serverLevel.addFreshEntity(bodyguard);
            }
        }
    }

    private static boolean isWool(BlockState state) {
        return state.is(BlockTags.WOOL);
    }
}