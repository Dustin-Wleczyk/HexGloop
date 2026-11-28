package com.samsthenerd.hexgloop.client;

import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.items.AkashicLibraryCard;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class LibraryCardModel implements RangeSelectItemModelProperty {
    private static final MapCodec<LibraryCardModel> CODEC = MapCodec.unit(new LibraryCardModel());

    @SubscribeEvent
    public static void register(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(HexGloop.id("dimension"), CODEC);
    }

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        var address = AkashicLibraryCard.address(stack);
        if (address == null) return 0;
        if (address.equals(Level.OVERWORLD.identifier())) return 0.01f;
        if (address.equals(Level.NETHER.identifier())) return 0.02f;
        if (address.equals(Level.END.identifier())) return 0.03f;
        return 1;
    }

    @Override
    public MapCodec<LibraryCardModel> type() {
        return CODEC;
    }
}
