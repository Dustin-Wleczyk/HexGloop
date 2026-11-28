package com.samsthenerd.hexgloop.client;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.client.ScryingLensOverlayRegistry;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.items.magic.ItemCreativeUnlocker;
import at.petrak.hexcasting.common.lib.HexItems;
import com.mojang.datafixers.util.Pair;
import com.samsthenerd.hexgloop.GloopEnergizer;
import com.samsthenerd.hexgloop.GloopEnergizerBlock;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blockentities.BlockEntityPedestal;
import com.samsthenerd.hexgloop.blockentities.IoticDialEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

import java.text.DecimalFormat;
import java.util.List;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class GloopLensOverlays {
    private GloopLensOverlays() {}

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(GloopLensOverlays::register);
    }

    public static void register() {
        ScryingLensOverlayRegistry.addDisplayer(HexGloop.PEDESTAL.get(), GloopLensOverlays::pedestal);
        ScryingLensOverlayRegistry.addDisplayer(HexGloop.MIRROR_PEDESTAL.get(), GloopLensOverlays::pedestal);
        ScryingLensOverlayRegistry.addDisplayer(HexGloop.MIND_PEDESTAL.get(), GloopLensOverlays::pedestal);
        ScryingLensOverlayRegistry.addDisplayer(HexGloop.ENERGIZER.get(), GloopLensOverlays::energizer);
        ScryingLensOverlayRegistry.addDisplayer(HexGloop.IOTIC_DIAL.get(), (lines, state, pos, observer, world, side) -> {
            if (world.getBlockEntity(pos) instanceof IoticDialEntity dial) {
                var iota = dial.readIota();
                if (iota != null) lines.add(Pair.of(dial.focusStack(), iota.display()));
            }
        });
    }

    private static void pedestal(List<Pair<ItemStack, Component>> lines, BlockState state,
                                 BlockPos pos, Player observer, Level world, Direction side) {
        if (!(world.getBlockEntity(pos) instanceof BlockEntityPedestal pedestal)) return;
        var stack = pedestal.stored();
        if (stack.isEmpty()) {
            lines.add(Pair.of(ItemStack.EMPTY, Component.translatable("hexgloop.lens.pedestal_empty")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)));
            return;
        }
        lines.add(Pair.of(stack, stack.getHoverName()));
        var holder = HexAPI.instance().findIotaHolder(stack);
        var iota = holder == null ? null : holder.readIota();
        if (iota != null && (iota instanceof PatternIota || state.is(HexGloop.MIRROR_PEDESTAL.get()))) {
            lines.add(Pair.of(new ItemStack(HexItems.SLATE.get()), iota.display()));
        }
    }

    private static void energizer(List<Pair<ItemStack, Component>> lines, BlockState state,
                                  BlockPos pos, Player observer, Level world, Direction side) {
        if (!(world.getBlockEntity(pos) instanceof GloopEnergizer energizer)) return;
        var media = energizer.media();
        var display = media < 0 ? ItemCreativeUnlocker.infiniteMedia(world)
            : Component.translatable("hexcasting.tooltip.media",
                new DecimalFormat("###,###.##").format(media / (double) MediaConstants.DUST_UNIT));
        lines.add(Pair.of(new ItemStack(HexItems.AMETHYST_DUST.get()), display));
        lines.add(Pair.of(new ItemStack(Items.WATER_BUCKET),
            Component.translatable("hexgloop.lens.connected_water", GloopEnergizerBlock.connectedWaterBlocks(world, pos))));
    }
}
