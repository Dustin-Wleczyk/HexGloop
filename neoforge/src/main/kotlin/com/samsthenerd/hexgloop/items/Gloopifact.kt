package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.item.IotaHolderItem
import at.petrak.hexcasting.common.items.magic.ItemPackagedHex
import at.petrak.hexcasting.common.lib.HexDataComponents
import net.minecraft.network.chat.Component
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import java.util.function.Consumer

class Gloopifact(properties: Properties) : ItemPackagedHex(properties), IotaHolderItem {
    override fun breakAfterDepletion() = false
    override fun cooldown() = 0
    override fun canDrawMediaFromInventory(stack: ItemStack) = true
    override fun writeable(stack: ItemStack) = hasHex(stack)
    override fun canWrite(stack: ItemStack, iota: Iota?) = iota == null || hasHex(stack)

    override fun writeDatum(stack: ItemStack, iota: Iota?) {
        if (iota == null) stack.remove(HexDataComponents.IOTA_HOLDER_IOTA.get())
        else if (hasHex(stack)) stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota)
    }

    override fun clearHex(stack: ItemStack) {
        if (readIota(stack) == null) super.clearHex(stack)
    }

    override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay,
        output: Consumer<Component>, flag: TooltipFlag) {
        val lines = mutableListOf<Component>()
        IotaHolderItem.appendHoverText(this, stack, lines, flag)
        lines.forEach(output)
        super.appendHoverText(stack, context, display, output, flag)
    }
}
