package org.moddy.bodyguard.event;

import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.moddy.bodyguard.Bodyguard;
import org.moddy.bodyguard.config.BodyguardConfig;
import org.moddy.bodyguard.data.BodyguardTrackerData;
import org.moddy.bodyguard.entity.BodyguardEntity;
import org.moddy.bodyguard.entity.BodyguardVariant;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = Bodyguard.MODID)
public class BodyguardSpawnEvent {

    private static final Map<Block, BodyguardVariant> CORE_BLOCKS = createCoreBlockMap();

    private static Map<Block, BodyguardVariant> createCoreBlockMap() {
        Map<Block, BodyguardVariant> map = new HashMap<>();
        map.put(Blocks.IRON_BLOCK, BodyguardVariant.IRON);
        Blocks.COPPER_BLOCK.weathering().forEach(block -> map.put(block, BodyguardVariant.COPPER));
        Blocks.COPPER_BLOCK.waxed().forEach(block -> map.put(block, BodyguardVariant.COPPER));
        map.put(Blocks.GOLD_BLOCK, BodyguardVariant.GOLD);
        map.put(Blocks.DIAMOND_BLOCK, BodyguardVariant.DIAMOND);
        map.put(Blocks.EMERALD_BLOCK, BodyguardVariant.EMERALD);
        map.put(Blocks.NETHERITE_BLOCK, BodyguardVariant.NETHERITE);
        return Map.copyOf(map);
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

        // --- VALIDACIÓN GLOBAL DEL LÍMITE DE GUARDAESPALDAS ---
        int maxBodyguards = BodyguardConfig.MAX_BODYGUARDS_PER_PLAYER.get();
        if (event.getEntity() instanceof Player player && level instanceof ServerLevel serverLevel) {
            int activeCount = BodyguardTrackerData.get(serverLevel).getActiveCount(serverLevel, player.getUUID());
            if (activeCount >= maxBodyguards) {
                player.sendOverlayMessage(
                        Component.translatable("message.bodyguard.limit_reached", maxBodyguards)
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
                double spawnX = centerPos.getX() + 0.5D;
                double spawnY = centerPos.getY() - 1.0D;
                double spawnZ = centerPos.getZ() + 0.5D;

                bodyguard.snapTo(spawnX, spawnY, spawnZ, 0.0F, 0.0F);
                bodyguard.setVariant(variant);

                if (event.getEntity() instanceof Player player) {
                    bodyguard.tame(player);
                    BodyguardTrackerData.get(serverLevel).register(player.getUUID(), bodyguard.getUUID());
                }

                bodyguard.finalizeSpawn(
                        serverLevel,
                        serverLevel.getCurrentDifficultyAt(centerPos),
                        EntitySpawnReason.TRIGGERED,
                        null
                );

                serverLevel.addFreshEntity(bodyguard);

                // Efecto visual y sonoro de invocación
                serverLevel.playSound(
                        null,
                        centerPos,
                        variant.getRepairSound(),
                        SoundSource.NEUTRAL,
                        1.0F,
                        1.0F
                );
                serverLevel.sendParticles(
                        variant == BodyguardVariant.NETHERITE ? ParticleTypes.FLAME : ParticleTypes.HAPPY_VILLAGER,
                        spawnX,
                        spawnY + 1.0D,
                        spawnZ,
                        16,
                        0.45D,
                        0.6D,
                        0.45D,
                        0.05D
                );

                if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                    CriteriaTriggers.SUMMONED_ENTITY.trigger(serverPlayer, bodyguard);
                }
            }
        }
    }

    private static boolean isWool(BlockState state) {
        return state.is(BlockTags.WOOL);
    }
}
