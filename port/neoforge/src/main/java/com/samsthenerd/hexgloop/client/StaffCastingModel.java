package com.samsthenerd.hexgloop.client;

import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public record StaffCastingModel() implements ConditionalItemModelProperty {
    private static final MapCodec<StaffCastingModel> CODEC = MapCodec.unit(new StaffCastingModel());

    @SubscribeEvent
    public static void register(RegisterConditionalItemModelPropertyEvent event) {
        event.register(HexGloop.id("is_casting"), CODEC);
    }

    @Override
    public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner,
                       int seed, ItemDisplayContext context) {
        return Minecraft.getInstance().gui.screen() instanceof GuiSpellcasting;
    }

    @Override
    public MapCodec<StaffCastingModel> type() {
        return CODEC;
    }
}
