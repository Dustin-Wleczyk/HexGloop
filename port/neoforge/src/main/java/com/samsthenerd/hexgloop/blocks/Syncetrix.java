package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.circles.ICircleComponent;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;
import java.util.List;

public final class Syncetrix extends BlockCircleComponent {
    private static final int RANGE = 16;

    public Syncetrix(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ENERGIZED, false).setValue(BlockStateProperties.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.FACING, context.getNearestLookingDirection());
    }

    @Override
    public ControlFlow acceptControlFlow(CastingImage image, CircleCastEnv env, Direction incoming, BlockPos pos,
                                         BlockState state, ServerLevel world) {
        var facing = state.getValue(BlockStateProperties.FACING);
        var exit = destination(world, pos, facing);
        return new ControlFlow.Continue(image, exit == null ? List.of() : List.of(Pair.of(exit, facing)));
    }

    @Override
    public boolean canEnterFromDirection(Direction incoming, BlockPos pos, BlockState state, ServerLevel world) {
        return true;
    }

    @Override
    public EnumSet<Direction> possibleExitDirections(BlockPos pos, BlockState state, Level world) {
        var facing = state.getValue(BlockStateProperties.FACING);
        if (world instanceof ServerLevel server && destination(server, pos, facing) != null) return EnumSet.of(facing);
        return EnumSet.noneOf(Direction.class);
    }

    public static @Nullable BlockPos destination(ServerLevel world, BlockPos source, Direction direction) {
        var adjacent = source.relative(direction);
        if (!world.hasChunkAt(adjacent)) return null;
        var state = world.getBlockState(adjacent);
        if (state.getBlock() instanceof ICircleComponent component
            && component.canEnterFromDirection(direction, adjacent, state, world)) return adjacent;
        for (int distance = 2; distance <= RANGE; distance++) {
            var candidate = source.relative(direction, distance);
            if (!world.hasChunkAt(candidate)) return null;
            if (world.getBlockState(candidate).getBlock() instanceof Syncetrix) return candidate;
        }
        return null;
    }

    @Override
    public Direction normalDir(BlockPos pos, BlockState state, Level world, int recursionLeft) {
        return state.getValue(BlockStateProperties.FACING);
    }

    @Override
    public float particleHeight(BlockPos pos, BlockState state, Level world) {
        return 0.75f;
    }
}
