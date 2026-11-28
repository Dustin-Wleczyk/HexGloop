package com.samsthenerd.hexgloop.mixin;

import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.ai.goal.CatSitOnBlockGoal;
import net.minecraft.world.level.LevelReader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CatSitOnBlockGoal.class)
abstract class CatSentinelBed {
    @Inject(method = "isValidTarget", at = @At("RETURN"), cancellable = true)
    private void hexgloop$allowBed(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> result) {
        if (!result.getReturnValue() && level.isEmptyBlock(pos.above())
                && level.getBlockState(pos).is(HexGloop.SENTINEL_BED.get())) result.setReturnValue(true);
    }
}
