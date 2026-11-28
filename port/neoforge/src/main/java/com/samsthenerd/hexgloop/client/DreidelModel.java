package com.samsthenerd.hexgloop.client;

import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.misc.wnboi.WheelSelection;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class DreidelModel implements RangeSelectItemModelProperty {
    private static final MapCodec<DreidelModel> CODEC = MapCodec.unit(new DreidelModel());

    @SubscribeEvent
    public static void register(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(HexGloop.id("dreidel_face"), CODEC);
    }

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        return WheelSelection.selected(stack);
    }

    @Override
    public MapCodec<DreidelModel> type() {
        return CODEC;
    }
}
