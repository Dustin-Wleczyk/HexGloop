package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blockentities.BlockEntityPedestal;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumSet;

public final class BlockPedestal extends BlockCircleComponent implements EntityBlock {
    public enum Variant { STANDARD, MIND, MIRROR }

    public static final BooleanProperty MINDFUL = BooleanProperty.create("mindful");
    private final Variant variant;

    public BlockPedestal(Properties properties) {
        this(properties, Variant.STANDARD);
    }

    public BlockPedestal(Properties properties, Variant variant) {
        super(properties);
        this.variant = variant;
        registerDefaultState(stateDefinition.any().setValue(ENERGIZED, false)
                .setValue(MINDFUL, false).setValue(BlockStateProperties.FACING, Direction.NORTH));
    }

    public boolean hasMindStorage() { return variant == Variant.MIND; }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockStateProperties.FACING, MINDFUL);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(BlockStateProperties.FACING, context.getClickedFace());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(BlockStateProperties.FACING)) {
            case NORTH -> box(0, 0, 4, 16, 16, 16);
            case SOUTH -> box(0, 0, 0, 16, 16, 12);
            case EAST -> box(0, 0, 0, 12, 16, 16);
            case WEST -> box(4, 0, 0, 16, 16, 16);
            case UP -> box(0, 0, 0, 16, 12, 16);
            case DOWN -> box(0, 4, 0, 16, 16, 16);
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BlockEntityPedestal(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level world, BlockState state, BlockEntityType<T> type) {
        if (!(world instanceof ServerLevel server)
                || type != HexGloop.PEDESTAL_ENTITY.get()) return null;
        return (level, pos, current, entity) -> {
            var pedestal = (BlockEntityPedestal) entity;
            pedestal.collectDroppedItem(server);
            pedestal.transferStoredMind(server);
            pedestal.tickDisplay(server);
        };
    }

    @Override
    protected InteractionResult useItemOn(ItemStack held, BlockState state, Level world, BlockPos pos,
                                          Player player, InteractionHand hand, BlockHitResult hit) {
        return world.getBlockEntity(pos) instanceof BlockEntityPedestal pedestal
                ? pedestal.use(player, hand) : InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        return world.getBlockEntity(pos) instanceof BlockEntityPedestal pedestal
                ? pedestal.use(player, InteractionHand.MAIN_HAND) : InteractionResult.PASS;
    }

    @Override
    public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos, Direction direction) {
        if (!(world.getBlockEntity(pos) instanceof BlockEntityPedestal pedestal)) return 0;
        var stored = pedestal.stored();
        return stored.isEmpty() ? 0 : 1 + (14 * stored.getCount()) / stored.getMaxStackSize();
    }

    @Override
    public Direction normalDir(BlockPos pos, BlockState state, Level world, int remaining) {
        return state.getValue(BlockStateProperties.FACING);
    }

    @Override
    public float particleHeight(BlockPos pos, BlockState state, Level world) {
        return .3f;
    }

    @Override
    public boolean canEnterFromDirection(Direction entry, BlockPos pos, BlockState state, ServerLevel world) {
        return entry != normalDir(pos, state, world);
    }

    @Override
    public EnumSet<Direction> possibleExitDirections(BlockPos pos, BlockState state, Level world) {
        var normal = normalDir(pos, state, world);
        var directions = EnumSet.allOf(Direction.class);
        directions.remove(normal);
        directions.remove(normal.getOpposite());
        return directions;
    }

    @Override
    public ControlFlow acceptControlFlow(CastingImage image, CircleCastEnv env, Direction entry, BlockPos pos,
                                         BlockState state, ServerLevel world) {
        if (!(world.getBlockEntity(pos) instanceof BlockEntityPedestal pedestal)) return new ControlFlow.Stop();
        var directions = possibleExitDirections(pos, state, world);
        directions.remove(entry.getOpposite());
        var exits = directions.stream().map(dir -> exitPositionFromDirection(pos, dir)).toList();
        var iota = pedestal.circleIota();
        if (iota == null || (!(iota instanceof PatternIota)
                && (variant != Variant.MIRROR || (image.getParenCount() == 0 && !image.getEscapeNext())))) {
            return new ControlFlow.Continue(image, exits);
        }
        var vm = new CastingVM(image, env);
        var result = vm.queueExecuteAndWrapIota(iota, world);
        return result.getResolutionType().getSuccess()
                ? new ControlFlow.Continue(vm.getImage(), exits) : new ControlFlow.Stop();
    }
}
