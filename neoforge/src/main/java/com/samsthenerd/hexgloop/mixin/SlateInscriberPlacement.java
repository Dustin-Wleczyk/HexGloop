package com.samsthenerd.hexgloop.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.samsthenerd.hexgloop.items.SlateInscriber;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CommonHooks.class, remap = false)
abstract class SlateInscriberPlacement {
    @WrapOperation(method = "onPlaceItemIntoWorld", at = @At(value = "INVOKE", target =
        "Lnet/minecraft/world/item/Item;useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;"))
    private static InteractionResult hexgloop$rememberSlatePlacement(Item item, UseOnContext context,
                                                                     Operation<InteractionResult> original,
                                                                     @Share("hexgloop$placedSlate") LocalIntRef placed) {
        var player = context.getPlayer();
        boolean creative = player != null && player.hasInfiniteMaterials();
        var result = original.call(item, context);
        if (item instanceof SlateInscriber && result.consumesAction()) placed.set(creative ? 2 : 1);
        return result;
    }

    // NeoForge can veto the placement after Item.useOn returns.
    @Inject(method = "onPlaceItemIntoWorld", at = @At("RETURN"))
    private static void hexgloop$commitSlatePlacement(UseOnContext context, CallbackInfoReturnable<InteractionResult> result,
                                                     @Share("hexgloop$placedSlate") LocalIntRef placed) {
        if (placed.get() != 0 && result.getReturnValue().consumesAction()) {
            SlateInscriber.finishPlacement(context.getItemInHand(), placed.get() == 1);
        }
    }
}
