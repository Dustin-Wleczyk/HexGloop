package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.samsthenerd.hexgloop.casting.GloopyChestLoci;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(CircleCastEnv.class)
abstract class SlateChestCircleStacks {
    @ModifyReturnValue(method = "getUsableStacks", at = @At("RETURN"))
    private List<ItemStack> hexgloop$appendVisitedChests(List<ItemStack> original) {
        return GloopyChestLoci.addStacks((CircleCastEnv) (Object) this, original);
    }
}
