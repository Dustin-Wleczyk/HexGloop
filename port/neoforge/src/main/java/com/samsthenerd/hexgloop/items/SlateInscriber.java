package com.samsthenerd.hexgloop.items;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.casting.iota.ListIota;
import at.petrak.hexcasting.api.casting.iota.NullIota;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.common.lib.HexItems;
import com.mojang.serialization.Codec;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.function.Consumer;

public final class SlateInscriber extends Item implements IotaHolderItem {
    private static final int CAPACITY = 64;
    private static final String LEGACY_PROGRAM = "pattern_list";
    private static final String LEGACY_COUNT = "slate_count";
    private static final DeferredRegister.DataComponents COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, HexGloop.ID);
    private static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> COUNT =
        COMPONENTS.registerComponentType("inscriber_slates", builder ->
            builder.persistent(Codec.intRange(1, CAPACITY)).networkSynchronized(ByteBufCodecs.VAR_INT));

    public SlateInscriber(Properties properties) {
        super(properties);
    }

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }

    @Override
    public @Nullable Iota readIota(ItemStack stack) {
        return program(stack);
    }

    @Override
    public boolean writeable(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canWrite(ItemStack stack, @Nullable Iota datum) {
        return datum == null || datum instanceof ListIota;
    }

    @Override
    public void writeDatum(ItemStack stack, @Nullable Iota datum) {
        if (!canWrite(stack, datum)) return;
        if (datum instanceof ListIota list && !list.getList().isEmpty()) {
            var patterns = new ArrayList<Iota>(list.getList().size());
            for (var element : list.getList()) patterns.add(element instanceof PatternIota ? element : new NullIota());
            LegacySlatePrograms.set(stack, LEGACY_PROGRAM, new ListIota(patterns));
        } else {
            LegacySlatePrograms.set(stack, LEGACY_PROGRAM, null);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var stack = context.getItemInHand();
        int count = count(stack);
        if (count == 0) return InteractionResult.PASS;
        var world = context.getLevel();
        var player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;

        var program = program(stack);
        var slate = new ItemStack(HexItems.SLATE.get());
        if (program != null && program.getList().getFirst() instanceof PatternIota pattern) {
            HexItems.SLATE.get().writeDatum(slate, pattern);
        }
        var hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        var placement = new BlockPlaceContext(world, player, context.getHand(), slate, hit);
        return HexItems.SLATE.get().place(placement);
    }

    public static void finishPlacement(ItemStack stack, boolean consumed) {
        int remaining = count(stack);
        if (consumed && remaining > 0) setCount(stack, remaining - 1);
        var program = program(stack);
        if (program != null) {
            var rest = program.getList().slice(1, program.getList().size());
            LegacySlatePrograms.set(stack, LEGACY_PROGRAM, rest.isEmpty() ? null : new ListIota(rest));
        }
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction click, Player player) {
        if (click != ClickAction.SECONDARY) return false;
        int count = count(stack);
        if (slot.getItem().is(HexItems.SLATE.get())) {
            int wanted = CAPACITY - count;
            if (wanted == 0) return false;
            var taken = slot.safeTake(wanted, wanted, player);
            if (taken.isEmpty()) return false;
            setCount(stack, count + taken.getCount());
            return true;
        }
        if (slot.getItem().isEmpty() && count > 0) {
            var returned = new ItemStack(HexItems.SLATE.get(), count);
            var remainder = slot.safeInsert(returned);
            if (remainder.getCount() == count) return false;
            setCount(stack, remainder.getCount());
            return true;
        }
        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack stack, ItemStack cursor, Slot slot, ClickAction click,
                                             Player player, SlotAccess cursorAccess) {
        if (click != ClickAction.SECONDARY || !slot.allowModification(player)) return false;
        int count = count(stack);
        if (cursor.is(HexItems.SLATE.get()) && count < CAPACITY) {
            int added = Math.min(cursor.getCount(), CAPACITY - count);
            cursor.shrink(added);
            setCount(stack, count + added);
            return true;
        }
        if (cursor.isEmpty() && count > 0 && cursorAccess.set(new ItemStack(HexItems.SLATE.get(), count))) {
            setCount(stack, 0);
            return true;
        }
        return false;
    }

    @Override
    public Component getName(ItemStack stack) {
        var program = program(stack);
        if (program == null) return super.getName(stack);
        var next = program.getList().getFirst();
        return Component.translatable(getDescriptionId() + ".written",
            next instanceof PatternIota ? next.display() : Component.literal(" "));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> lines, TooltipFlag flag) {
        lines.accept(Component.literal(count(stack) + "/" + CAPACITY));
        var program = program(stack);
        if (program != null) lines.accept(program.display());
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return count(stack) > 0 || program(stack) != null;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return 13 * count(stack) / CAPACITY;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        float fullness = (float) count(stack) / CAPACITY;
        return Mth.lerpInt(fullness, 0x5a, 0xff) << 16
            | Mth.lerpInt(fullness, 0x39, 0xbc) << 8
            | Mth.lerpInt(fullness, 0x1c, 0x5e);
    }

    private static int count(ItemStack stack) {
        var count = stack.get(COUNT.get());
        if (count != null) return count;
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null || !data.contains(LEGACY_COUNT)) return 0;
        int oldCount = data.copyTag().getIntOr(LEGACY_COUNT, 0);
        return oldCount > 0 && oldCount <= CAPACITY ? oldCount : 0;
    }

    private static void setCount(ItemStack stack, int count) {
        stack.set(COUNT.get(), count == 0 ? null : count);
        LegacySlatePrograms.remove(stack, LEGACY_COUNT);
    }

    private static @Nullable ListIota program(ItemStack stack) {
        var datum = LegacySlatePrograms.read(stack, LEGACY_PROGRAM,
            at.petrak.hexcasting.api.casting.iota.IotaType.MAX_SERIALIZATION_TOTAL - 1, true);
        return datum instanceof ListIota list && !list.getList().isEmpty() ? list : null;
    }
}
