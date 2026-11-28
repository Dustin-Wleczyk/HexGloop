package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.common.casting.actions.raycast.OpBlockAxisRaycast;
import at.petrak.hexcasting.common.casting.actions.raycast.OpBlockRaycast;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = {OpBlockRaycast.class, OpBlockAxisRaycast.class}, remap = false)
abstract class HexxedGlassRaycasts {
    @WrapOperation(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"))
    private BlockHitResult hexgloop$skipHexxedGlass(ServerLevel world, ClipContext context, Operation<BlockHitResult> original) {
        return original.call(world, new ClipContext(context.getFrom(), context.getTo(), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.NONE, CollisionContext.empty()) {
            @Override
            public VoxelShape getBlockShape(BlockState state, BlockGetter level, BlockPos pos) {
                return state.is(HexGloop.HEXXED_GLASS.get()) ? Shapes.empty() : context.getBlockShape(state, level, pos);
            }

            @Override
            public VoxelShape getFluidShape(FluidState state, BlockGetter level, BlockPos pos) {
                return context.getFluidShape(state, level, pos);
            }
        });
    }
}
