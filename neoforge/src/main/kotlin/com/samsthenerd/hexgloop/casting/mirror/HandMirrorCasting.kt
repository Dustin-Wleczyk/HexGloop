package com.samsthenerd.hexgloop.casting.mirror

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.CastingEnvironmentComponent
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import com.samsthenerd.hexgloop.items.HandMirror
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import java.util.function.Predicate

object HandMirrorCasting {
    private val key = object : CastingEnvironmentComponent.Key<Reflections> {}

    @JvmStatic
    fun reflected(env: CastingEnvironment, player: ServerPlayer, hand: InteractionHand): ItemStack? {
        val mirror = player.getItemInHand(hand)
        val entity = HandMirror.reflectedEntity(mirror, player) ?: return null
        val session = env.getExtension(key) ?: Reflections().also(env::addExtension)
        val existing = session.snapshots[entity]
        if (existing != null && ItemStack.matches(existing.before, entity.item)) return existing.virtual
        val before = entity.item.copy()
        return before.copy().also { session.snapshots[entity] = Reflection(player, hand, mirror, before, it) }
    }

    @JvmStatic
    fun replace(env: CastingEnvironment, player: ServerPlayer, hand: InteractionHand?,
        expected: Predicate<ItemStack>, replacement: ItemStack): Boolean {
        if (hand == null || hand == env.castingHand) return false
        val current = reflected(env, player, hand) ?: return false
        if (!expected.test(current)) return false
        val target = HandMirror.reflectedEntity(player.getItemInHand(hand), player) ?: return false
        val session = env.getExtension(key) ?: return false
        val snapshot = session.snapshots[target] ?: return false
        if (!HandMirror.storeReflection(target, snapshot.before, replacement)) return false
        session.snapshots.remove(target)
        return true
    }

    private data class Reflection(val player: ServerPlayer, val hand: InteractionHand, val mirror: ItemStack,
        val before: ItemStack, val virtual: ItemStack)

    private class Reflections : CastingEnvironmentComponent.PostCast {
        val snapshots = linkedMapOf<ItemEntity, Reflection>()
        override fun getKey(): CastingEnvironmentComponent.Key<Reflections> = HandMirrorCasting.key

        override fun onPostCast(image: CastingImage) {
            for ((target, state) in snapshots) {
                if (state.player.getItemInHand(state.hand) === state.mirror &&
                    HandMirror.reflectedEntity(state.mirror, state.player) === target &&
                    !ItemStack.matches(state.before, state.virtual)) {
                    HandMirror.storeReflection(target, state.before, state.virtual)
                }
            }
            snapshots.clear()
        }
    }
}
