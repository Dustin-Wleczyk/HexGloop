package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;

public final class MindWrench extends Item {
    public MindWrench(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var pos = context.getClickedPos();
        var level = context.getLevel();
        var state = level.getBlockState(pos);
        var energized = BlockCircleComponent.ENERGIZED;
        if (!(state.getBlock() instanceof BlockCircleComponent) || !state.hasProperty(energized)) {
            return InteractionResult.PASS;
        }
        if (!(level instanceof ServerLevel server)) {
            return InteractionResult.SUCCESS;
        }
        if (server.getBlockEntity(pos) instanceof BlockEntityAbstractImpetus impetus
                && impetus.getExecutionState() != null) {
            return InteractionResult.PASS;
        }
        return server.setBlockAndUpdate(pos, state.setValue(energized, !state.getValue(energized)))
                ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
