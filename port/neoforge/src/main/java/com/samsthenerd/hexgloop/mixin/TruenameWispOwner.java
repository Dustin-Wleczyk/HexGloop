package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.samsthenerd.hexgloop.casting.TruenameVersions;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.UUID;

@Pseudo
@Mixin(targets = "ram.talia.hexal.common.entities.BaseCastingWisp", remap = false)
abstract class TruenameWispOwner {
    @Unique private @Nullable UUID hexgloop$version;

    @Inject(method = "initialize", at = @At("TAIL"))
    private void hexgloop$captureOwnerVersion(ServerPlayer owner, long media, @Nullable FrozenPigment pigment,
                                             List<Iota> program, @Nullable Iota initial, CallbackInfo callback) {
        hexgloop$version = TruenameVersions.version(owner.level(), owner.getUUID());
    }

    @ModifyReturnValue(method = "getCaster", at = @At("RETURN"))
    private @Nullable ServerPlayer hexgloop$refuseStaleWispOwner(@Nullable ServerPlayer owner) {
        return owner == null || TruenameVersions.valid(owner.level(), owner.getUUID(), hexgloop$version) ? owner : null;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void hexgloop$readOwnerVersion(ValueInput input, CallbackInfo callback) {
        hexgloop$version = input.read("keyUuid", UUIDUtil.CODEC).orElse(null);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void hexgloop$writeOwnerVersion(ValueOutput output, CallbackInfo callback) {
        if (hexgloop$version != null) output.store("keyUuid", UUIDUtil.CODEC, hexgloop$version);
    }
}
