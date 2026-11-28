package com.samsthenerd.hexgloop.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.samsthenerd.hexgloop.items.HandMirrorUse;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
abstract class HandMirrorUsingItem {
    @WrapMethod(method = {"updatingUsingItem", "releaseUsingItem"})
    private void hexgloop$advanceReflectedUse(Operation<Void> original) {
        if ((Object) this instanceof ServerPlayer player) HandMirrorUse.advance(player, () -> original.call());
        else original.call();
    }
}
