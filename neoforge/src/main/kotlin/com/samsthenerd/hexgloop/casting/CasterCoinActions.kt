package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.HexRegistries
import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.ParenthesizedOperationResult
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.getEntity
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.mishaps.MishapBadEntity
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.common.lib.HexDataComponents
import at.petrak.hexcasting.forge.cap.HexCapabilities
import com.samsthenerd.hexgloop.HexGloop
import com.samsthenerd.hexgloop.items.CasterCoin
import net.minecraft.nbt.StringTag
import net.minecraft.server.level.ServerPlayer
import net.minecraft.util.Prediction
import net.minecraft.world.Containers
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.neoforge.registries.DeferredRegister

object CasterCoinActions {
    private val actions = DeferredRegister.create(HexRegistries.ACTION, HexGloop.ID)

    init {
        register("get_item_bound_caster", "qaqqaqqqqq", dropped = false, compare = false)
        register("compare_item_bound_caster", "qaqqaqqqqqead", dropped = false, compare = true)
        register("cooler_get_item_bound_caster", "qaqqwawqwqwqwqwqw", dropped = true, compare = false)
        register("cooler_compare_item_bound_caster", "qaqqwawqwqwqwqwqwead", dropped = true, compare = true)
    }

    private fun register(id: String, angles: String, dropped: Boolean, compare: Boolean) {
        actions.register(id) { -> ActionRegistryEntry(HexPattern.fromAngleString(angles, HexDir.NORTH_EAST), Query(dropped, compare)) }
    }

    @JvmStatic fun register(bus: IEventBus) = actions.register(bus)

    private class Query(private val dropped: Boolean, private val compare: Boolean) : ConstMediaAction {
        override val argc = (if (dropped) 1 else 0) + if (compare) 1 else 0

        override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
            var comparison: Entity? = null
            val stack = if (dropped) {
                val first = args.getEntity(env.world, 0, argc)
                val second = if (compare) args.getEntity(env.world, 1, argc) else null
                val target = if (first is ItemEntity) first else second as? ItemEntity
                    ?: throw MishapBadEntity.of(first, "caster_bound")
                comparison = if (target === first) second else first
                env.assertEntityInRange(target)
                target.item.takeIf(::isCoin) ?: throw MishapBadEntity.of(target, "caster_bound")
            } else {
                if (compare) comparison = args.getEntity(env.world, 0, argc)
                env.getHeldItemToOperateOn(::isCoin)?.stack()
                    ?: throw MishapBadOffhandItem.of(ItemStack.EMPTY, "caster_bound")
            }

            val writer = CasterCoin.writer(stack)
            return if (compare) listOf(BooleanIota(writer != null && writer.id == comparison?.uuid))
            else listOf(if (writer != null && ModList.get().isLoaded("moreiotas"))
                providerIota("moreiotas:string", StringTag.valueOf(writer.name)) else NullIota())
        }
    }

    private fun isCoin(stack: ItemStack) = stack.`is`(HexGloop.CASTERS_COIN.get())

    private fun selectedRead(env: CastingEnvironment): CastingEnvironment.HeldItemInfo? =
        env.getHeldItemToOperateOn { stack ->
            val holder = stack.getCapability(HexCapabilities.Item.IOTA)
            holder != null && (holder.readIota() != null || holder.emptyIota() != null)
        }?.takeIf { isCoin(it.stack()) && it.stack().has(HexDataComponents.IOTA_HOLDER_IOTA.get()) }

    private fun readHeldEffect(env: CastingEnvironment): OperatorSideEffect? {
        val selected = selectedRead(env) ?: return null
        val stack = selected.stack()
        val count = stack.count
        val blank = ItemStack(HexGloop.CASTERS_COIN.get())
        return effect { cast ->
            val replacement = if (count == 1) blank else stack.copyWithCount(count - 1)
            if (cast.replaceItem({ it === stack && it.count == count }, replacement, selected.hand()) && count > 1) {
                val player = cast.castingEntity as? ServerPlayer
                if (player != null) player.inventory.placeItemBackInInventory(blank, Prediction.SERVER_ONLY)
                else dropBlank(cast, cast.mishapSprayPos().x, cast.mishapSprayPos().y, cast.mishapSprayPos().z)
            }
        }
    }

    private fun readEntityEffect(env: CastingEnvironment, image: CastingImage): OperatorSideEffect? {
        val target = entityTarget(listOf(image.stack.last()).getEntity(env.world, 0, 1)) ?: return null
        val stack = target.current()
        if (!isCoin(stack) || !stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get())) return null
        val count = stack.count
        return effect { cast ->
            if (!target.entity.isAlive || target.current() !== stack || stack.count != count) return@effect
            if (count == 1) target.replace(ItemStack(HexGloop.CASTERS_COIN.get()))
            else {
                target.replace(stack.copyWithCount(count - 1))
                dropBlank(cast, target.entity.x, target.entity.y, target.entity.z)
            }
        }
    }

    @JvmStatic fun settleRead(env: CastingEnvironment, image: CastingImage, result: OperationResult, entity: Boolean): OperationResult {
        val consume = (if (entity) readEntityEffect(env, image) else readHeldEffect(env)) ?: return result
        return result.copy(sideEffects = result.sideEffects + consume)
    }

    @JvmStatic fun settleParenthesizedRead(env: CastingEnvironment, result: ParenthesizedOperationResult): ParenthesizedOperationResult {
        val consume = readHeldEffect(env) ?: return result
        return result.copy(sideEffects = result.sideEffects + consume)
    }

    private fun effect(consume: (CastingEnvironment) -> Unit) =
        OperatorSideEffect.AttemptSpell(object : RenderedSpell {
            override fun cast(env: CastingEnvironment) = consume(env)
        }, false, false)

    private fun dropBlank(env: CastingEnvironment, x: Double, y: Double, z: Double) =
        Containers.dropItemStack(env.world, x, y, z, ItemStack(HexGloop.CASTERS_COIN.get()))

    @JvmStatic fun settleWrite(args: List<Iota>, env: CastingEnvironment, result: SpellAction.Result, entity: Boolean): SpellAction.Result {
        val datum = args.last()
        val bind: (CastingEnvironment) -> Unit
        if (entity) {
            val target = entityTarget(args.getEntity(env.world, 0, 2)) ?: return result
            if (!isCoin(target.current())) return result
            bind = { cast ->
                val written = target.current()
                if (target.entity.isAlive && isCoin(written) && written.get(HexDataComponents.IOTA_HOLDER_IOTA.get()) === datum) {
                    CasterCoin.bind(written, cast.castingEntity as? ServerPlayer)
                    target.replace(written.copy())
                }
            }
        } else {
            val selected = env.getHeldItemToOperateOn {
                it.getCapability(HexCapabilities.Item.IOTA)?.writeIota(datum, true) == true
            } ?: return result
            val stack = selected.stack()
            if (!isCoin(stack)) return result
            bind = { cast ->
                if (stack.get(HexDataComponents.IOTA_HOLDER_IOTA.get()) === datum &&
                    cast.getHeldItemToOperateOn { it === stack } != null) {
                    CasterCoin.bind(stack, cast.castingEntity as? ServerPlayer)
                }
            }
        }
        val original = result.effect
        return result.copy(effect = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                original.cast(env)
                bind(env)
            }

            override fun cast(env: CastingEnvironment, image: CastingImage): CastingImage? {
                val updated = original.cast(env, image)
                bind(env)
                return updated
            }
        })
    }

    private class EntityTarget(val entity: Entity, val current: () -> ItemStack, val replace: (ItemStack) -> Unit)

    private fun entityTarget(entity: Entity): EntityTarget? = when (entity) {
        is ItemEntity -> EntityTarget(entity, entity::getItem, entity::setItem)
        is ItemFrame -> EntityTarget(entity, entity::getItem, entity::setItem)
        else -> null
    }
}
