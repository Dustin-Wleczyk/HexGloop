package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.forge.cap.HexCapabilities;
import com.samsthenerd.hexgloop.items.AkashicLibraryCard;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class AkashicCardLookup {
    private static final Identifier ONEIRONAUT_CARD = Identifier.parse("oneironaut:library_card");

    private AkashicCardLookup() {}

    public static ServerLevel resolve(CastingEnvironment env, ServerLevel incoming) {
        if (incoming != env.getWorld() || !(env.getCastingEntity() instanceof ServerPlayer player)) return incoming;
        var inventory = player.getInventory();
        ServerLevel hexgloop = null;
        for (int slot = 0; slot <= inventory.getContainerSize(); slot++) {
            var stack = slot == inventory.getContainerSize() ? player.getOffhandItem() : inventory.getItem(slot);
            var peer = oneironautAddress(stack);
            if (peer != null) {
                var level = incoming.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, peer));
                if (level != null) return level;
            }
            if (hexgloop == null && stack.getItem() instanceof AkashicLibraryCard) {
                var address = AkashicLibraryCard.address(stack);
                if (address != null) {
                    hexgloop = incoming.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, address));
                }
            }
        }
        return hexgloop == null ? incoming : hexgloop;
    }

    // Preserve a usable Oneironaut card's selection, including an explicit card for the local dimension.
    private static @Nullable Identifier oneironautAddress(ItemStack stack) {
        if (!ONEIRONAUT_CARD.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) return null;
        var holder = stack.getCapability(HexCapabilities.Item.IOTA);
        var datum = holder == null ? null : holder.readIota();
        if (datum == null) return null;
        var encoded = IotaType.TYPED_CODEC.encodeStart(NbtOps.INSTANCE, datum).result().orElse(null);
        return encoded instanceof CompoundTag address
            ? address.read("dim_key", Identifier.CODEC).orElse(null)
            : null;
    }
}
