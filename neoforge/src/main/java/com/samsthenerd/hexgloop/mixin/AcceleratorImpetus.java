package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.casting.AcceleratorBoost;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntityAbstractImpetus.class)
abstract class AcceleratorImpetus {
    @Unique private static final int HEXGLOOP_MAX_IMMEDIATE_STEPS = 64;
    @Unique private boolean hexgloop$stepping;
    @Unique private boolean hexgloop$stepAgain;
    @Unique private int hexgloop$immediateSteps;

    @WrapMethod(method = "tickExecution")
    private void hexgloop$continueImmediately(Operation<Void> original) {
        if (hexgloop$stepping) return;
        hexgloop$stepping = true;
        try {
            do {
                hexgloop$stepAgain = false;
                original.call();
            } while (hexgloop$stepAgain);
        } finally {
            hexgloop$stepping = false;
            hexgloop$stepAgain = false;
            hexgloop$immediateSteps = 0;
        }
    }

    @WrapOperation(method = "tickExecution", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/level/Level;scheduleTick(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/Block;I)V"))
    private void hexgloop$scheduleNextStep(Level level, BlockPos pos, Block block, int delay, Operation<Void> original) {
        var execution = ((BlockEntityAbstractImpetus) (Object) this).getExecutionState();
        int boosted = execution == null ? delay : AcceleratorBoost.delay(execution.currentImage, delay);
        if (boosted < 0 && hexgloop$immediateSteps < HEXGLOOP_MAX_IMMEDIATE_STEPS) {
            hexgloop$immediateSteps++;
            hexgloop$stepAgain = true;
        } else {
            original.call(level, pos, block, boosted < 0 ? 1 : boosted);
        }
    }
}
