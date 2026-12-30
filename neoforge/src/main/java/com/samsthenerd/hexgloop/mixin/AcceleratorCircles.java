package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.circles.CircleExecutionState;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import com.samsthenerd.hexgloop.casting.AcceleratorBoost;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(CircleExecutionState.class)
abstract class AcceleratorCircles {
    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target =
        "Lat/petrak/hexcasting/api/casting/circles/ICircleComponent;acceptControlFlow(Lat/petrak/hexcasting/api/casting/eval/vm/CastingImage;Lat/petrak/hexcasting/api/casting/eval/env/CircleCastEnv;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;)Lat/petrak/hexcasting/api/casting/circles/ICircleComponent$ControlFlow;"), index = 0)
    private CastingImage hexgloop$ageBoosts(CastingImage image) {
        return AcceleratorBoost.age(image);
    }
}
