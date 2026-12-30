package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.EnumSet;

public final class WaveLocus extends BlockCircleComponent {
    public WaveLocus(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ENERGIZED, false).setValue(BlockStateProperties.POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.POWERED);
    }

    @Override
    public ControlFlow acceptControlFlow(CastingImage image, CircleCastEnv env, Direction incoming, BlockPos pos,
                                         BlockState state, ServerLevel world) {
        var exits = possibleExitDirections(pos, state, world);
        exits.remove(incoming.getOpposite());
        return new ControlFlow.Continue(image, exits.stream().map(direction -> exitPositionFromDirection(pos, direction)).toList());
    }

    @Override
    public boolean canEnterFromDirection(Direction incoming, BlockPos pos, BlockState state, ServerLevel world) {
        return true;
    }

    @Override
    public EnumSet<Direction> possibleExitDirections(BlockPos pos, BlockState state, Level world) {
        return EnumSet.allOf(Direction.class);
    }

    @Override
    public Direction normalDir(BlockPos pos, BlockState state, Level world, int recursionLeft) {
        return Direction.UP;
    }

    @Override
    public float particleHeight(BlockPos pos, BlockState state, Level world) {
        return 0.6f;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter world, BlockPos pos, Direction direction) {
        return state.getValue(BlockStateProperties.POWERED) ? 15 : 0;
    }

    @Override
    public BlockState endEnergized(BlockPos pos, BlockState state, Level world) {
        return super.endEnergized(pos, state.setValue(BlockStateProperties.POWERED, false), world);
    }

    public static void updateWave(ServerLevel world, BlockPos pos, boolean present) {
        if (!world.hasChunkAt(pos)) return;
        var state = world.getBlockState(pos);
        if (state.getBlock() instanceof WaveLocus && state.getValue(BlockStateProperties.POWERED) != present) {
            world.setBlockAndUpdate(pos, state.setValue(BlockStateProperties.POWERED, present));
        }
    }
}
