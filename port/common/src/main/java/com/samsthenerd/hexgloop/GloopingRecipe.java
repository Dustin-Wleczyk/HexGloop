package com.samsthenerd.hexgloop;

import at.petrak.hexcasting.api.misc.MediaConstants;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

record GloopingRecipe(List<Requirement> ingredients, Holder<Item> result, long mediaCost, int priority)
        implements Recipe<GloopingRecipe.Input> {
    static final MapCodec<GloopingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Requirement.CODEC.listOf(1, 128).fieldOf("ingredients").forGetter(GloopingRecipe::ingredients),
            Item.CODEC.fieldOf("result").forGetter(GloopingRecipe::result),
            Codec.LONG.validate(value -> value >= 0 && value <= GloopRecipeRules.MAX_MEDIA
                    ? DataResult.success(value) : DataResult.error(() -> "Invalid energizer media cost")).optionalFieldOf("mediaCost", MediaConstants.CRYSTAL_UNIT).forGetter(GloopingRecipe::mediaCost),
            Codec.INT.optionalFieldOf("priority", 0).forGetter(GloopingRecipe::priority)
    ).apply(instance, GloopingRecipe::new));
    static final StreamCodec<RegistryFriendlyByteBuf, GloopingRecipe> STREAM_CODEC = StreamCodec.composite(
            Requirement.STREAM_CODEC.apply(ByteBufCodecs.list(128)), GloopingRecipe::ingredients,
            Item.STREAM_CODEC, GloopingRecipe::result, ByteBufCodecs.VAR_LONG, GloopingRecipe::mediaCost,
            ByteBufCodecs.VAR_INT, GloopingRecipe::priority, GloopingRecipe::new);

    int[] plan(Input input) {
        int[] taken = new int[input.size()];
        for (var requirement : ingredients) {
            int remaining = requirement.count();
            for (int index = 0; remaining > 0 && index < input.size(); index++) {
                var stack = input.getItem(index);
                if (!requirement.ingredient().test(stack)) continue;
                int used = Math.min(remaining, stack.getCount() - taken[index]);
                taken[index] += used;
                remaining -= used;
            }
            if (remaining != 0) return null;
        }
        return taken;
    }

    @Override public boolean matches(Input input, Level level) { return plan(input) != null; }
    @Override public ItemStack assemble(Input input) { return new ItemStack(result); }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return ""; }
    @Override public boolean isSpecial() { return true; }
    @Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
    @Override public RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }
    @Override
    @SuppressWarnings("unchecked")
    public RecipeType<GloopingRecipe> getType() {
        return (RecipeType<GloopingRecipe>) BuiltInRegistries.RECIPE_TYPE.getOptional(GloopRecipeRules.ID).orElseThrow();
    }

    @Override
    @SuppressWarnings("unchecked")
    public RecipeSerializer<GloopingRecipe> getSerializer() {
        return (RecipeSerializer<GloopingRecipe>) BuiltInRegistries.RECIPE_SERIALIZER.getOptional(GloopRecipeRules.ID).orElseThrow();
    }

    record Input(List<ItemStack> stacks) implements RecipeInput {
        @Override public int size() { return stacks.size(); }
        @Override public ItemStack getItem(int index) { return stacks.get(index); }
    }

    record Requirement(Ingredient ingredient, int count) {
        static final Codec<Requirement> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Ingredient.CODEC.fieldOf("ingredient").forGetter(Requirement::ingredient),
                Codec.intRange(1, 4096).optionalFieldOf("count", 1).forGetter(Requirement::count)
        ).apply(instance, Requirement::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Requirement> STREAM_CODEC = StreamCodec.composite(
                Ingredient.CONTENTS_STREAM_CODEC, Requirement::ingredient, ByteBufCodecs.VAR_INT,
                Requirement::count, Requirement::new);
    }
}
