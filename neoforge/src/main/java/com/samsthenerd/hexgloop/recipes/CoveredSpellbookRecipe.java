package com.samsthenerd.hexgloop.recipes;

import at.petrak.hexcasting.common.lib.HexItems;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.ShapedCraftingRecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.Level;

import java.util.List;

public final class CoveredSpellbookRecipe extends CustomRecipe {
    public static final RecipeSerializer<CoveredSpellbookRecipe> SERIALIZER = new RecipeSerializer<>(
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .xmap(CoveredSpellbookRecipe::new, CoveredSpellbookRecipe::category),
            CraftingBookCategory.STREAM_CODEC.map(CoveredSpellbookRecipe::new, CoveredSpellbookRecipe::category).cast());
    private static final TagKey<Item> COVER_MATERIAL = TagKey.create(Registries.ITEM, HexGloop.id("spellbook_cover_material"));

    private final CraftingBookCategory category;

    private CoveredSpellbookRecipe(CraftingBookCategory category) {
        this.category = category;
    }

    @Override
    public CraftingBookCategory category() {
        return category;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !uncasedBook(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return uncasedBook(input).transmuteCopy(HexGloop.COVERED_SPELLBOOK.get(), 1);
    }

    @Override
    public List<RecipeDisplay> display() {
        var leather = new SlotDisplay.TagSlotDisplay(BuiltInRegistries.ITEM.getOrThrow(COVER_MATERIAL));
        var book = new SlotDisplay.ItemSlotDisplay(HexItems.SPELLBOOK.get());
        var netherite = new SlotDisplay.ItemSlotDisplay(Items.NETHERITE_INGOT);
        var result = new SlotDisplay.ItemSlotDisplay(HexGloop.COVERED_SPELLBOOK.get());
        var station = new SlotDisplay.ItemSlotDisplay(Items.CRAFTING_TABLE);
        return List.of(new ShapedCraftingRecipeDisplay(3, 3,
                List.of(leather, leather, leather, leather, book, leather, leather, netherite, leather), result, station));
    }

    @Override
    public RecipeSerializer<CoveredSpellbookRecipe> getSerializer() {
        return SERIALIZER;
    }

    private static ItemStack uncasedBook(CraftingInput input) {
        if (input.width() != 3 || input.height() != 3 || input.ingredientCount() != 9) return ItemStack.EMPTY;
        var book = input.getItem(1, 1);
        if (!book.is(HexItems.SPELLBOOK.get()) || !input.getItem(1, 2).is(Items.NETHERITE_INGOT)) return ItemStack.EMPTY;
        for (int slot = 0; slot < input.size(); slot++) {
            if (slot != 4 && slot != 7 && !input.getItem(slot).is(COVER_MATERIAL)) return ItemStack.EMPTY;
        }
        return book;
    }
}
