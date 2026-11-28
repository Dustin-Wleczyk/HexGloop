package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.samsthenerd.hexgloop.casting.GloopyChestLoci;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CastingEnvironment.class)
abstract class SlateChestWithdrawal {
    @WrapOperation(method = "withdrawItem", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/world/item/ItemStack;shrink(I)V"))
    private void hexgloop$saveVisitedChest(ItemStack stack, int amount, Operation<Void> original) {
        original.call(stack, amount);
        if ((Object) this instanceof CircleCastEnv circle) GloopyChestLoci.markWithdrawn(circle, stack);
    }
}
