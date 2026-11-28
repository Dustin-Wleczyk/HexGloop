package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;

public final class SlateCanvasItem extends MapItem implements IotaHolderItem {
    public SlateCanvasItem(Properties properties) {
        super(properties);
    }

    public MapItemSavedData getOrCreateCanvas(ItemStack stack, ServerLevel level) {
        var data = MapItem.getSavedData(stack, level);
        if (data != null) return data;
        var id = level.getFreeMapId();
        data = MapItemSavedData.createFresh(0, 0, (byte) 0, false, false, level.dimension()).locked();
        level.setMapData(id, data);
        stack.set(DataComponents.MAP_ID, id);
        return data;
    }

    @Override
    public void update(Level level, Entity owner, MapItemSavedData data) {
        // The normal carried-map tick synchronizes the canvas without sampling terrain.
    }

    @Override
    public @Nullable Iota readIota(ItemStack stack) {
        return null;
    }

    @Override
    public boolean writeable(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canWrite(ItemStack stack, @Nullable Iota iota) {
        return iota == null || iota instanceof NullIota;
    }

    @Override
    public void writeDatum(ItemStack stack, @Nullable Iota iota) {
        if (canWrite(stack, iota)) stack.remove(DataComponents.MAP_ID);
    }
}
