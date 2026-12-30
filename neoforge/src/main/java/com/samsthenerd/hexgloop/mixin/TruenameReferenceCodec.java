package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.iota.EntityIota;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.casting.TruenameVersioned;
import net.minecraft.core.UUIDUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(targets = "at.petrak.hexcasting.api.casting.iota.EntityIota$1")
abstract class TruenameReferenceCodec {
    @Unique private MapCodec<EntityIota> hexgloop$versioned;

    @ModifyReturnValue(method = "codec", at = @At("RETURN"))
    private MapCodec<EntityIota> hexgloop$withTruenameVersion(MapCodec<EntityIota> original) {
        if (hexgloop$versioned == null) {
            hexgloop$versioned = Codec.mapPair(original, UUIDUtil.CODEC.optionalFieldOf("keyUUID"))
                .xmap(pair -> {
                    var reference = pair.getFirst();
                    ((TruenameVersioned) reference).hexgloop$setTruenameVersion(pair.getSecond().orElse(null));
                    return reference;
                }, reference -> Pair.of(reference,
                    Optional.ofNullable(((TruenameVersioned) reference).hexgloop$getTruenameVersion())));
        }
        return hexgloop$versioned;
    }
}
