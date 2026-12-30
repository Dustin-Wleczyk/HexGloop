package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import com.samsthenerd.hexgloop.casting.mirror.HandMirrorCasting;
import com.samsthenerd.hexgloop.casting.mirror.MirrorBindings;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

@Mixin(value = CastingEnvironment.class, remap = false)
abstract class MirroredCastingHands {
    @Inject(method = "getPrimaryStacksForPlayer", at = @At("RETURN"), cancellable = true)
    private void hexgloop$reflectEmptyHand(InteractionHand castingHand, ServerPlayer caster,
                                          CallbackInfoReturnable<List<CastingEnvironment.HeldItemInfo>> result) {
        var hands = result.getReturnValue();
        var secondary = hands.getFirst();
        var env = (CastingEnvironment) (Object) this;
        var reflected = HandMirrorCasting.reflected(env, caster, secondary.hand());
        if (reflected != null) {
            result.setReturnValue(List.of(new CastingEnvironment.HeldItemInfo(reflected, secondary.hand()), secondary, hands.getLast()));
        } else if (secondary.stack().isEmpty()) {
            var pedestal = MirrorBindings.reflected(env, caster);
            if (pedestal != null) {
                result.setReturnValue(List.of(new CastingEnvironment.HeldItemInfo(pedestal, secondary.hand()), hands.getLast()));
            }
        }
    }

    @Inject(method = "getUsableStacksForPlayer", at = @At("RETURN"), cancellable = true)
    private void hexgloop$discoverHandMirror(CastingEnvironment.StackDiscoveryMode mode, InteractionHand castingHand,
                                          ServerPlayer caster, CallbackInfoReturnable<List<ItemStack>> result) {
        var env = (CastingEnvironment) (Object) this;
        var reflected = new ArrayList<ItemStack>();
        for (var hand : InteractionHand.values()) {
            if (hand == castingHand) continue;
            var stack = HandMirrorCasting.reflected(env, caster, hand);
            if (stack != null && !reflected.contains(stack)) reflected.add(stack);
        }
        if (!reflected.isEmpty()) {
            reflected.addAll(result.getReturnValue());
            result.setReturnValue(reflected);
        }
    }

    @Inject(method = "replaceItemForPlayer", at = @At("HEAD"), cancellable = true)
    private void hexgloop$replaceReflectedHand(Predicate<ItemStack> expected, ItemStack replacement,
                                              InteractionHand hand, ServerPlayer caster,
                                              CallbackInfoReturnable<Boolean> result) {
        if (caster == null) return;
        var env = (CastingEnvironment) (Object) this;
        if (HandMirrorCasting.replace(env, caster, hand, expected, replacement)
                || MirrorBindings.replace(env, caster, hand, expected, replacement)) result.setReturnValue(true);
    }
}
