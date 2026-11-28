package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.pigment.FrozenPigment
import at.petrak.hexcasting.common.items.magic.ItemPackagedHex
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.advancements.triggers.CriteriaTriggers
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.registries.Registries
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Prediction
import net.minecraft.util.Util
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.ItemUseAnimation
import net.minecraft.world.item.Items
import net.minecraft.world.level.Level
import net.minecraft.world.level.gameevent.GameEvent
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

class CastingPotion(properties: Properties) : ItemPackagedHex(properties) {
    override fun cooldown() = 0
    override fun breakAfterDepletion() = false
    override fun canDrawMediaFromInventory(stack: ItemStack) = false

    // A potion casts with the drinker’s current pigment, including any change made by its program.
    override fun getPigment(stack: ItemStack): FrozenPigment? = null

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        if (!hasHex(player.getItemInHand(hand))) return InteractionResult.PASS
        player.startUsingItem(hand)
        return InteractionResult.CONSUME
    }

    override fun getUseDuration(stack: ItemStack, entity: LivingEntity) = if (hasHex(stack)) 32 else 0

    override fun getUseAnimation(stack: ItemStack): ItemUseAnimation =
        if (hasHex(stack)) ItemUseAnimation.DRINK else ItemUseAnimation.NONE

    override fun inventoryTick(stack: ItemStack, level: ServerLevel, entity: Entity, slot: EquipmentSlot?) {
        if (entity is ServerPlayer) ownedPigment(stack, entity)
    }

    override fun finishUsingItem(stack: ItemStack, level: Level, entity: LivingEntity): ItemStack {
        if (entity !is ServerPlayer || !hasHex(stack)) return stack
        val hand = entity.usedItemHand
        if (entity.getItemInHand(hand) !== stack) return stack
        CriteriaTriggers.CONSUME_ITEM.trigger(entity, stack)
        val api = HexAPI.instance()
        val before = api.getPigment(entity)
        val override = ownedPigment(stack, entity)
        val originalCapacity = getMaxMedia(stack)
        if (override != null) api.setPigment(entity, override)
        try {
            super.use(level, entity, hand)
        } finally {
            if (override != null && samePigment(override, api.getPigment(entity))) api.setPigment(entity, before)
        }
        entity.gameEvent(GameEvent.DRINK)
        if (entity.isCreative) return stack

        stack.shrink(1)
        val glass = ItemStack(Items.GLASS_BOTTLE)
        if (stack.isEmpty) return glass
        setMedia(stack, originalCapacity)
        entity.inventory.placeItemBackInInventory(glass, Prediction.SERVER_ONLY)
        return stack
    }

    private fun ownedPigment(stack: ItemStack, player: ServerPlayer): FrozenPigment? {
        val pigment = brewedPigment(stack) ?: return null
        if (pigment.owner() != Util.NIL_UUID) return pigment
        return FrozenPigment(pigment.item(), player.uuid).also { stack.set(BREW_PIGMENT.get(), it) }
    }

    private fun samePigment(first: FrozenPigment, second: FrozenPigment) =
        first.owner() == second.owner() && ItemStack.matches(first.item(), second.item())

    companion object {
        private val components = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HexGloop.ID)
        @JvmField val BREW_PIGMENT = components.register("casting_potion_pigment", Supplier {
            DataComponentType.builder<FrozenPigment>().persistent(FrozenPigment.CODEC)
                .networkSynchronized(FrozenPigment.STREAM_CODEC).build()
        })

        @JvmStatic fun register(bus: IEventBus) = components.register(bus)
        @JvmStatic fun brewedPigment(stack: ItemStack): FrozenPigment? = stack.get(BREW_PIGMENT.get())
    }
}
