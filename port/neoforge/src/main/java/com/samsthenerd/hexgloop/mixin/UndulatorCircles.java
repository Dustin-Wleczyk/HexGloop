package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.samsthenerd.hexgloop.blocks.WaveLocus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CircleExecutionState.class, remap = false)
abstract class UndulatorCircles {
    @Shadow public BlockPos currentPos;

    @Inject(method = "tick", at = @At("HEAD"))
    private void hexgloop$recordWave(BlockEntityAbstractImpetus impetus, CallbackInfoReturnable<Boolean> callback,
                                     @Share("hexgloop_wave") LocalRef<BlockPos> previous) {
        previous.set(currentPos);
    }

    @Inject(method = "tick", at = @At("RETURN"))
    private void hexgloop$advanceWave(BlockEntityAbstractImpetus impetus, CallbackInfoReturnable<Boolean> callback,
                                      @Share("hexgloop_wave") LocalRef<BlockPos> previous) {
        if (!(impetus.getLevel() instanceof ServerLevel world)) return;
        var left = previous.get();
        if (callback.getReturnValueZ() && currentPos.equals(left)) return;
        WaveLocus.updateWave(world, left, false);
        if (callback.getReturnValueZ()) WaveLocus.updateWave(world, currentPos, true);
    }

    @Inject(method = "endExecution", at = @At("HEAD"))
    private void hexgloop$clearStoppedWave(BlockEntityAbstractImpetus impetus, CallbackInfo callback) {
        if (impetus.getLevel() instanceof ServerLevel world) WaveLocus.updateWave(world, currentPos, false);
    }
}
