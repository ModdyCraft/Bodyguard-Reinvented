package org.moddy.bodyguard.fabric.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import org.moddy.bodyguard.event.BodyguardSummonHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Prevents vanilla golem spawning (e.g. Copper Golem on a Copper Block) from consuming
 * a valid Bodyguard T-structure before {@link BlockMixin} triggers summoning with the placing player.
 */
@Mixin(CarvedPumpkinBlock.class)
public abstract class CarvedPumpkinBlockMixin {

    @Inject(method = "trySpawnGolem", at = @At("HEAD"), cancellable = true)
    private void bodyguard$preventVanillaGolemOverlap(Level level, BlockPos pos, CallbackInfo ci) {
        if (!level.isClientSide() && BodyguardSummonHandler.matchesSummonStructure(level, pos, level.getBlockState(pos))) {
            ci.cancel();
        }
    }
}
