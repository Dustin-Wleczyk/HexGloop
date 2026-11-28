package com.samsthenerd.hexgloop;

import at.petrak.hexcasting.api.addldata.ADMediaHolder;
import at.petrak.hexcasting.api.misc.MediaConstants;
import net.minecraft.world.item.ItemStack;

record GloopMedia(ItemStack stack, long perItem, int consumptionPriority) implements ADMediaHolder {
    GloopMedia(ItemStack stack) {
        this(stack, 2 * MediaConstants.CRYSTAL_UNIT, 950);
    }

    @Override public long getMedia() { return stack.getCount() * perItem; }
    @Override public long getMaxMedia() { return getMedia(); }
    @Override public void setMedia(long media) {}
    @Override public boolean canRecharge() { return false; }
    @Override public boolean canProvide() { return true; }
    @Override public boolean canConstructBattery() { return true; }
    @Override public int getConsumptionPriority() { return consumptionPriority; }
    @Override public long insertMedia(long amount, boolean simulate) { return 0; }

    @Override
    public long withdrawMedia(long cost, boolean simulate) {
        long withdrawn = cost < 0 ? getMedia() : Math.min(cost, getMedia());
        if (!simulate && withdrawn > 0) stack.shrink((int) ((withdrawn + perItem - 1) / perItem));
        return withdrawn;
    }
}
