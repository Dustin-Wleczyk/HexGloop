package com.samsthenerd.hexgloop.misc;

import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.utils.TreeList;
import at.petrak.hexcasting.common.blocks.akashic.AkashicFloodfiller;
import at.petrak.hexcasting.common.blocks.akashic.BlockEntityAkashicBookshelf;
import at.petrak.hexcasting.common.blocks.circles.BlockEntitySlate;
import at.petrak.hexcasting.common.lib.HexBlockEntities;
import at.petrak.hexcasting.common.lib.HexBlocks;
import com.samsthenerd.hexgloop.HexGloop;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Supplier;

public final class BlockIotas {
    public static final BlockCapability<ADIotaHolder, Void> IOTA =
        BlockCapability.createVoid(HexGloop.id("iota_holder"), ADIotaHolder.class);

    private BlockIotas() {}

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(IOTA, HexGloop.IOTIC_DIAL_ENTITY.get(), (dial, context) -> dial);
        event.registerBlockEntity(IOTA, HexBlockEntities.SLATE_TILE.get(), (slate, context) -> new SlateHolder(slate));
        event.registerBlockEntity(IOTA, HexBlockEntities.AKASHIC_BOOKSHELF_TILE.get(), (shelf, context) ->
            new ReadOnly(() -> shelf.getPattern() == null ? new NullIota() : new PatternIota(shelf.getPattern())));
        event.registerBlock(IOTA, (world, pos, state, entity, context) -> new ReadOnly(() -> {
            var patterns = new ArrayList<Iota>();
            AkashicFloodfiller.floodFillFor(pos, world, (target, neighbor, level) -> {
                if (level.getBlockEntity(target) instanceof BlockEntityAkashicBookshelf shelf && shelf.getPattern() != null) {
                    patterns.add(new PatternIota(shelf.getPattern()));
                }
                return false;
            });
            return new ListIota(TreeList.from(patterns));
        }), HexBlocks.AKASHIC_RECORD.get());
    }

    private record ReadOnly(Supplier<Iota> contents) implements ADIotaHolder {
        @Override public Iota readIota() { return contents.get(); }
        @Override public boolean writeable() { return false; }
        @Override public boolean writeIota(@Nullable Iota iota, boolean simulate) { return false; }
    }

    private record SlateHolder(BlockEntitySlate slate) implements ADIotaHolder {
        @Override public Iota readIota() {
            return slate.pattern == null ? new NullIota() : new PatternIota(slate.pattern);
        }

        @Override public boolean writeable() {
            return !slate.isRemoved() && !slate.getBlockState().getValue(BlockCircleComponent.ENERGIZED);
        }

        @Override public boolean writeIota(@Nullable Iota iota, boolean simulate) {
            if (!writeable() || iota != null && !(iota instanceof NullIota) && !(iota instanceof PatternIota)) return false;
            if (!simulate) {
                slate.pattern = iota instanceof PatternIota drawing ? drawing.getPattern() : null;
                slate.sync();
            }
            return true;
        }
    }
}
