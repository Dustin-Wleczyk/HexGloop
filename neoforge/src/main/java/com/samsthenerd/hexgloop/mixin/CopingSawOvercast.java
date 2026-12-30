package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.env.PlayerBasedCastEnv;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PlayerBasedCastEnv.class, remap = false)
abstract class CopingSawOvercast {
    @Shadow @Final protected ServerPlayer caster;

    @Inject(method = "canOvercast", at = @At("HEAD"), cancellable = true)
    private void hexgloop$keepHealthWithSaw(CallbackInfoReturnable<Boolean> callback) {
        var inventory = caster.getInventory();
        for (int slot = 0; slot < Inventory.getSelectionSize(); slot++) {
            if (inventory.getItem(slot).is(HexGloop.COPING_SAW.get())) {
                callback.setReturnValue(false);
                return;
            }
        }
    }
}
