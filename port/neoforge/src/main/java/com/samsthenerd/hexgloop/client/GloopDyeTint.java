package com.samsthenerd.hexgloop.client;

import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.items.GloopDye;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class GloopDyeTint implements ItemTintSource {
    private static final MapCodec<GloopDyeTint> CODEC = MapCodec.unit(new GloopDyeTint());

    @SubscribeEvent
    public static void register(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(HexGloop.id("gloop_dye"), CODEC);
    }

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity user) {
        return stack.getItem() instanceof GloopDye dye ? 0xff000000 | dye.rgb(stack) : -1;
    }

    @Override
    public MapCodec<GloopDyeTint> type() {
        return CODEC;
    }
}
