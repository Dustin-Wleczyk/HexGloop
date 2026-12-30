package com.samsthenerd.hexgloop.recipes;

import at.petrak.hexcasting.common.recipe.ingredient.brainsweep.VillagerIngredient;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;

public record ItemFlayingRecipe(Ingredient ingredient, VillagerIngredient villager, Holder<Item> result,
                                int inCount, int resultCount, boolean preserveNbt, boolean addVillagerNbt,
                                CompoundTag addedNbt) implements Recipe<ItemFlayingRecipe.Input> {
    private static final Codec<Integer> COUNT = Codec.intRange(1, Item.ABSOLUTE_MAX_STACK_SIZE);
    public static final MapCodec<ItemFlayingRecipe> CODEC = RecordCodecBuilder.mapCodec(builder -> builder.group(
            Ingredient.CODEC.fieldOf("ingredient").forGetter(ItemFlayingRecipe::ingredient),
            VillagerIngredient.Type.CODEC.fieldOf("villagerIn").forGetter(ItemFlayingRecipe::villager),
            Item.CODEC.fieldOf("result").forGetter(ItemFlayingRecipe::result),
            COUNT.optionalFieldOf("inCount", 1).forGetter(ItemFlayingRecipe::inCount),
            COUNT.optionalFieldOf("resultCount", 1).forGetter(ItemFlayingRecipe::resultCount),
            Codec.BOOL.optionalFieldOf("preserveNbt", true).forGetter(ItemFlayingRecipe::preserveNbt),
            Codec.BOOL.optionalFieldOf("addVillagerNbt", false).forGetter(ItemFlayingRecipe::addVillagerNbt),
            CompoundTag.CODEC.optionalFieldOf("addedNbt", new CompoundTag()).forGetter(ItemFlayingRecipe::addedNbt)
    ).apply(builder, ItemFlayingRecipe::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemFlayingRecipe> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC.codec());

    public record Input(ItemStack item, Villager subject) implements RecipeInput {
        @Override public int size() { return 1; }
        @Override public ItemStack getItem(int index) {
            if (index != 0) throw new IndexOutOfBoundsException(index);
            return item;
        }
    }

    @Override
    public boolean matches(Input input, Level level) {
        return level instanceof ServerLevel server && input.item().getCount() >= inCount
                && ingredient.test(input.item()) && villager.test(input.subject(), server)
                && resultCount <= result.value().getDefaultMaxStackSize();
    }

    @Override
    public ItemStack assemble(Input input) {
        var output = new ItemStack(result, resultCount);
        var custom = preserveNbt ? input.item().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag()
                : new CompoundTag();
        custom.merge(addedNbt);
        if (addVillagerNbt) {
            var villager = input.subject();
            var data = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, villager.registryAccess());
            villager.saveWithoutId(data);
            var stored = data.buildResult();
            stored.putString("id", "minecraft:villager");
            custom.put("stored_mind", stored);
        }
        if (!custom.isEmpty()) output.set(DataComponents.CUSTOM_DATA, CustomData.of(custom));
        return output;
    }

    @Override public boolean isSpecial() { return true; }
    @Override public boolean showNotification() { return false; }
    @Override public String group() { return ""; }
    @Override public PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }
    @Override public net.minecraft.world.item.crafting.RecipeBookCategory recipeBookCategory() { return RecipeBookCategories.CRAFTING_MISC; }
    @Override public net.minecraft.world.item.crafting.RecipeType<ItemFlayingRecipe> getType() { return HexGloop.ITEM_FLAYING.get(); }
    @Override public net.minecraft.world.item.crafting.RecipeSerializer<ItemFlayingRecipe> getSerializer() { return HexGloop.ITEM_FLAYING_SERIALIZER.get(); }
}
