package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.ParenthesizedOperationResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.common.casting.actions.escaping.OpReadIntoParens;
import com.samsthenerd.hexgloop.casting.CasterCoinActions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = OpReadIntoParens.class, remap = false)
abstract class CasterCoinReadIntoParens {
    @Inject(method = "operateInParens", at = @At("RETURN"), cancellable = true)
    private void hexgloop$settleCoinRead(CastingEnvironment env, CastingImage image, SpellContinuation continuation, Iota thisIota,
                                        CallbackInfoReturnable<ParenthesizedOperationResult> callback) {
        var result = callback.getReturnValue();
        var settled = CasterCoinActions.settleParenthesizedRead(env, result);
        if (settled != result) callback.setReturnValue(settled);
    }
}
