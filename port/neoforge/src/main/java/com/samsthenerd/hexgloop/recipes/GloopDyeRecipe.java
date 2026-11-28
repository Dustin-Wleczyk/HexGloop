package com.samsthenerd.hexgloop.recipes;

import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.items.ItemStaff;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.items.GloopDye;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class GloopDyeRecipe extends CustomRecipe {
    private static final TagKey<Item> DYE_TARGETS = TagKey.create(Registries.ITEM, HexGloop.id("gloop_dye_targets"));

    public static final RecipeSerializer<GloopDyeRecipe> SERIALIZER = new RecipeSerializer<>(
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .xmap(GloopDyeRecipe::new, GloopDyeRecipe::category),
            CraftingBookCategory.STREAM_CODEC.map(GloopDyeRecipe::new, GloopDyeRecipe::category).cast());

    private final CraftingBookCategory category;

    private GloopDyeRecipe(CraftingBookCategory category) {
        this.category = category;
    }

    @Override
    public CraftingBookCategory category() {
        return category;
    }

    @Override
    public RecipeSerializer<GloopDyeRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return match(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        var match = match(input);
        if (match == null) return ItemStack.EMPTY;
        var dyed = match.target().copyWithCount(1);
        dyed.set(DataComponents.DYED_COLOR, new DyedItemColor(match.dye().rgb(match.reservoir())));
        return dyed;
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = super.getRemainingItems(input);
        var match = match(input);
        if (match != null) {
            var returned = match.reservoir().copyWithCount(1);
            match.dye().setMedia(returned, match.dye().getMedia(returned) - MediaConstants.DUST_UNIT);
            remaining.set(match.dyeSlot(), returned);
        }
        return remaining;
    }

    private static Match match(CraftingInput input) {
        if (input.ingredientCount() != 2) return null;
        ItemStack target = ItemStack.EMPTY;
        ItemStack reservoir = ItemStack.EMPTY;
        GloopDye dye = null;
        int dyeSlot = -1;
        for (int slot = 0; slot < input.size(); slot++) {
            var stack = input.getItem(slot);
            if (stack.isEmpty()) continue;
            if (stack.getItem() instanceof GloopDye color && dye == null && color.getMedia(stack) >= MediaConstants.DUST_UNIT) {
                dye = color;
                reservoir = stack;
                dyeSlot = slot;
            } else if (target.isEmpty() && (stack.is(DYE_TARGETS) || stack.getItem() instanceof ItemStaff)) {
                target = stack;
            } else return null;
        }
        return dye == null || target.isEmpty() ? null : new Match(target, reservoir, dye, dyeSlot);
    }

    private record Match(ItemStack target, ItemStack reservoir, GloopDye dye, int dyeSlot) {}
}
