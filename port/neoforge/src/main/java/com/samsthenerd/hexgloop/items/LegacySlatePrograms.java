package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.casting.eval.vm.LegacyContinuationNbt;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.IotaType;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;

final class LegacySlatePrograms {
    private static final String TYPE = "hexcasting:type";
    private static final String VALUE = "hexcasting:data";

    private LegacySlatePrograms() {}

    static @Nullable Iota read(ItemStack stack, String key, int limit, boolean allowBlank) {
        var current = stack.get(HexDataComponents.IOTA_HOLDER_IOTA.get());
        if (current != null) return current;
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(key)) return null;
        var old = data.copyTag().getCompound(key).orElse(null);
        if (old == null) return null;
        var type = old.getStringOr(TYPE, "");
        if (type.equals("hexcasting:pattern") && !allowBlank) return pattern(old);
        if (!type.equals("hexcasting:list") || !(old.get(VALUE) instanceof ListTag list) || list.size() > limit) {
            return null;
        }

        var decoded = new ArrayList<Iota>(list.size());
        for (var raw : list) {
            if (!(raw instanceof CompoundTag entry)) return null;
            var entryType = entry.getStringOr(TYPE, "");
            if (allowBlank && entryType.equals("hexcasting:null")) {
                decoded.add(new NullIota());
            } else {
                var pattern = pattern(entry);
                if (pattern == null) return null;
                decoded.add(pattern);
            }
        }
        return new ListIota(decoded);
    }

    static void set(ItemStack stack, String oldKey, @Nullable Iota value) {
        stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), value);
        remove(stack, oldKey);
    }

    static void remove(ItemStack stack, String key) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data != null && data.contains(key)) CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(key));
    }

    private static @Nullable PatternIota pattern(CompoundTag tag) {
        if (!tag.getStringOr(TYPE, "").equals("hexcasting:pattern")) return null;
        var single = new ListTag();
        single.add(tag);
        try {
            var converted = LegacyContinuationNbt.iotas(single);
            var parsed = IotaType.TYPED_CODEC.parse(NbtOps.INSTANCE, converted.get(0)).result().orElse(null);
            return parsed instanceof PatternIota pattern ? pattern : null;
        } catch (IllegalArgumentException invalidPattern) {
            return null;
        }
    }
}
