package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.redstone.Orientation;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public final class BlockSlateLamp extends BlockCircleComponent {
    public BlockSlateLamp(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(ENERGIZED, false).setValue(BlockStateProperties.LIT, false));
    }

    public static int light(BlockState state) {
        return state.getValue(ENERGIZED) || state.getValue(BlockStateProperties.LIT) ? 15 : 0;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.LIT,
                context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block source,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide()) return;
        boolean redstone = level.hasNeighborSignal(pos);
        boolean lit = state.getValue(BlockStateProperties.LIT);
        if (lit == redstone) return;
        if (redstone) level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), Block.UPDATE_CLIENTS);
        else level.scheduleTick(pos, this, 4);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(BlockStateProperties.LIT) && !level.hasNeighborSignal(pos)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, false), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public boolean canEnterFromDirection(Direction direction, BlockPos pos, BlockState state, ServerLevel level) {
        return true;
    }

    @Override
    public EnumSet<Direction> possibleExitDirections(BlockPos pos, BlockState state, Level level) {
        return EnumSet.allOf(Direction.class);
    }

    @Override
    public ControlFlow acceptControlFlow(CastingImage image, CircleCastEnv env, Direction entry,
                                         BlockPos pos, BlockState state, ServerLevel level) {
        var directions = possibleExitDirections(pos, state, level);
        directions.remove(entry.getOpposite());
        return new ControlFlow.Continue(image, directions.stream().map(dir -> exitPositionFromDirection(pos, dir)).toList());
    }

    @Override
    public Direction normalDir(BlockPos pos, BlockState state, Level level, int recursionLeft) {
        return Direction.UP;
    }

    @Override
    public float particleHeight(BlockPos pos, BlockState state, Level level) {
        return 0.6f;
    }
}
