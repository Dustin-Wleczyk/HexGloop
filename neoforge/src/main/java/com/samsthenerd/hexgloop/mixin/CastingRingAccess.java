package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv;
import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.msgs.MsgNewSpellPatternC2S;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.samsthenerd.hexgloop.network.OpenCastingGrid;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = StaffCastEnv.class, remap = false)
abstract class CastingRingAccess {
    @Definition(id = "ItemStaff", type = ItemStaff.class)
    @Expression("? instanceof ItemStaff")
    @ModifyExpressionValue(method = "handleNewPatternOnServer", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static boolean hexgloop$allowWornRing(boolean holdsStaff, @Local(argsOnly = true) ServerPlayer player,
                                                 @Local(argsOnly = true) MsgNewSpellPatternC2S message) {
        return holdsStaff || (message.handUsed() == InteractionHand.MAIN_HAND && OpenCastingGrid.canUseRing(player));
    }
}
