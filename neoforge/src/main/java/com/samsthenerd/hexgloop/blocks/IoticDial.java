package com.samsthenerd.hexgloop.blocks;

import com.samsthenerd.hexgloop.blockentities.IoticDialEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Prediction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class IoticDial extends BaseEntityBlock {
    public static final IntegerProperty SELECTED = IntegerProperty.create("selected", 0, 6);

    public IoticDial(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.NORTH)
            .setValue(SELECTED, 0));
    }

    @Override protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new IoticDialEntity(pos, state);
    }

    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BlockStateProperties.FACING, SELECTED);
    }

    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.FACING, context.getNearestLookingDirection().getOpposite());
    }

    @Override protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(BlockStateProperties.FACING)) {
            case NORTH -> box(0, 0, 11, 16, 16, 16);
            case SOUTH -> box(0, 0, 0, 16, 16, 5);
            case EAST -> box(0, 0, 0, 5, 16, 16);
            case WEST -> box(11, 0, 0, 16, 16, 16);
            case UP -> box(0, 0, 0, 16, 5, 16);
            case DOWN -> box(0, 11, 0, 16, 16, 16);
        };
    }

    @Override protected InteractionResult useItemOn(ItemStack held, BlockState state, Level world, BlockPos pos,
                                                    Player player, InteractionHand hand, BlockHitResult hit) {
        return useDial(state, world, pos, player, held, hit);
    }

    @Override protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        return useDial(state, world, pos, player, ItemStack.EMPTY, hit);
    }

    private InteractionResult useDial(BlockState state, Level world, BlockPos pos, Player player, ItemStack held, BlockHitResult hit) {
        if (!(world.getBlockEntity(pos) instanceof IoticDialEntity dial)) return InteractionResult.PASS;
        if (dial.accepts(held)) {
            if (!world.isClientSide()) dial.insert(held);
        } else if (dial.hasFocus() && player.isShiftKeyDown()) {
            if (!world.isClientSide()) player.getInventory().placeItemBackInInventory(dial.removeFocus(), Prediction.SERVER_ONLY);
        } else if (dial.hasFocus() && hit.getDirection() == state.getValue(BlockStateProperties.FACING)) {
            if (!world.isClientSide()) dial.select(page(hit.getDirection(), hit.getLocation().subtract(Vec3.atLowerCornerOf(pos))));
        } else return InteractionResult.PASS;
        return InteractionResult.SUCCESS;
    }

    public static int page(Direction face, Vec3 position) {
        double x = switch (face) {
            case WEST -> position.z;
            case EAST -> 1 - position.z;
            case NORTH -> 1 - position.x;
            default -> position.x;
        };
        double y = switch (face) {
            case UP -> 1 - position.z;
            case DOWN -> position.z;
            default -> position.y;
        };
        double angle = (Math.atan2(y - .5, x - .5) + 2 * Math.PI) % (2 * Math.PI);
        return Math.floorMod(1 - (int)Math.floor(6 * angle / (2 * Math.PI)), 6) + 1;
    }

    @Override protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override protected int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos, Direction direction) {
        return state.getValue(SELECTED);
    }
}
