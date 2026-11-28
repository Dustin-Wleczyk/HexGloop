package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.castables.SpellAction;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.common.casting.actions.rw.OpTheCoolerWrite;
import at.petrak.hexcasting.common.casting.actions.rw.OpWrite;
import com.samsthenerd.hexgloop.casting.CasterCoinActions;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = {OpWrite.class, OpTheCoolerWrite.class}, remap = false)
abstract class CasterCoinWrite {
    @Inject(method = "execute", at = @At("RETURN"), cancellable = true)
    private void hexgloop$settleCoinWriter(List<Iota> args, CastingEnvironment env,
                                          CallbackInfoReturnable<SpellAction.Result> callback) {
        var result = callback.getReturnValue();
        var settled = CasterCoinActions.settleWrite(args, env, result, (Object) this instanceof OpTheCoolerWrite);
        if (settled != result) callback.setReturnValue(settled);
    }
}
