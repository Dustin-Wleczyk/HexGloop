package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.samsthenerd.hexgloop.casting.MindOrchard;
import com.samsthenerd.hexgloop.misc.wnboi.WheelSelection;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;

public final class ItemFidget extends Item {
    public enum Style {
        PEN(2, Math.PI * 0.75, 0xc0c15a36, 0xc0cfa0f2, 0xff6d3422, 0xff54398a),
        DREIDEL(4, Math.PI * 0.75, 0xc049acff, 0xc0ffe44a, 0xff3254ab, 0xfff2a600),
        RAINBOW(6, Math.PI / 2 + Math.PI / 6, 0xc0e8e8e8, 0xc0ffffff, 0xffbfbfbf, 0xffe8e8e8);

        public final int slots;
        public final double startAngle;
        public final int fill;
        public final int selected;
        public final int stroke;
        public final int selectedStroke;

        Style(int slots, double startAngle, int fill, int selected, int stroke, int selectedStroke) {
            this.slots = slots;
            this.startAngle = startAngle;
            this.fill = fill;
            this.selected = selected;
            this.stroke = stroke;
            this.selectedStroke = selectedStroke;
        }
    }

    private final Style style;

    public ItemFidget(Properties settings, Style style) {
        super(settings);
        this.style = style;
    }

    public Style style() { return style; }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            MindOrchard.select(serverPlayer, WheelSelection.selected(serverPlayer.getItemInHand(hand)));
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot) {
        WheelSelection.ensureIdentity(stack);
        String page = Integer.toString(WheelSelection.selected(stack));
        var existing = stack.get(HexDataComponents.SPELLBOOK_PAGE_NAMES.get());
        var name = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_NAME);
        if (existing == null && name == null) return;
        if (existing != null && java.util.Objects.equals(existing.get(page), name)) return;
        var names = existing == null ? new HashMap<String, net.minecraft.network.chat.Component>() : new HashMap<>(existing);
        if (name == null) names.remove(page); else names.put(page, name);
        stack.set(HexDataComponents.SPELLBOOK_PAGE_NAMES.get(), names);
    }
}
