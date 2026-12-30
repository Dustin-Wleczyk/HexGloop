package com.samsthenerd.hexgloop.misc.wnboi;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.samsthenerd.hexgloop.items.ItemMultiFocus;
import com.samsthenerd.hexgloop.network.SelectWheelSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.UUID;

public class LabelProvider {
    private final boolean mainHand;
    private final UUID identity;
    private final int count;

    public LabelProvider(ItemStack stack, boolean mainHand) {
        this.mainHand = mainHand;
        identity = WheelSelection.identity(stack);
        count = WheelSelection.slots(stack);
    }

    public int getCount() { return count; }
    public int perPage() { return Math.min(count, 8); }

    public ItemStack held() {
        var player = Minecraft.getInstance().player;
        return player == null ? ItemStack.EMPTY :
            player.getItemInHand(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
    }

    public boolean stillHeld() {
        return identity != null && identity.equals(WheelSelection.identity(held())) && WheelSelection.slots(held()) == count;
    }

    public int currentSlot() { return WheelSelection.selected(held()); }

    public Iota iota(int index) {
        var stack = held();
        if (stack.getItem() instanceof ItemMultiFocus focus) return focus.readSlot(stack, index + 1);
        var pages = stack.get(HexDataComponents.SPELLBOOK_PAGES.get());
        return pages == null ? null : pages.get(Integer.toString(index + 1));
    }

    public WheelLabel getLabel(int index) {
        return WheelLabel.at(held(), index + 1);
    }

    public Component getName(int index) {
        var names = held().get(HexDataComponents.SPELLBOOK_PAGE_NAMES.get());
        return names == null ? null : names.get(Integer.toString(index + 1));
    }

    public void toSlot(int index) {
        if (index < 0 || index >= count || !stillHeld()) return;
        var listener = Minecraft.getInstance().getConnection();
        if (listener != null && listener.hasChannel(SelectWheelSlot.TYPE))
            ClientPacketDistributor.sendToServer(new SelectWheelSlot(mainHand, identity, index + 1));
    }
}
