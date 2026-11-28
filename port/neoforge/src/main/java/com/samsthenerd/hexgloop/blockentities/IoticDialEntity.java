package com.samsthenerd.hexgloop.blockentities;

import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.block.HexBlockEntity;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blocks.IoticDial;
import com.samsthenerd.hexgloop.items.ItemMultiFocus;
import com.samsthenerd.hexgloop.misc.wnboi.WheelSelection;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class IoticDialEntity extends HexBlockEntity implements ADIotaHolder {
    private ItemStack focus = ItemStack.EMPTY;

    public IoticDialEntity(BlockPos pos, BlockState state) {
        super(HexGloop.IOTIC_DIAL_ENTITY.get(), pos, state);
    }

    public boolean hasFocus() {
        return focus.getItem() instanceof ItemMultiFocus;
    }

    public boolean accepts(ItemStack candidate) {
        return !hasFocus() && candidate.getItem() instanceof ItemMultiFocus;
    }

    public boolean insert(ItemStack held) {
        if (!accepts(held)) return false;
        focus = held.split(1);
        select(WheelSelection.selected(focus));
        return true;
    }

    public ItemStack removeFocus() {
        var removed = focus;
        focus = ItemStack.EMPTY;
        select(0);
        return removed;
    }

    public void select(int page) {
        int selection = hasFocus() ? Math.clamp(page, 1, ItemMultiFocus.MAX_FOCI_SLOTS) : 0;
        if (hasFocus() && selection != WheelSelection.selected(focus)) WheelSelection.setPage(focus, selection);
        if (level != null && !isRemoved()) {
            var state = getBlockState();
            if (state.getValue(IoticDial.SELECTED) != selection) {
                level.setBlock(worldPosition, state.setValue(IoticDial.SELECTED, selection), Block.UPDATE_ALL);
            }
        }
        sync();
    }

    public ItemStack focusStack() {
        return focus.copy();
    }

    @Override public @Nullable Iota readIota() {
        return focus.getItem() instanceof ItemMultiFocus item ? item.readSlot(focus, getBlockState().getValue(IoticDial.SELECTED)) : null;
    }

    @Override public boolean writeable() {
        var seal = focus.getOrDefault(HexDataComponents.SPELLBOOK_PAGE_SEALS.get(), Map.<String, Boolean>of());
        return hasFocus() && getBlockState().getValue(IoticDial.SELECTED) > 0 && !seal.getOrDefault(key(), false);
    }

    @Override public boolean writeIota(@Nullable Iota iota, boolean simulate) {
        if (!hasFocus() || getBlockState().getValue(IoticDial.SELECTED) == 0 || iota != null && !writeable()) return false;
        if (!simulate) {
            var pages = new HashMap<>(focus.getOrDefault(HexDataComponents.SPELLBOOK_PAGES.get(), Map.<String, Iota>of()));
            if (iota == null) pages.remove(key());
            else pages.put(key(), iota);
            if (pages.isEmpty()) focus.remove(HexDataComponents.SPELLBOOK_PAGES.get());
            else focus.set(HexDataComponents.SPELLBOOK_PAGES.get(), Map.copyOf(pages));
            sync();
        }
        return true;
    }

    private String key() {
        return Integer.toString(getBlockState().getValue(IoticDial.SELECTED));
    }

    @Override protected void saveModData(ValueOutput output) {
        if (hasFocus()) output.store("innerMultiFocus", ItemStack.CODEC, focus);
    }

    @Override protected void loadModData(ValueInput input) {
        focus = input.read("innerMultiFocus", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        if (level != null && !level.isClientSide() && hasFocus()) {
            var removed = focus;
            focus = ItemStack.EMPTY;
            Containers.dropItemStack(level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, removed);
        }
        super.preRemoveSideEffects(pos, state);
    }
}
