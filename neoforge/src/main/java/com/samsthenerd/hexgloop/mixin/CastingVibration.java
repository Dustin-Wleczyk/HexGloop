package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.CastResult;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.ExecutionClientView;
import at.petrak.hexcasting.api.casting.eval.sideeffects.EvalSound;
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(CastingVM.class)
public abstract class CastingVibration {
    @WrapOperation(method = "queueExecuteAndWrapIotas", at = @At(value = "INVOKE",
        target = "Lat/petrak/hexcasting/api/casting/eval/CastingEnvironment;postExecution(Lat/petrak/hexcasting/api/casting/eval/CastResult;)V"))
    private void hexgloop$chooseCastSound(CastingEnvironment environment, CastResult result, Operation<Void> original,
                                         @Share("hexgloop$castSound") LocalRef<EvalSound> strongestSound) {
        original.call(environment, result);
        var current = strongestSound.get();
        strongestSound.set(current == null ? result.getSound() : current.greaterOf(result.getSound()));
    }

    @Inject(method = "queueExecuteAndWrapIotas", at = @At("RETURN"))
    private void hexgloop$emitCastVibration(List<Iota> iotas, ServerLevel world,
                                         CallbackInfoReturnable<ExecutionClientView> callback,
                                         @Share("hexgloop$castSound") LocalRef<EvalSound> strongestSound) {
        var sound = strongestSound.get();
        if (iotas.isEmpty() || sound == null || sound.sound() == null) return;
        var environment = ((CastingVM) (Object) this).getEnv();
        world.gameEvent(HexGloop.CASTING_VIBRATION, environment.mishapSprayPos(),
            GameEvent.Context.of(environment.getCastingEntity()));
    }
}
