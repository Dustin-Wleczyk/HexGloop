package com.samsthenerd.hexgloop.misc.wnboi;

import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.samsthenerd.hexgloop.items.ItemFidget;
import com.samsthenerd.hexgloop.items.ItemMultiFocus;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.UUID;

public final class WheelSelection {
    private static final String IDENTITY = "HexGloopWheelIdentity";

    private WheelSelection() {}

    public static UUID identity(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().read(IDENTITY, UUIDUtil.CODEC).orElse(null);
    }

    public static void ensureIdentity(ItemStack stack) {
        if (identity(stack) == null) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.store(IDENTITY, UUIDUtil.CODEC, UUID.randomUUID()));
        }
    }

    public static int slots(ItemStack stack) {
        if (stack.getItem() instanceof ItemMultiFocus) return ItemMultiFocus.MAX_FOCI_SLOTS;
        if (stack.getItem() instanceof ItemFidget fidget) return fidget.style().slots;
        if (stack.getItem() instanceof ItemSpellbook) return Math.min(ItemSpellbook.MAX_PAGES, ItemSpellbook.highestPage(stack));
        return 0;
    }

    public static int selected(ItemStack stack) {
        int current = stack.getOrDefault(HexDataComponents.SELECTED_SPELLBOOK_PAGE.get(), 1);
        return Math.max(1, Math.min(slots(stack), current));
    }

    public static boolean select(ItemStack stack, UUID expected, int page) {
        if (expected == null || !expected.equals(identity(stack)) || page < 1 || page > slots(stack)) return false;
        if (stack.getItem() instanceof ItemSpellbook && ItemSpellbook.arePagesEmpty(stack)) return false;
        if (selected(stack) == page) return true;
        setPage(stack, page);
        return true;
    }

    public static void setPage(ItemStack stack, int page) {
        var names = stack.get(HexDataComponents.SPELLBOOK_PAGE_NAMES.get());
        var name = names == null ? null : names.get(Integer.toString(page));
        stack.set(HexDataComponents.SELECTED_SPELLBOOK_PAGE.get(), page);
        if (name == null) stack.remove(DataComponents.CUSTOM_NAME); else stack.set(DataComponents.CUSTOM_NAME, name);
    }
}
