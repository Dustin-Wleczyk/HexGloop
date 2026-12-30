package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.iota.EntityIota;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.samsthenerd.hexgloop.casting.TruenameVersioned;
import com.samsthenerd.hexgloop.casting.TruenameVersions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(EntityIota.class)
abstract class TruenameEntityReference implements TruenameVersioned {
    @Unique private @Nullable UUID hexgloop$version;

    @Override
    public @Nullable UUID hexgloop$getTruenameVersion() {
        return hexgloop$version;
    }

    @Override
    public void hexgloop$setTruenameVersion(@Nullable UUID version) {
        hexgloop$version = version;
    }

    @Inject(method = "<init>(Lnet/minecraft/world/entity/Entity;)V", at = @At("RETURN"))
    private void hexgloop$captureTruenameVersion(Entity target, CallbackInfo callback) {
        if (target instanceof ServerPlayer player) {
            hexgloop$version = TruenameVersions.version(player.level(), player.getUUID());
        }
    }

    @ModifyReturnValue(method = "getEntity", at = @At("RETURN"))
    private @Nullable Entity hexgloop$refuseStaleTruename(@Nullable Entity target, ServerLevel world) {
        if (target instanceof ServerPlayer player && !TruenameVersions.valid(world, player.getUUID(), hexgloop$version)) {
            return null;
        }
        return target;
    }
}
