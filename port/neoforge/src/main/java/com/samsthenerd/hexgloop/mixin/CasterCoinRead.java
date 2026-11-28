package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.OperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.common.casting.actions.rw.OpRead;
import at.petrak.hexcasting.common.casting.actions.rw.OpTheCoolerRead;
import com.samsthenerd.hexgloop.casting.CasterCoinActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {OpRead.class, OpTheCoolerRead.class}, remap = false)
abstract class CasterCoinRead {
    @Inject(method = "operate", at = @At("RETURN"), cancellable = true)
    private void hexgloop$settleCoinRead(CastingEnvironment env, CastingImage image, SpellContinuation continuation,
                                        CallbackInfoReturnable<OperationResult> callback) {
        var result = callback.getReturnValue();
        var settled = CasterCoinActions.settleRead(env, image, result, (Object) this instanceof OpTheCoolerRead);
        if (settled != result) callback.setReturnValue(settled);
    }
}
