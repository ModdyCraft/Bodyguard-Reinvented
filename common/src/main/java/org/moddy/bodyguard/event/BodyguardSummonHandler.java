package org.moddy.bodyguard.event;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.moddy.bodyguard.api.BodyguardRegistry;
import org.moddy.bodyguard.api.BodyguardType;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.data.BodyguardTrackerData;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.platform.BodyguardServices;

public final class BodyguardSummonHandler {

    private BodyguardSummonHandler() {
    }

    public static boolean matchesSummonStructure(LevelAccessor level, BlockPos headPos, BlockState placedState) {
        if (!(placedState.getBlock() instanceof CarvedPumpkinBlock)) {
            return false;
        }
        return findStructure(level, headPos) != null;
    }

    /**
     * Attempts to summon a bodyguard from a wool-and-mineral T-structure topped with a Carved Pumpkin.
     *
     * @return {@code true} if the structure matched a bodyguard pattern (whether summoned or blocked by limit)
     */
    public static boolean trySummon(LevelAccessor level, BlockPos headPos, BlockState placedState, @Nullable Entity placer) {
        if (level.isClientSide() || !(placedState.getBlock() instanceof CarvedPumpkinBlock)) {
            return false;
        }

        SummonStructure structure = findStructure(level, headPos);
        if (structure == null) {
            return false;
        }

        // --- VALIDACIÓN GLOBAL DEL LÍMITE DE GUARDAESPALDAS ---
        int maxBodyguards = BodyguardConfig.maxBodyguardsPerPlayer();
        if (placer instanceof Player player && level instanceof ServerLevel serverLevel) {
            int activeCount = BodyguardTrackerData.get(serverLevel).getActiveCount(serverLevel, player.getUUID());
            if (activeCount >= maxBodyguards) {
                player.sendOverlayMessage(
                        Component.translatable("message.bodyguard.limit_reached", maxBodyguards)
                );
                return true;
            }
        }

        // --- ESTRUCTURA VÁLIDA Y DENTRO DEL LÍMITE ---
        level.destroyBlock(headPos, false);
        level.destroyBlock(structure.centerPos(), false);
        level.destroyBlock(structure.basePos(), false);
        level.destroyBlock(structure.arm1Pos(), false);
        level.destroyBlock(structure.arm2Pos(), false);

        if (level instanceof ServerLevel serverLevel) {
            BodyguardEntity bodyguard = BodyguardServices.PLATFORM
                    .getBodyguardEntityType()
                    .create(serverLevel, EntitySpawnReason.TRIGGERED);

            if (bodyguard != null) {
                BlockPos centerPos = structure.centerPos();
                BodyguardType type = structure.type();

                double spawnX = centerPos.getX() + 0.5D;
                double spawnY = centerPos.getY() - 1.0D;
                double spawnZ = centerPos.getZ() + 0.5D;

                bodyguard.snapTo(spawnX, spawnY, spawnZ, 0.0F, 0.0F);
                bodyguard.setBodyguardType(type);

                Player summoner = placer instanceof Player p ? p : null;
                if (summoner != null) {
                    bodyguard.tame(summoner);
                    BodyguardTrackerData.get(serverLevel).register(summoner.getUUID(), bodyguard.getUUID());
                }

                bodyguard.finalizeSpawn(
                        serverLevel,
                        serverLevel.getCurrentDifficultyAt(centerPos),
                        EntitySpawnReason.TRIGGERED,
                        null
                );

                serverLevel.addFreshEntity(bodyguard);
                type.getBehavior().onSpawn(bodyguard, serverLevel, summoner);

                // Efecto visual y sonoro de invocación
                serverLevel.playSound(
                        null,
                        centerPos,
                        type.getRepairSound(),
                        SoundSource.NEUTRAL,
                        1.0F,
                        1.0F
                );
                serverLevel.sendParticles(
                        type.getSummonParticle(),
                        spawnX,
                        spawnY + 1.0D,
                        spawnZ,
                        16,
                        0.45D,
                        0.6D,
                        0.45D,
                        0.05D
                );

                if (summoner instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, bodyguard);
                }
            }
        }

        return true;
    }

    private static @Nullable SummonStructure findStructure(LevelAccessor level, BlockPos headPos) {
        BlockPos centerPos = headPos.below();
        BlockPos basePos = centerPos.below();

        BlockState centerState = level.getBlockState(centerPos);
        BodyguardType type = BodyguardRegistry.getByCoreBlock(centerState.getBlock());
        if (type == null) {
            return null;
        }

        if (!isWool(level.getBlockState(basePos))) {
            return null;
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
            return null;
        }

        return new SummonStructure(type, centerPos, basePos, arm1Pos, arm2Pos);
    }

    private static boolean isWool(BlockState state) {
        return state.is(BlockTags.WOOL);
    }

    private record SummonStructure(
            BodyguardType type,
            BlockPos centerPos,
            BlockPos basePos,
            BlockPos arm1Pos,
            BlockPos arm2Pos
    ) {
    }
}
