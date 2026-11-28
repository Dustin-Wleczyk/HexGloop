package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class PatternScript extends Item implements IotaHolderItem {
    private static final int MAX_PATTERNS = 16;
    private static final String LEGACY_DATA = "data";

    public PatternScript(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable Iota readIota(ItemStack stack) {
        return LegacySlatePrograms.read(stack, LEGACY_DATA, MAX_PATTERNS, false);
    }

    @Override
    public boolean writeable(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canWrite(ItemStack stack, @Nullable Iota datum) {
        if (datum == null || datum instanceof PatternIota) return true;
        if (!(datum instanceof ListIota list) || list.getList().size() > MAX_PATTERNS) return false;
        for (var element : list.getList()) {
            if (!(element instanceof PatternIota)) return false;
        }
        return true;
    }

    @Override
    public void writeDatum(ItemStack stack, @Nullable Iota datum) {
        if (canWrite(stack, datum)) LegacySlatePrograms.set(stack, LEGACY_DATA, datum);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        if (!(readIota(stack) instanceof ListIota list) || list.getList().isEmpty() || !canWrite(stack, list)) {
            return Optional.empty();
        }
        var patterns = new ArrayList<HexPattern>(list.getList().size());
        for (var datum : list.getList()) patterns.add(((PatternIota) datum).getPattern());
        return Optional.of(new Preview(List.copyOf(patterns)));
    }

    public record Preview(List<HexPattern> patterns) implements TooltipComponent {}
}
