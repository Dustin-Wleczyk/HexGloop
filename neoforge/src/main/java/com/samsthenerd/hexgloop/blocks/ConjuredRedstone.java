package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.common.particles.ConjureParticleOptions;
import com.samsthenerd.hexgloop.blockentities.ConjuredRedstoneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

public final class ConjuredRedstone extends BaseEntityBlock {
    public ConjuredRedstone(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.POWER, 0));
    }

    @Override protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ConjuredRedstoneEntity(pos, state);
    }

    @Override protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override protected int getSignal(BlockState state, BlockGetter world, BlockPos pos, Direction dir) {
        return state.getValue(BlockStateProperties.POWER);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.POWER);
    }

    @Override public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
        if (random.nextInt(5) != 0 || !(world.getBlockEntity(pos) instanceof ConjuredRedstoneEntity data)) return;
        var point = Vec3.atLowerCornerOf(pos).add(random.nextDouble(), random.nextDouble(), random.nextDouble());
        int pigment = data.pigment().getColorProvider().getColor(world.getGameTime(), point);
        world.addParticle(new ConjureParticleOptions(pigment), point.x, point.y, point.z,
            random.nextDouble() * .04 - .02, random.nextDouble() * .05, random.nextDouble() * .04 - .02);
    }
}
