package com.samsthenerd.hexgloop.mixin;

import com.samsthenerd.hexgloop.casting.MindOrchard;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
abstract class LegacyMindOrchard {
    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void hexgloop$readLegacyOrchard(ValueInput input, CallbackInfo callback) {
        MindOrchard.readLegacy((ServerPlayer) (Object) this, input);
    }
}
