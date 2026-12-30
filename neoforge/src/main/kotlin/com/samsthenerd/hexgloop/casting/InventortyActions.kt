package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getInt
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import com.samsthenerd.hexgloop.items.InventortyCastEnv
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.network.chat.Component
import net.minecraft.world.CompoundContainer
import net.minecraft.world.MenuProvider
import net.minecraft.world.Nameable
import net.minecraft.world.SimpleContainer
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.entity.player.Player
import net.minecraft.world.inventory.CraftingContainer
import net.minecraft.world.inventory.MerchantContainer
import net.minecraft.world.inventory.PlayerEnderChestContainer
import net.minecraft.world.inventory.ResultContainer
import net.minecraft.world.inventory.Slot
import net.minecraft.world.item.ItemStack
import kotlin.math.floor

class InventortySlotCount(private val maximum: Boolean) : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val context = env.inventoryCast()
        val slot = context.endpoint(args[0], 0)
        val count = if (maximum) slot.limit(slot.item()) else slot.item().count
        return listOf(DoubleIota(count.toDouble()))
    }
}

object InventortyInventorySizes : ConstMediaAction {
    override val argc = 0

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> =
        listOf(ListIota(env.inventoryCast().sections.map { DoubleIota(it.size.toDouble()) }))
}

object InventortySlotType : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val stack = env.inventoryCast().endpoint(args[0], 0).item()
        if (stack.isEmpty) return listOf(NullIota())
        val payload = CompoundTag()
        payload.putString("item", BuiltInRegistries.ITEM.getKey(stack.item).toString())
        return listOf(providerIota("moreiotas:item_type", payload))
    }
}

object InventortyInventoryNames : ConstMediaAction {
    override val argc = 0

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val context = env.inventoryCast()
        val names = context.sections.mapIndexed { index, slots ->
            val name = if (index == 0) Component.translatable("container.inventory").string
            else containerName(slots.first())
            providerIota("moreiotas:string", StringTag.valueOf(name))
        }
        return listOf(ListIota(names))
    }

    private fun containerName(slot: Slot): String {
        val container = slot.container
        return when (container) {
            is Nameable -> container.displayName.string
            is MenuProvider -> container.displayName.string
            is PlayerEnderChestContainer -> Component.translatable("container.enderchest").string
            is CraftingContainer -> Component.translatable("container.crafting").string
            is MerchantContainer -> Component.translatable("merchant.trades").string
            is CompoundContainer -> Component.translatable("container.chestDouble").string
            is ResultContainer -> Component.translatable("hexgloop.container.result").string
            is SimpleContainer -> Component.translatable("hexgloop.container.simple").string
            else -> container.javaClass.simpleName
        }
    }
}

// These public iota payloads are decoded by the optional provider's registered codec.
internal fun providerIota(type: String, value: Tag): Iota {
    val encoded = CompoundTag()
    encoded.putString("type", type)
    encoded.put("value", value)
    return IotaType.TYPED_CODEC.parse(NbtOps.INSTANCE, encoded).result().orElseGet(::NullIota)
}

object InventortyTransfer : ConstMediaAction {
    override val argc = 3

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val context = env.inventoryCast()
        val source = context.endpoint(args[0], 2)
        val item = source.item()
        val requested = args.getInt(2, argc).coerceAtLeast(0)
        val amount = minOf(requested, item.count)
        val target = args[1]
        if (item === context.carrier || amount == 0) return balance(source)

        if (target is NullIota) {
            val part = source.take(amount, context.owner)
            if (part.isEmpty) return balance(source)
            val owner = context.owner
            val drop = ItemEntity(env.world, owner.x, owner.y, owner.z, part, 0.0, 0.0, 0.0)
            if (env.world.addFreshEntity(drop)) return balance(source) + EntityIota(drop)
            returnPart(source, part, owner)
            return balance(source)
        }

        val selector = slotNumber(target)
        val destination = if (selector != null && selector <= -1000 && selector % 1000 == 0) {
            val group = -(selector / 1000) - 1
            val slots = context.sections.getOrNull(group) ?: throw MishapInvalidIota.of(target, 1, "kittygrabbable")
            slots.asSequence().filter(Slot::isActive).map(::MenuSlot)
                .firstOrNull { it != source && it.room(item) > 0 } ?: return balance(source)
        } else context.endpoint(target, 1)
        if (destination == source) return balance(source)

        val move = minOf(amount, destination.room(item))
        if (move <= 0) return balance(source)
        val taken = source.take(move, context.owner)
        if (!taken.isEmpty) returnPart(source, destination.put(taken), context.owner)
        return balance(source)
    }

    private fun balance(source: Endpoint): List<Iota> = listOf(DoubleIota(source.item().count.toDouble()))

    private fun returnPart(source: Endpoint, remainder: ItemStack, player: Player) {
        if (remainder.isEmpty) return
        val left = source.put(remainder)
        if (!left.isEmpty) player.inventory.placeItemBackInInventory(left, net.minecraft.util.Prediction.SERVER_ONLY)
    }
}

private fun CastingEnvironment.inventoryCast(): InventortyCastEnv =
    (this as? InventortyCastEnv)?.takeIf { it.isCurrent() } ?: throw MishapBadCaster()

private fun slotNumber(iota: Iota): Int? {
    val index = (iota as? DoubleIota)?.double ?: return null
    return if (index.isFinite() && index >= Int.MIN_VALUE && index <= Int.MAX_VALUE) floor(index).toInt() else null
}

private fun InventortyCastEnv.endpoint(iota: Iota, stackIndex: Int): Endpoint {
    val index = slotNumber(iota)
    if (index == -2) return StoredStack(menu, menu::getCarried, menu::setCarried)
    if (index != null && index >= 0) {
        val slot = sections.getOrNull(index / 1000)?.getOrNull(index % 1000)
        if (slot?.isActive == true) return MenuSlot(slot)
    }
    val drop = (iota as? EntityIota)?.getEntity(world) as? ItemEntity
    if (drop != null && drop.isAlive && drop.distanceToSqr(owner) < 16.0 &&
        (drop.target == null || drop.target == owner.uuid)) {
        return StoredStack(drop, drop::getItem, drop::setItem)
    }
    throw MishapInvalidIota.of(iota, stackIndex, "kittygrabbable")
}

private sealed interface Endpoint {
    fun item(): ItemStack
    fun limit(stack: ItemStack): Int
    fun take(count: Int, player: Player): ItemStack
    fun put(stack: ItemStack): ItemStack
    fun accepts(stack: ItemStack) = true

    fun room(stack: ItemStack): Int {
        val current = item()
        if (!accepts(stack) || !current.isEmpty && !ItemStack.isSameItemSameComponents(stack, current)) return 0
        return (limit(stack) - current.count).coerceAtLeast(0)
    }
}

private data class MenuSlot(private val slot: Slot) : Endpoint {
    override fun item(): ItemStack = slot.item
    override fun limit(stack: ItemStack): Int =
        if (stack.isEmpty) slot.maxStackSize else slot.getMaxStackSize(stack)
    override fun accepts(stack: ItemStack): Boolean = slot.mayPlace(stack)
    override fun take(count: Int, player: Player): ItemStack = slot.safeTake(count, count, player)
    override fun put(stack: ItemStack): ItemStack = slot.safeInsert(stack)
}

private class StoredStack(private val key: Any, private val get: () -> ItemStack, private val set: (ItemStack) -> Unit) : Endpoint {
    override fun item() = get()
    override fun limit(stack: ItemStack): Int = if (stack.isEmpty) 64 else stack.maxStackSize

    override fun take(count: Int, player: Player): ItemStack {
        val available = item().copy()
        val taken = available.split(count)
        set(available)
        return taken
    }

    override fun put(stack: ItemStack): ItemStack {
        val amount = minOf(stack.count, room(stack))
        if (amount == 0) return stack
        val current = item()
        set(stack.copyWithCount(current.count + amount))
        stack.shrink(amount)
        return stack
    }

    override fun equals(other: Any?) = other is StoredStack && other.key === key
    override fun hashCode() = System.identityHashCode(key)
}
