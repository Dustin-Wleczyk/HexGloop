package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.samsthenerd.hexgloop.network.OpenCastingGrid;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GuiSpellcasting.class, remap = false)
abstract class CastingRingGrid {
    @Shadow @Final private InteractionHand handOpenedWith;

    @ModifyExpressionValue(method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z"))
    private boolean hexgloop$keepEmptyHandGrid(boolean empty) {
        return empty && !hexgloop$hasRingForGrid();
    }

    @ModifyExpressionValue(method = "tick",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean hexgloop$keepWornRingGrid(boolean isStaff) {
        return isStaff || hexgloop$hasRingForGrid();
    }

    @Inject(method = "hexSize", at = @At("RETURN"), cancellable = true)
    private void hexgloop$largerRingHexes(CallbackInfoReturnable<Float> result) {
        var player = Minecraft.getInstance().player;
        if (hexgloop$hasRingForGrid() && player != null && !player.isHolding(stack -> stack.is(HexTags.Items.STAVES))) {
            result.setReturnValue(result.getReturnValue() * 1.5f);
        }
    }

    @Unique
    private boolean hexgloop$hasRingForGrid() {
        return handOpenedWith == InteractionHand.MAIN_HAND
                && OpenCastingGrid.canUseRing(Minecraft.getInstance().player);
    }
}
