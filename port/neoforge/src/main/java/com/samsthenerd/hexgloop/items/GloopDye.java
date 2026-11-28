package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.Vec3Iota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.items.magic.ItemMediaHolder;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;

public final class GloopDye extends ItemMediaHolder implements IotaHolderItem {
    public static final long CAPACITY = 64 * MediaConstants.DUST_UNIT;

    public GloopDye(Properties properties) {
        super(properties);
    }

    @Override
    public long getMaxMedia(ItemStack stack) {
        return CAPACITY;
    }

    @Override
    public boolean canRecharge(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canProvideMedia(ItemStack stack) {
        return false;
    }

    @Override
    public boolean writeable(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canWrite(ItemStack stack, @Nullable Iota iota) {
        if (iota == null) return true;
        if (!(iota instanceof Vec3Iota color)) return false;
        var vector = color.getVec3();
        return Double.isFinite(vector.x) && Double.isFinite(vector.y) && Double.isFinite(vector.z);
    }

    @Override
    public void writeDatum(ItemStack stack, @Nullable Iota iota) {
        if (canWrite(stack, iota)) stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota);
    }

    public int rgb(ItemStack stack) {
        if (!(readIota(stack) instanceof Vec3Iota color)) return 0xffffff;
        var rgb = color.getVec3();
        return channel(rgb.x) << 16 | channel(rgb.y) << 8 | channel(rgb.z);
    }

    private static int channel(double value) {
        return Math.clamp((int) value, 0, 255);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltips, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltips, flag);
        int rgb = rgb(stack);
        var swatch = Component.literal("◈").withColor(rgb);
        var channels = Component.literal(" <" + (rgb >> 16) + ", " + (rgb >> 8 & 255) + ", " + (rgb & 255) + "> ")
                .withStyle(ChatFormatting.GRAY);
        tooltips.accept(swatch.copy().append(channels).append(swatch));
    }
}
