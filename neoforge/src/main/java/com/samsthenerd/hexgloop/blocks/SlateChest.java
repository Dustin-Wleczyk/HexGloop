package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.circles.ICircleComponent;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blockentities.SlateChestEntity;
import com.samsthenerd.hexgloop.casting.GloopyChestLoci;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;

import java.util.EnumSet;

public final class SlateChest extends ChestBlock implements ICircleComponent {
    private final boolean gloopy;

    public SlateChest(Properties properties, boolean gloopy) {
        super(HexGloop.SLATE_CHEST_ENTITY::get, SoundEvents.CHEST_OPEN, SoundEvents.CHEST_CLOSE, properties);
        this.gloopy = gloopy;
        registerDefaultState(defaultBlockState().setValue(BlockCircleComponent.ENERGIZED, false));
    }

    public boolean isGloopy() {
        return gloopy;
    }

    @Override
    public boolean chestCanConnectTo(BlockState neighbor) {
        return false;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BlockCircleComponent.ENERGIZED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SlateChestEntity(pos, state);
    }

    @Override
    public ControlFlow acceptControlFlow(CastingImage image, CircleCastEnv env, Direction incoming, BlockPos pos,
                                         BlockState state, ServerLevel world) {
        var exits = possibleExitDirections(pos, state, world);
        exits.remove(incoming.getOpposite());
        return new ControlFlow.Continue(gloopy ? GloopyChestLoci.visit(image, pos) : image,
            exits.stream().map(exit -> exitPositionFromDirection(pos, exit)).toList());
    }

    @Override
    public boolean canEnterFromDirection(Direction incoming, BlockPos pos, BlockState state, ServerLevel world) {
        return incoming.getAxis().isHorizontal()
            && BlockCircleComponent.normalDirOfOther(pos.relative(incoming.getOpposite()), world, 16) == Direction.UP;
    }

    @Override
    public EnumSet<Direction> possibleExitDirections(BlockPos pos, BlockState state, Level world) {
        return EnumSet.of(Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST);
    }

    @Override
    public boolean isEnergized(BlockPos pos, BlockState state, Level world) {
        return state.getValue(BlockCircleComponent.ENERGIZED);
    }

    @Override
    public BlockState startEnergized(BlockPos pos, BlockState state, Level world) {
        var updated = state.setValue(BlockCircleComponent.ENERGIZED, true);
        world.setBlockAndUpdate(pos, updated);
        return updated;
    }

    @Override
    public BlockState endEnergized(BlockPos pos, BlockState state, Level world) {
        var updated = state.setValue(BlockCircleComponent.ENERGIZED, false);
        world.setBlockAndUpdate(pos, updated);
        return updated;
    }
}
