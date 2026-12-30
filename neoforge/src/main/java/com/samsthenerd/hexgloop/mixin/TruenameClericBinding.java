package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityRedstoneImpetus;
import at.petrak.hexcasting.common.blocks.circles.impetuses.BlockRedstoneImpetus;
import com.llamalad7.mixinextras.sugar.Local;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.casting.TruenameVersioned;
import com.samsthenerd.hexgloop.casting.TruenameVersions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockRedstoneImpetus.class)
abstract class TruenameClericBinding {
    @Inject(method = "useItemOn", at = @At(value = "INVOKE",
        target = "Lat/petrak/hexcasting/common/blocks/circles/impetuses/BlockEntityRedstoneImpetus;setPlayer(Lcom/mojang/authlib/GameProfile;Ljava/util/UUID;)V"),
        cancellable = true)
    private void hexgloop$bindTruenameVersion(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player,
                                             InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> result,
                                             @Local EntityIota reference, @Local BlockEntityRedstoneImpetus tile) {
        if (player.getItemInHand(hand).is(HexGloop.CASTERS_COIN.get())) {
            result.setReturnValue(InteractionResult.PASS);
            return;
        }
        var version = ((TruenameVersioned) reference).hexgloop$getTruenameVersion();
        if (world instanceof ServerLevel server && !TruenameVersions.valid(server, reference.getEntityId(), version)) {
            result.setReturnValue(InteractionResult.FAIL);
            return;
        }
        ((TruenameVersioned) tile).hexgloop$setTruenameVersion(version);
    }
}
