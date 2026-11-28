package com.samsthenerd.hexgloop.recipes;

import at.petrak.hexcasting.common.items.storage.ItemSpellbook;
import at.petrak.hexcasting.common.items.storage.ItemFocus;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public final class SealMultiFocusRecipe extends CustomRecipe {
    public static final RecipeSerializer<SealMultiFocusRecipe> SERIALIZER = new RecipeSerializer<>(
            CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .xmap(SealMultiFocusRecipe::new, SealMultiFocusRecipe::category),
            CraftingBookCategory.STREAM_CODEC.map(SealMultiFocusRecipe::new, SealMultiFocusRecipe::category).cast());

    private final CraftingBookCategory category;

    private SealMultiFocusRecipe(CraftingBookCategory category) {
        this.category = category;
    }

    @Override
    public CraftingBookCategory category() {
        return category;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return !sealableBook(input).isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        var source = sealableBook(input);
        if (source.isEmpty()) return ItemStack.EMPTY;
        var sealed = source.copyWithCount(1);
        if (sealed.getItem() instanceof ItemFocus) {
            ItemFocus.seal(sealed);
        } else {
            ItemSpellbook.setSealed(sealed, true);
        }
        return sealed;
    }

    @Override
    public RecipeSerializer<SealMultiFocusRecipe> getSerializer() {
        return SERIALIZER;
    }

    private static ItemStack sealableBook(CraftingInput input) {
        if (input.ingredientCount() != 2) return ItemStack.EMPTY;
        ItemStack book = ItemStack.EMPTY;
        boolean comb = false;
        for (var stack : input.items()) {
            if (stack.is(Items.HONEYCOMB)) {
                comb = true;
            } else if (stack.is(HexGloop.MULTI_FOCUS.get()) || stack.is(HexGloop.COVERED_SPELLBOOK.get())
                    || stack.is(HexGloop.FOCAL_PENDANT.get()) || stack.is(HexGloop.FOCAL_RING.get())) {
                book = stack;
            }
        }
        if (!comb || book.isEmpty()) return ItemStack.EMPTY;
        if (book.getItem() instanceof ItemFocus) {
            return book.has(HexDataComponents.IOTA_HOLDER_IOTA.get()) && !ItemFocus.isSealed(book)
                    ? book : ItemStack.EMPTY;
        }
        return !ItemSpellbook.isSealed(book) && ((ItemSpellbook) book.getItem()).readIota(book) != null
                ? book : ItemStack.EMPTY;
    }
}
