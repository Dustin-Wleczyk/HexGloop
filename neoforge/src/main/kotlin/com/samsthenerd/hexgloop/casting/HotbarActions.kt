package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getDoubleBetween
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.misc.MediaConstants
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand

private fun CastingEnvironment.hotbarPlayer(): ServerPlayer = castingEntity as? ServerPlayer ?: throw MishapBadCaster()

object ReadHotbar : ConstMediaAction {
    override val argc = 0

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> =
        env.hotbarPlayer().inventory.selectedSlot.toDouble().asActionResult
}

object SelectHotbar : SpellAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val player = env.hotbarPlayer()
        val slot = args.getDoubleBetween(0, 0.0, 8.0, argc).toInt()
        val change = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                player.inventory.setSelectedSlot(slot)
                player.connection.send(ClientboundSetHeldSlotPacket(slot))
            }
        }
        return SpellAction.Result(change, MediaConstants.DUST_UNIT / 8, emptyList())
    }
}

object SwapHands : SpellAction {
    override val argc = 0

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val player = env.hotbarPlayer()
        val exchange = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                val main = player.mainHandItem
                val off = player.offhandItem
                player.setItemInHand(InteractionHand.MAIN_HAND, off)
                player.setItemInHand(InteractionHand.OFF_HAND, main)
                player.containerMenu.broadcastChanges()
            }
        }
        return SpellAction.Result(exchange, MediaConstants.DUST_UNIT / 8, emptyList())
    }
}
