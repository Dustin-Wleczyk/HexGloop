package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.samsthenerd.hexgloop.misc.wnboi.WheelSelection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class ItemMultiFocus extends ItemSpellbook {
    public static final int MAX_FOCI_SLOTS = 6;

    public ItemMultiFocus(Properties settings) {
        super(settings);
    }

    public Iota readSlot(ItemStack stack, int slot) {
        if (slot < 1 || slot > MAX_FOCI_SLOTS) return null;
        var pages = stack.get(HexDataComponents.SPELLBOOK_PAGES.get());
        return pages == null ? null : pages.get(Integer.toString(slot));
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, world, entity, slot);
        WheelSelection.ensureIdentity(stack);
    }
}
