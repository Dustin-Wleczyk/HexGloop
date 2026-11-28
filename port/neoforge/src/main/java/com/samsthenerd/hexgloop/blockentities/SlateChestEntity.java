package com.samsthenerd.hexgloop.blockentities;

import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blocks.SlateChest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class SlateChestEntity extends ChestBlockEntity {
    public SlateChestEntity(BlockPos pos, BlockState state) {
        super(HexGloop.SLATE_CHEST_ENTITY.get(), pos, state);
        setItems(NonNullList.withSize(getContainerSize(), ItemStack.EMPTY));
    }

    public boolean isGloopy() {
        return getBlockState().getBlock() instanceof SlateChest chest && chest.isGloopy();
    }

    @Override
    public int getContainerSize() {
        return isGloopy() ? 54 : 36;
    }

    @Override
    protected Component getDefaultName() {
        return getBlockState().getBlock().getName();
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return isGloopy() ? ChestMenu.sixRows(id, inventory, this)
            : new ChestMenu(MenuType.GENERIC_9x4, id, inventory, this, 4);
    }
}
