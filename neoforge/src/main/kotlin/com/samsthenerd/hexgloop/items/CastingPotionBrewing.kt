package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.item.PigmentItem
import at.petrak.hexcasting.api.pigment.FrozenPigment
import com.mojang.serialization.MapCodec
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.util.Util
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.BrewingInput
import net.minecraft.world.item.crafting.BrewingRecipe
import net.minecraft.world.item.crafting.RecipeSerializer
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.common.crafting.ICustomIngredient
import net.neoforged.neoforge.common.crafting.IngredientType
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.function.Supplier
import java.util.stream.Stream

class CastingPotionBrewing(recipe: BrewingRecipe) : BrewingRecipe(recipe.input, recipe.reagent, recipe.output) {
    override fun getSerializer(): RecipeSerializer<BrewingRecipe> = BREWING_SERIALIZER.get()

    override fun assemble(input: BrewingInput): ItemStack {
        val result = super.assemble(input)
        val pigment = input.reagent()
        if (pigment.item is PigmentItem)
            result.set(CastingPotion.BREW_PIGMENT.get(), FrozenPigment(pigment.copyWithCount(1), Util.NIL_UUID))
        return result
    }

    companion object {
        private val serializers = DeferredRegister.create(Registries.RECIPE_SERIALIZER, HexGloop.ID)
        private val ingredients = DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, HexGloop.ID)
        private val BREWING_SERIALIZER = serializers.register("casting_potion", Supplier {
            RecipeSerializer(BrewingRecipe.MAP_CODEC.xmap<BrewingRecipe>(::CastingPotionBrewing) { it },
                BrewingRecipe.STREAM_CODEC.map<BrewingRecipe>(::CastingPotionBrewing) { it })
        })
        private val PIGMENT_INGREDIENT = ingredients.register("pigment", Supplier {
            IngredientType(MapCodec.unit(PigmentIngredient))
        })

        @JvmStatic fun register(bus: IEventBus) {
            serializers.register(bus)
            ingredients.register(bus)
        }
    }

    private object PigmentIngredient : ICustomIngredient {
        override fun test(stack: ItemStack) = stack.item is PigmentItem
        override fun items(): Stream<Holder<Item>> = BuiltInRegistries.ITEM.listElements()
            .filter { it.value() is PigmentItem }.map { it }
        override fun isSimple() = true
        override fun getType(): IngredientType<*> = PIGMENT_INGREDIENT.get()
    }
}
