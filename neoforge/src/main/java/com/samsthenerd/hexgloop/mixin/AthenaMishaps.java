package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.samsthenerd.hexgloop.casting.Athena;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(value = CastingVM.class, remap = false)
abstract class AthenaMishaps {
    @WrapMethod(method = "executeOriginal")
    private CastResult hexgloop$catchMishap(Iota iota, ServerLevel level, SpellContinuation continuation,
                                           Operation<CastResult> original) {
        var result = original.call(iota, level, continuation);
        return Athena.handle((CastingVM) (Object) this, continuation, result);
    }
}
