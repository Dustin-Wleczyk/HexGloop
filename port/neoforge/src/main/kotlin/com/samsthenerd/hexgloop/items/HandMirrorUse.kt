package com.samsthenerd.hexgloop.items

import com.mojang.datafixers.util.Pair
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.minecraft.world.level.Level
import java.util.WeakHashMap

/** Installs the reflected stack only for the native callbacks that advance or release use. */
object HandMirrorUse {
    private class Session(
        val hand: InteractionHand,
        val mirror: ItemStack,
        val link: HandMirror.Link,
        val dimension: ResourceKey<Level>,
        val active: ItemStack,
        var expected: ItemStack,
    ) {
        var delegating = false
    }

    private val sessions = WeakHashMap<ServerPlayer, Session>()

    internal fun start(player: ServerPlayer, hand: InteractionHand, mirror: ItemStack) {
        val target = HandMirror.reflectedEntity(mirror, player)
        val link = HandMirror.binding(mirror)
        if (target == null || link == null) {
            player.stopUsingItem()
            syncEquipment(player, hand)
            return
        }
        sessions[player] = Session(hand, mirror, link, player.level().dimension(), player.useItem, target.item.copy())
    }

    @JvmStatic
    fun advance(player: ServerPlayer, vanilla: Runnable) {
        val session = sessions[player]
        if (session == null || session.delegating) {
            vanilla.run()
            return
        }

        val hand = session.hand
        if (!player.isUsingItem || player.useItem !== session.active) {
            sessions.remove(player)
            syncEquipment(player, hand)
            vanilla.run()
            return
        }
        val mirror = session.mirror
        val target = if (player.usedItemHand == hand &&
            player.level().dimension() == session.dimension && player.getItemInHand(hand) === mirror &&
            HandMirror.binding(mirror) == session.link) HandMirror.reflectedEntity(mirror, player) else null
        if (target == null || !ItemStack.matches(session.expected, target.item)) {
            stop(player, hand)
            return
        }

        session.delegating = true
        player.setItemInHand(hand, player.useItem)
        var completed = false
        try {
            vanilla.run()
            val remainder = player.getItemInHand(hand)
            if (!ItemStack.matches(session.expected, remainder)) {
                if (!HandMirror.storeReflection(target, session.expected, remainder)) return
                session.expected = remainder.copy()
            }
            completed = true
        } finally {
            player.setItemInHand(hand, mirror)
            session.delegating = false
            if (!completed || !player.isUsingItem) stop(player, hand)
        }
    }

    private fun stop(player: ServerPlayer, hand: InteractionHand) {
        sessions.remove(player)
        if (player.isUsingItem) player.stopUsingItem()
        syncEquipment(player, hand)
    }

    private fun syncEquipment(player: ServerPlayer, hand: InteractionHand) {
        val level = player.level()
        val equipment = Pair.of(hand.asEquipmentSlot(), player.getItemInHand(hand).copy())
        level.chunkSource.sendToTrackingPlayers(player, ClientboundSetEquipmentPacket(player.id, listOf(equipment)))
    }
}
