package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.item.IotaHolderItem
import at.petrak.hexcasting.common.lib.HexDataComponents
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.core.UUIDUtil
import net.minecraft.core.component.DataComponentType
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentSerialization
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.MinecraftServer
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.tags.TagKey
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.TooltipFlag
import net.minecraft.world.item.component.TooltipDisplay
import net.minecraft.world.item.context.UseOnContext
import net.minecraft.world.level.Level
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.server.ServerLifecycleHooks
import java.util.UUID
import java.util.function.Consumer
import java.util.function.Supplier

class HandMirror(properties: Properties) : Item(properties), IotaHolderItem {
    override fun writeable(stack: ItemStack) = true

    override fun canWrite(stack: ItemStack, iota: Iota?): Boolean = iota == null || writableTarget(iota) != null

    override fun readIota(stack: ItemStack): Iota? =
        super<IotaHolderItem>.readIota(stack) ?: binding(stack)?.let { EntityIota(it.entity, stack.get(reflectedName.get())) }

    override fun writeDatum(stack: ItemStack, iota: Iota?) {
        if (iota == null) {
            stack.remove(HexDataComponents.IOTA_HOLDER_IOTA.get())
            stack.remove(link.get())
            stack.remove(reflectedName.get())
            stack.remove(active.get())
            val legacy = stack.get(DataComponents.CUSTOM_DATA)
            if (legacy != null && legacy.contains("item_in_mirror_uuid")) {
                val tag = legacy.copyTag()
                for (key in listOf("item_in_mirror_uuid", "item_dimension", "item_in_mirror_desc", "is_mirror_activated")) tag.remove(key)
                if (tag.isEmpty) stack.remove(DataComponents.CUSTOM_DATA)
                else stack.set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag))
            }
            return
        }
        val target = writableTarget(iota) ?: return
        val level = target.level() as? ServerLevel ?: return
        stack.set(link.get(), Link(level.dimension(), target.uuid))
        stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota)
        stack.set(reflectedName.get(), target.item.hoverName)
        stack.set(active.get(), true)
    }

    override fun inventoryTick(stack: ItemStack, level: ServerLevel, entity: Entity, slot: EquipmentSlot?) {
        val player = entity as? ServerPlayer ?: return
        val target = reflectedEntity(stack, player)
        if (target == null) {
            if (stack.has(active.get())) stack.remove(active.get())
        } else {
            val name = target.item.hoverName
            if (stack.get(reflectedName.get()) != name) stack.set(reflectedName.get(), name)
            if (!stack.has(active.get())) stack.set(active.get(), true)
        }
    }

    override fun appendHoverText(stack: ItemStack, context: TooltipContext, display: TooltipDisplay,
        output: Consumer<Component>, flag: TooltipFlag) {
        val name = stack.get(reflectedName.get()) ?: return
        val key = if (stack.has(active.get())) "item.hexgloop.hand_mirror.tooltip" else "item.hexgloop.hand_mirror.tooltip.not_activated"
        output.accept(Component.translatable(key, name))
    }

    override fun useOn(context: UseOnContext): InteractionResult {
        val player = context.player as? ServerPlayer ?: return InteractionResult.PASS
        return withReflectedHand(player, context.hand, context.itemInHand) {
            it.useOn(UseOnContext(player, context.hand,
                net.minecraft.world.phys.BlockHitResult(context.clickLocation, context.clickedFace, context.clickedPos, context.isInside)))
        }
    }

    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult {
        if (player !is ServerPlayer) return InteractionResult.PASS
        val mirror = player.getItemInHand(hand)
        var started = false
        val result = withReflectedHand(player, hand, mirror) { reflected ->
            if (player.cooldowns.isOnCooldown(reflected)) {
                InteractionResult.PASS
            } else {
                val alreadyUsing = player.isUsingItem
                val outcome = reflected.use(level, player, hand)
                started = !alreadyUsing && player.isUsingItem && player.usedItemHand == hand && player.useItem === reflected
                outcome
            }
        }
        if (started) HandMirrorUse.start(player, hand, mirror)
        return result
    }

    override fun interactLivingEntity(stack: ItemStack, player: Player, target: LivingEntity, hand: InteractionHand): InteractionResult {
        if (player !is ServerPlayer) return InteractionResult.PASS
        return withReflectedHand(player, hand, stack) { it.interactLivingEntity(player, target, hand) }
    }

    private fun withReflectedHand(
        player: ServerPlayer, hand: InteractionHand, mirror: ItemStack, use: (ItemStack) -> InteractionResult,
    ): InteractionResult {
        val result = runWithReflectedHand(player, hand, mirror, { InteractionResult.PASS },
            { (it as? InteractionResult.Success)?.heldItemTransformedTo() }, use)
        return if (result is InteractionResult.Success && result.heldItemTransformedTo() != null) result.withoutItem() else result
    }

    private fun <T> runWithReflectedHand(
        player: ServerPlayer, hand: InteractionHand, mirror: ItemStack, unavailable: () -> T,
        transformed: (T) -> ItemStack?, use: (ItemStack) -> T,
    ): T {
        if (player.getItemInHand(hand) !== mirror) return unavailable()
        val target = reflectedEntity(mirror, player) ?: return unavailable()
        val before = target.item.copy()
        val reflected = before.copy()
        player.setItemInHand(hand, reflected)
        try {
            val result = use(reflected)
            val remainder = transformed(result) ?: player.getItemInHand(hand)
            if (!ItemStack.matches(before, remainder)) storeReflection(target, before, remainder)
            return result
        } finally {
            player.setItemInHand(hand, mirror)
        }
    }

    data class Link(val dimension: ResourceKey<Level>, val entity: UUID) {
        companion object {
            val CODEC = RecordCodecBuilder.create<Link> { instance ->
                instance.group(Level.RESOURCE_KEY_CODEC.fieldOf("dimension").forGetter(Link::dimension),
                    UUIDUtil.CODEC.fieldOf("entity").forGetter(Link::entity)).apply(instance, ::Link)
            }
            val STREAM: StreamCodec<RegistryFriendlyByteBuf, Link> = StreamCodec.composite(
                ResourceKey.streamCodec(Registries.DIMENSION), Link::dimension, UUIDUtil.STREAM_CODEC, Link::entity, ::Link,
            )
        }
    }

    companion object {
        private val components = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, HexGloop.ID)
        private val link = components.register("hand_mirror_link", Supplier {
            DataComponentType.builder<Link>().persistent(Link.CODEC).networkSynchronized(Link.STREAM).build()
        })
        private val reflectedName = components.register("hand_mirror_name", Supplier {
            DataComponentType.builder<Component>().persistent(ComponentSerialization.CODEC)
                .networkSynchronized(ComponentSerialization.STREAM_CODEC).build()
        })
        private val active = components.register("hand_mirror_active", Supplier {
            DataComponentType.builder<Boolean>().networkSynchronized(net.minecraft.network.codec.ByteBufCodecs.BOOL).build()
        })
        private val blocked = TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(HexGloop.ID, "no_passthrough"))

        @JvmStatic fun register(bus: IEventBus) = components.register(bus)

        @JvmStatic
        fun <T> useMainHandTool(player: ServerPlayer, vanilla: Supplier<T>): T {
            val held = player.mainHandItem
            val mirror = held.item as? HandMirror ?: return vanilla.get()
            return mirror.runWithReflectedHand(player, InteractionHand.MAIN_HAND, held, vanilla::get, { null }) { vanilla.get() }
        }

        internal fun binding(stack: ItemStack): Link? {
            stack.get(link.get())?.let { return it }
            val legacy = stack.get(DataComponents.CUSTOM_DATA)?.copyTag() ?: return null
            val entity = legacy.read("item_in_mirror_uuid", UUIDUtil.CODEC).orElse(null) ?: return null
            val id = Identifier.tryParse(legacy.getStringOr("item_dimension", "")) ?: return null
            return Link(ResourceKey.create(Registries.DIMENSION, id), entity)
        }

        internal fun reflectedEntity(mirror: ItemStack, player: ServerPlayer): ItemEntity? {
            if (mirror.item !is HandMirror || player.isSpectator) return null
            val location = binding(mirror) ?: return null
            val level = player.level().server.getLevel(location.dimension) ?: return null
            val target = level.getEntity(location.entity) as? ItemEntity ?: return null
            if (!valid(target) || (target.target != null && target.target != player.uuid) ||
                !level.mayInteract(player, target.blockPosition())) return null
            return target
        }

        internal fun storeReflection(target: ItemEntity, expected: ItemStack, replacement: ItemStack): Boolean {
            if (!target.isAlive || !ItemStack.matches(expected, target.item)) return false
            target.item = replacement.copy()
            return true
        }

        private fun writableTarget(iota: Iota): ItemEntity? {
            val entity = iota as? EntityIota ?: return null
            val server: MinecraftServer = ServerLifecycleHooks.getCurrentServer() ?: return null
            if (!server.isSameThread) return null
            for (level in server.allLevels) {
                val target = entity.getEntity(level) as? ItemEntity ?: continue
                if (valid(target)) return target
            }
            return null
        }

        private fun valid(target: ItemEntity): Boolean =
            target.isAlive && !target.item.isEmpty && target.item.item !is HandMirror && !target.item.`is`(blocked)
    }
}
