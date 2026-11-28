package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import com.mojang.datafixers.util.Pair;
import com.samsthenerd.hexgloop.casting.AcceleratorBoost;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumSet;

public final class Accelerator extends BlockCircleComponent {
    private static final VoxelShape NORTH = box(0, 0, 4, 16, 16, 16);
    private static final VoxelShape SOUTH = box(0, 0, 0, 16, 16, 12);
    private static final VoxelShape EAST = box(0, 0, 0, 12, 16, 16);
    private static final VoxelShape WEST = box(4, 0, 0, 16, 16, 16);
    private static final VoxelShape UP = box(0, 0, 0, 16, 12, 16);
    private static final VoxelShape DOWN = box(0, 4, 0, 16, 16, 16);

    public Accelerator(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(ENERGIZED, false)
            .setValue(BlockStateProperties.FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.FACING,
            context.getNearestLookingDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(BlockStateProperties.FACING)) {
            case NORTH -> NORTH;
            case SOUTH -> SOUTH;
            case EAST -> EAST;
            case WEST -> WEST;
            case UP -> UP;
            case DOWN -> DOWN;
        };
    }

    @Override
    public ControlFlow acceptControlFlow(CastingImage image, CircleCastEnv env, Direction incoming, BlockPos pos,
                                         BlockState state, ServerLevel world) {
        var exits = possibleExitDirections(pos, state, world);
        exits.remove(incoming.getOpposite());
        return new ControlFlow.Continue(AcceleratorBoost.add(image, env),
            exits.stream().map(exit -> Pair.of(pos.relative(exit), exit)).toList());
    }

    @Override
    public boolean canEnterFromDirection(Direction incoming, BlockPos pos, BlockState state, ServerLevel world) {
        var normal = state.getValue(BlockStateProperties.FACING);
        return incoming != normal.getOpposite()
            && normalDirOfOther(pos.relative(incoming.getOpposite()), world, 16) == normal;
    }

    @Override
    public EnumSet<Direction> possibleExitDirections(BlockPos pos, BlockState state, Level world) {
        var normal = state.getValue(BlockStateProperties.FACING);
        var exits = EnumSet.allOf(Direction.class);
        exits.remove(normal);
        exits.remove(normal.getOpposite());
        return exits;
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
