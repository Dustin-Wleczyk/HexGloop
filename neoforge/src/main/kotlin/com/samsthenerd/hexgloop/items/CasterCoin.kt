package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.item.IotaHolderItem
import at.petrak.hexcasting.common.lib.HexDataComponents
import com.mojang.serialization.Codec
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.ChatFormatting
import net.minecraft.core.UUIDUtil
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.network.codec.ByteBufCodecs
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.UUID
import java.util.function.Consumer

class CasterCoin(properties: Properties) : Item(properties), IotaHolderItem {
    override fun writeable(stack: ItemStack) = true
    override fun canWrite(stack: ItemStack, iota: Iota?) = true
    override fun emptyIota(stack: ItemStack): Iota = NullIota()

    override fun writeDatum(stack: ItemStack, iota: Iota?) {
        if (iota == null) stack.remove(HexDataComponents.IOTA_HOLDER_IOTA.get())
        else stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota)
        stack.remove(WRITER.get())
    }

    override fun getName(stack: ItemStack): Component =
        if (stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get())) Component.translatable("item.hexgloop.casters_coin.bound")
        else super.getName(stack)

    override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay,
                                 text: Consumer<Component>, flag: TooltipFlag) {
        val binder = writer(stack) ?: return
        val name = Component.literal(binder.name).withStyle(ChatFormatting.AQUA, ChatFormatting.ITALIC)
        text.accept(Component.translatable("item.hexgloop.casters_coin.bound_caster", name)
            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC))
    }

    data class Writer(val id: UUID, val name: String) {
        companion object {
            val CODEC: Codec<Writer> = RecordCodecBuilder.create { instance ->
                instance.group(UUIDUtil.CODEC.fieldOf("id").forGetter(Writer::id),
                    Codec.STRING.fieldOf("name").forGetter(Writer::name)).apply(instance, ::Writer)
            }
            val STREAM = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Writer::id,
                ByteBufCodecs.STRING_UTF8, Writer::name, ::Writer)
        }
    }

    companion object {
        private val components = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HexGloop.ID)
        private val WRITER = components.register("coin_writer") { ->
            DataComponentType.builder<Writer>().persistent(Writer.CODEC).networkSynchronized(Writer.STREAM.cast()).build()
        }

        @JvmStatic fun register(bus: IEventBus) = components.register(bus)

        fun bind(stack: ItemStack, caster: ServerPlayer?) {
            if (caster != null && stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get())) {
                stack.set(WRITER.get(), Writer(caster.uuid, caster.name.string))
            }
        }

        fun writer(stack: ItemStack): Writer? =
            if (stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get())) stack.get(WRITER.get()) else null
    }
}
