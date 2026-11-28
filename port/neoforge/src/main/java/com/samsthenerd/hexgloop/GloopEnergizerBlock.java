package com.samsthenerd.hexgloop;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayDeque;
import java.util.HashSet;

public final class GloopEnergizerBlock extends BaseEntityBlock {
    static final int RADIUS = 4;

    public GloopEnergizerBlock(Properties properties) { super(properties); }

    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.MODEL; }
    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new GloopEnergizer(pos, state); }

    public static int connectedWaterBlocks(Level level, BlockPos origin) {
        var seen = new HashSet<BlockPos>();
        var pending = new ArrayDeque<BlockPos>();
        seen.add(origin);
        pending.add(origin);
        int count = 0;
        while (!pending.isEmpty()) {
            var current = pending.removeFirst();
            for (var direction : Direction.values()) {
                var next = current.relative(direction);
                if (next.distManhattan(origin) > RADIUS || !seen.add(next) || !level.hasChunkAt(next)
                    || !level.getFluidState(next).is(FluidTags.WATER)) continue;
                count++;
                pending.addLast(next);
            }
        }
        return count;
    }

    public static void strike(ServerLevel level, BlockPos strikePos) {
        if (level.getBlockEntity(strikePos) instanceof GloopEnergizer energizer) {
            energizer.craft(level, strikePos);
            return;
        }
        var seen = new HashSet<BlockPos>();
        var search = new ArrayDeque<BlockPos>();
        seen.add(strikePos);
        search.add(strikePos);
        while (!search.isEmpty()) {
            var next = search.removeLast();
            for (var direction : Direction.values()) {
                var neighbor = next.relative(direction);
                if (!level.hasChunkAt(neighbor) || !seen.add(neighbor)) continue;
                if (level.getBlockEntity(neighbor) instanceof GloopEnergizer energizer) {
                    energizer.craft(level, strikePos);
                    return;
                }
                if (neighbor.distManhattan(strikePos) <= RADIUS && level.getFluidState(neighbor).is(FluidTags.WATER)) {
                    search.add(neighbor);
                }
            }
        }
    }
}
