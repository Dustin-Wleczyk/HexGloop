package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import com.samsthenerd.hexgloop.blocks.WaveLocus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BlockEntityAbstractImpetus.class, remap = false)
abstract class UndulatorImpetus {
    @Inject(method = "startExecution", at = @At("RETURN"))
    private void hexgloop$startWave(ServerPlayer caster, CallbackInfo callback) {
        var impetus = (BlockEntityAbstractImpetus) (Object) this;
        if (!(impetus.getLevel() instanceof ServerLevel world)) return;
        var state = impetus.getExecutionState();
        if (state != null) {
            WaveLocus.updateWave(world, state.currentPos, true);
        }
    }
}
