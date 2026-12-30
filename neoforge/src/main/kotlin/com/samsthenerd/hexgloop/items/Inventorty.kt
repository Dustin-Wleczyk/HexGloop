package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.items.magic.ItemPackagedHex
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.stats.Stats
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.SlotAccess
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.AbstractContainerMenu
import net.minecraft.world.inventory.ClickAction
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level

class Inventorty(properties: Properties) : ItemPackagedHex(properties) {
    override fun breakAfterDepletion() = false
    override fun cooldown() = 0
    override fun canDrawMediaFromInventory(stack: ItemStack) = false
    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult = InteractionResult.PASS

    override fun overrideStackedOnOther(stack: ItemStack, slot: Slot, action: ClickAction, player: Player): Boolean =
        click(stack, slot, action, player, carried = true)

    override fun overrideOtherStackedOnMe(
        stack: ItemStack, other: ItemStack, slot: Slot, action: ClickAction, player: Player, cursor: SlotAccess,
    ): Boolean = click(stack, slot, action, player, carried = false)

    private fun click(stack: ItemStack, slot: Slot, action: ClickAction, player: Player, carried: Boolean): Boolean {
        if (action != ClickAction.SECONDARY || player.isSpectator || !hasHex(stack) ||
            player.cooldowns.isOnCooldown(stack) || !slot.isActive) return false
        if (player !is ServerPlayer) return player.level().isClientSide
        val menu = player.containerMenu
        if (!menu.stillValid(player) || menu.slots.none { it === slot }) return false
        if (carried && menu.carried !== stack || !carried && (slot.item !== stack || !slot.mayPickup(player))) return false
        val program = getHex(stack, player.level()) ?: return false
        val env = InventortyCastEnv(player, menu, stack)
        val index = env.indexOf(slot) ?: return false
        val operands: List<Iota> = listOf(BooleanIota(carried), DoubleIota(index.toDouble()))
        val image = CastingImage(TreeList.from(operands), 0, TreeList.empty(), false, false, 0, emptyMap())
        CastingVM(image, env).queueExecuteAndWrapIotas(program, player.level())
        player.awardStat(Stats.ITEM_USED.get(this))
        val sound = if (player.random.nextBoolean()) SoundEvents.CAT_PURR_BABY.value() else SoundEvents.CAT_PURREOW_BABY.value()
        player.level().playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1f, 1f)
        menu.broadcastChanges()
        return true
    }
}

internal class InventortyCastEnv(player: ServerPlayer, val menu: AbstractContainerMenu, val carrier: ItemStack) :
    PackagedItemCastEnv(player, InteractionHand.MAIN_HAND) {
    val owner: ServerPlayer = player
    val sections: List<List<Slot>>

    init {
        val grouped = menu.slots.groupBy { it.container }
        val playerSlots = grouped[player.inventory].orEmpty()
        val other = grouped.entries.filter { it.key !== player.inventory }.sortedByDescending { it.key.containerSize }
        sections = (listOf(playerSlots) + other.map { it.value }).map { it.sortedBy(Slot::getContainerSlot) }
    }

    fun indexOf(slot: Slot): Int? {
        for ((section, slots) in sections.withIndex()) {
            val index = slots.indexOf(slot)
            if (index in 0 until 1000) return section * 1000 + index
        }
        return null
    }

    fun isCurrent(): Boolean = owner.containerMenu === menu && menu.stillValid(owner)

    override fun extractMediaEnvironment(cost: Long, simulate: Boolean): Long {
        if (cost <= 0 || owner.isCreative) return 0
        return cost - (HexAPI.instance().findMediaHolder(carrier)?.withdrawMedia(cost, simulate) ?: 0)
    }

    override fun getPigment() = (carrier.item as Inventorty).getPigment(carrier) ?: HexAPI.instance().getPigment(owner)
}
