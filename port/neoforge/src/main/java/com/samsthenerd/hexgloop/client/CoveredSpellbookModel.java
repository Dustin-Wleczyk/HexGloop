package com.samsthenerd.hexgloop.client;

import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperty;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class CoveredSpellbookModel implements RangeSelectItemModelProperty {
    private static final MapCodec<CoveredSpellbookModel> CODEC = MapCodec.unit(new CoveredSpellbookModel());

    @SubscribeEvent
    public static void register(RegisterRangeSelectItemModelPropertyEvent event) {
        event.register(HexGloop.id("covered_spellbook_page"), CODEC);
    }

    @Override
    public float get(ItemStack stack, ClientLevel level, ItemOwner owner, int seed) {
        if (HexGloop.COVERED_SPELLBOOK.get().readIota(stack) == null) return 0;
        return ItemSpellbook.isSealed(stack) ? 2 : 1;
    }

    @Override
    public MapCodec<CoveredSpellbookModel> type() {
        return CODEC;
    }
}
