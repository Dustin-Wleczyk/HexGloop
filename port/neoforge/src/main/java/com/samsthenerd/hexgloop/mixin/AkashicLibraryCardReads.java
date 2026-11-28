package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.common.casting.actions.akashic.OpAkashicRead;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.samsthenerd.hexgloop.casting.AkashicCardLookup;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(value = OpAkashicRead.class, targets = "ram.talia.hexal.common.casting.actions.everbook.OpEverbookWrite", remap = false)
abstract class AkashicLibraryCardReads {
    @ModifyExpressionValue(method = "execute", at = {
        @At(value = "INVOKE", ordinal = 0,
            target = "Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;getWorld()Lnet/minecraft/server/level/ServerLevel;"),
        @At(value = "INVOKE", ordinal = 1,
            target = "Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;getWorld()Lnet/minecraft/server/level/ServerLevel;")
    }, require = 2, expect = 2)
    private ServerLevel hexgloop$resolveCard(ServerLevel local, @Local(argsOnly = true) CastingEnvironment env) {
        return AkashicCardLookup.resolve(env, local);
    }
}
