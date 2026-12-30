package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.common.blocks.circles.impetuses.BlockEntityRedstoneImpetus;
import com.samsthenerd.hexgloop.casting.TruenameVersioned;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(BlockEntityRedstoneImpetus.class)
abstract class TruenameClericVersion implements TruenameVersioned {
    @Unique private @Nullable UUID hexgloop$version;

    @Override
    public @Nullable UUID hexgloop$getTruenameVersion() {
        return hexgloop$version;
    }

    @Override
    public void hexgloop$setTruenameVersion(@Nullable UUID version) {
        hexgloop$version = version;
    }

    @Inject(method = "loadModData", at = @At("TAIL"))
    private void hexgloop$loadBindingVersion(ValueInput input, CallbackInfo callback) {
        hexgloop$version = input.read("keyUuid", UUIDUtil.CODEC).orElse(null);
    }

    @Inject(method = "saveModData", at = @At("TAIL"))
    private void hexgloop$saveBindingVersion(ValueOutput output, CallbackInfo callback) {
        if (hexgloop$version != null) output.store("keyUuid", UUIDUtil.CODEC, hexgloop$version);
    }

    @Inject(method = "clearPlayer", at = @At("TAIL"))
    private void hexgloop$clearBindingVersion(CallbackInfo callback) {
        hexgloop$version = null;
        ((BlockEntityRedstoneImpetus) (Object) this).setChanged();
    }
}
