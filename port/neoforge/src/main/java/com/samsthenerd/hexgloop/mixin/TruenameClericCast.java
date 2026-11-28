package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.circles.BlockEntityAbstractImpetus;
import at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityRedstoneImpetus;
import com.samsthenerd.hexgloop.casting.TruenameVersioned;
import com.samsthenerd.hexgloop.casting.TruenameVersions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityAbstractImpetus.class)
abstract class TruenameClericCast {
    @Inject(method = "startExecution", at = @At("HEAD"), cancellable = true)
    private void hexgloop$refuseStaleClericBinding(@Nullable ServerPlayer player, CallbackInfo callback) {
        if ((Object) this instanceof BlockEntityRedstoneImpetus cleric && player != null && cleric.getStoredPlayer() == player
            && !TruenameVersions.valid(player.level(), player.getUUID(), ((TruenameVersioned) cleric).hexgloop$getTruenameVersion())) {
            cleric.postMishap(Component.translatable("hexcasting.mishap.cleared_truename",
                Component.translatable("hexgloop.generic_circle_spell"), player.getDisplayName()));
            callback.cancel();
        }
    }
}
