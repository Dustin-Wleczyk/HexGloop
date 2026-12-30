package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.samsthenerd.hexgloop.blocks.Syncetrix;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = CircleExecutionState.class, remap = false)
abstract class SyncetrixCircles {
    // Initial discovery normally visits only neighbors. Use the same destination that the wave will use.
    @WrapOperation(method = "createNew", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/BlockPos;relative(Lnet/minecraft/core/Direction;)Lnet/minecraft/core/BlockPos;",
        ordinal = 1))
    private static BlockPos hexgloop$discoverRemoteLocus(BlockPos pos, Direction facing, Operation<BlockPos> original,
                                                         @Local ServerLevel world, @Local BlockState state) {
        if (state.getBlock() instanceof Syncetrix) {
            var destination = Syncetrix.destination(world, pos, facing);
            if (destination != null) return destination;
        }
        return original.call(pos, facing);
    }
}
