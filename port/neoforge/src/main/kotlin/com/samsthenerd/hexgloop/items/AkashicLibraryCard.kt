package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.item.IotaHolderItem
import at.petrak.hexcasting.common.blocks.akashic.BlockAkashicRecord
import com.samsthenerd.hexgloop.HexGloop
import com.samsthenerd.hexgloop.casting.providerIota
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.nbt.StringTag
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.world.InteractionResult
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.context.UseOnContext
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Consumer

class AkashicLibraryCard(properties: Properties) : Item(properties), IotaHolderItem {
    override fun useOn(context: UseOnContext): InteractionResult {
        val world = context.level
        if (world.getBlockState(context.clickedPos).block !is BlockAkashicRecord) return InteractionResult.PASS
        if (!world.isClientSide) bind(context.itemInHand, world.dimension().identifier())
        return InteractionResult.SUCCESS
    }

    override fun readIota(stack: ItemStack): Iota? {
        if (!ModList.get().isLoaded("moreiotas")) return null
        return address(stack)?.let { providerIota("moreiotas:string", StringTag.valueOf(it.toString())) }
    }

    override fun writeable(stack: ItemStack) = true

    override fun canWrite(stack: ItemStack, datum: Iota?) = datum == null

    override fun writeDatum(stack: ItemStack, datum: Iota?) {
        if (datum == null) bind(stack, null)
    }

    override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay,
                                 lines: Consumer<Component>, flag: TooltipFlag) {
        address(stack)?.let { lines.accept(Component.translatable("item.hexgloop.library_card.tooltip_dimension", it.toString())) }
    }

    private fun bind(stack: ItemStack, dimension: Identifier?) {
        stack.set(BOUND_DIMENSION.get(), dimension)
        if (stack.get(DataComponents.CUSTOM_DATA)?.contains(LEGACY_DIMENSION) == true) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack) { it.remove(LEGACY_DIMENSION) }
        }
    }

    companion object {
        private const val LEGACY_DIMENSION = "bound_dimension"
        private val COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, HexGloop.ID)
        private val BOUND_DIMENSION = COMPONENTS.registerComponentType<Identifier>(LEGACY_DIMENSION) { builder ->
            builder.persistent(Identifier.CODEC).networkSynchronized(Identifier.STREAM_CODEC)
        }

        @JvmStatic fun register(bus: IEventBus) = COMPONENTS.register(bus)

        @JvmStatic fun address(stack: ItemStack): Identifier? {
            val native = stack.get(BOUND_DIMENSION.get())
            if (native != null) return native
            val legacy = stack.get(DataComponents.CUSTOM_DATA)?.copyTag()?.getStringOr(LEGACY_DIMENSION, "")
            return legacy?.takeIf(String::isNotEmpty)?.let(Identifier::tryParse)
        }
    }
}
