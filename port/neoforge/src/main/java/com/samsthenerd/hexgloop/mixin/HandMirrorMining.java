package com.samsthenerd.hexgloop.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.items.HandMirror;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayerGameMode.class)
abstract class HandMirrorMining {
    @Shadow @Final protected ServerPlayer player;

    @WrapMethod(method = "destroyBlock")
    private boolean hexgloop$withMirroredMiningTool(BlockPos pos, Operation<Boolean> original) {
        return HandMirror.useMainHandTool(player, () -> original.call(pos));
    }

    @WrapOperation(method = {"handleBlockBreakAction", "incrementDestroyProgress"}, at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/block/state/BlockState;getDestroyProgress(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)F"))
    private float hexgloop$mirroredMiningSpeed(BlockState state, Player miner, BlockGetter world, BlockPos pos,
                                              Operation<Float> original) {
        return HandMirror.useMainHandTool(player, () -> original.call(state, miner, world, pos));
    }
}
