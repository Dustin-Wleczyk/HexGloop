package com.samsthenerd.hexgloop.blockentities;

import at.petrak.hexcasting.api.block.HexBlockEntity;
import at.petrak.hexcasting.api.pigment.FrozenPigment;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public final class ConjuredRedstoneEntity extends HexBlockEntity {
    private FrozenPigment pigment = FrozenPigment.DEFAULT.get();

    public ConjuredRedstoneEntity(BlockPos pos, BlockState state) {
        super(HexGloop.CONJURED_REDSTONE_ENTITY.get(), pos, state);
    }

    public FrozenPigment pigment() {
        return pigment;
    }

    public void setPigment(FrozenPigment pigment) {
        this.pigment = pigment;
        sync();
    }

    @Override protected void saveModData(ValueOutput output) {
        output.store("tag_colorizer", FrozenPigment.CODEC, pigment);
    }

    @Override protected void loadModData(ValueInput input) {
        pigment = input.read("tag_colorizer", FrozenPigment.CODEC).orElseGet(FrozenPigment.DEFAULT::get);
    }
}
