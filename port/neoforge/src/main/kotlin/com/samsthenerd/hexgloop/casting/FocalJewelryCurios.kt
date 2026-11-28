package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.HexAPI
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.world.entity.LivingEntity
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import top.theillusivec4.curios.api.CuriosApi
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler

/** Called only when the optional Curios provider is installed. */
object FocalJewelryCurios {
    @JvmStatic fun hasCastingRing(player: LivingEntity): Boolean {
        val slots = CuriosApi.getCuriosInventoryOrNull(player)?.curios?.get("ring")?.stacks ?: return false
        return (0 until slots.slots).any { slots.getStackInSlot(it).`is`(HexGloop.CASTING_RING.get()) }
    }

    internal fun findPendant(player: ServerPlayer): WornFocus? {
        val inventory = CuriosApi.getCuriosInventoryOrNull(player) ?: return null
        val slots = inventory.curios["necklace"]?.stacks ?: return null
        return (0 until slots.slots).firstNotNullOfOrNull { find(inventory, "necklace", it) }
    }

    internal fun castingFrogs(player: ServerPlayer): List<WornFrog> {
        val inventory = CuriosApi.getCuriosInventoryOrNull(player) ?: return emptyList()
        return buildList {
            for ((slot, handler) in inventory.curios) {
                val stacks = handler.stacks
                for (index in 0 until stacks.slots) {
                    val current = stacks.getStackInSlot(index)
                    if (!current.`is`(HexGloop.CASTING_FROG.get())) continue
                    val saved = current.copy()
                    add(WornFrog(saved.copy()) { updated ->
                        if (ItemStack.matches(stacks.getStackInSlot(index), saved)) inventory.setEquippedCurio(slot, index, updated)
                    })
                }
            }
        }
    }

    internal fun findRing(player: ServerPlayer, leftFirst: Boolean): WornFocus? {
        val inventory = CuriosApi.getCuriosInventoryOrNull(player) ?: return null
        return if (leftFirst) find(inventory, "ring", 1) ?: find(inventory, "ring", 0)
        else find(inventory, "ring", 0) ?: find(inventory, "ring", 1)
    }

    private fun find(inventory: ICuriosItemHandler, slot: String, index: Int): WornFocus? {
        val stacks = inventory.curios[slot]?.stacks ?: return null
        if (index !in 0 until stacks.slots) return null
        val stack = stacks.getStackInSlot(index)
        if (stack.isEmpty || HexAPI.instance().findIotaHolder(stack) == null) return null
        return WornFocus(stack, { stacks.getStackInSlot(index) }, { inventory.setEquippedCurio(slot, index, it) })
    }
}

internal class WornFrog(val stack: ItemStack, val commit: (ItemStack) -> Unit)
