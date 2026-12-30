package com.samsthenerd.hexgloop.blocks;

import at.petrak.hexcasting.api.HexAPI;
import com.samsthenerd.hexgloop.client.EnlightenmentStatus;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockEnlightenedCollision extends HalfTransparentBlock {
    private final boolean bridge;

    public BlockEnlightenedCollision(Properties properties, boolean bridge) {
        super(properties);
        this.bridge = bridge;
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean enlightened = context instanceof EntityCollisionContext entity
                && entity.getEntity() instanceof Player player && isEnlightened(player);
        return enlightened == bridge ? state.getShape(level, pos, context) : Shapes.empty();
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) { return 1.0f; }

    @Override
    protected boolean propagatesSkylightDown(BlockState state) { return true; }

    private static boolean isEnlightened(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            var advancement = serverPlayer.level().getServer().getAdvancements().get(HexAPI.modLoc("enlightenment"));
            return advancement != null && serverPlayer.getAdvancements().getOrStartProgress(advancement).isDone();
        }
        return player.level().isClientSide() && EnlightenmentStatus.isLocalPlayerEnlightened(player);
    }
}
