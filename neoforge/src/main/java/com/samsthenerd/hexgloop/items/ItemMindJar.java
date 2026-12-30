package com.samsthenerd.hexgloop.items;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.Optional;
import java.util.function.Consumer;

public final class ItemMindJar extends Item {
    public ItemMindJar(Properties properties) {
        super(properties);
    }

    public static Optional<VillagerData> storedMind(ItemStack stack) {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                .getCompound("stored_mind").filter(tag -> "minecraft:villager".equals(tag.getStringOr("id", "")))
                .flatMap(tag -> tag.getCompound("VillagerData"))
                .flatMap(tag -> VillagerData.CODEC.parse(NbtOps.INSTANCE, tag).result());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> text, TooltipFlag flag) {
        var mind = storedMind(stack).orElse(null);
        if (mind == null) {
            text.accept(Component.translatable("item.hexgloop.mind_jar.tooltip.empty"));
        } else if (mind.profession().is(VillagerProfession.NONE)) {
            text.accept(Component.translatable("item.hexgloop.mind_jar.tooltip.nojob"));
        } else {
            var job = mind.profession().unwrapKey().orElseThrow().identifier();
            text.accept(Component.translatable("item.hexgloop.mind_jar.tooltip",
                    Component.translatable("merchant.level." + mind.level()),
                    Component.translatable("entity.minecraft.villager." + job.getPath())));
        }
    }
}
