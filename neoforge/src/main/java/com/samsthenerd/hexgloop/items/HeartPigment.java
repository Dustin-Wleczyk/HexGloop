package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.addldata.ADPigment;
import at.petrak.hexcasting.api.item.PigmentItem;
import at.petrak.hexcasting.api.pigment.ColorProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

public final class HeartPigment extends Item implements PigmentItem {
    private static final int[] PALETTE = {0x69eb96, 0xeb69d7};
    private static final Vec3 GRADIENT = new Vec3(0.1, 0.1, 0.1);
    private static final ColorProvider PROVIDER = new ColorProvider() {
        @Override
        protected int getRawColor(float time, Vec3 position) {
            return ADPigment.morphBetweenColors(PALETTE, GRADIENT, time / 400, position);
        }
    };

    public HeartPigment(Properties properties) {
        super(properties);
    }

    @Override
    public ColorProvider provideColor(ItemStack stack, UUID owner) {
        return PROVIDER;
    }
}
