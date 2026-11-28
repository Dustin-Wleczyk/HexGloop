package com.samsthenerd.hexgloop.mixin;

import com.samsthenerd.hexgloop.GloopEnergizerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LightningBolt.class)
abstract class LightningGlooping {
    @Shadow private BlockPos getStrikePosition() { throw new AssertionError(); }

    @Inject(method = "powerLightningRod", at = @At("HEAD"))
    private void hexgloop$craft(CallbackInfo callback) {
        if (((LightningBolt) (Object) this).level() instanceof ServerLevel level) {
            GloopEnergizerBlock.strike(level, getStrikePosition());
        }
    }
}
