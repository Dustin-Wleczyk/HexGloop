package com.samsthenerd.hexgloop.misc;

import at.petrak.hexcasting.api.casting.CastingRegistries;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public final class OptionalItemType {
    private static final Identifier TYPE = Identifier.parse("moreiotas:item_type");

    private OptionalItemType() {}

    public static @Nullable Item resolve(Iota source, ServerLevel level) {
        if (!TYPE.equals(CastingRegistries.active().iotas().get().getKey(source.getType()))) return null;
        var encoded = IotaType.TYPED_CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, level.registryAccess()), source);
        if (!(encoded.result().orElse(null) instanceof CompoundTag tag)) return null;
        var value = tag.getCompoundOrEmpty("value");
        return value.getString("item").map(Identifier::tryParse)
            .flatMap(BuiltInRegistries.ITEM::getOptional)
            .orElseGet(() -> value.getString("block").map(Identifier::tryParse)
                .flatMap(BuiltInRegistries.BLOCK::getOptional).map(Block::asItem).orElse(null));
    }
}
