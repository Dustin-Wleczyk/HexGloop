package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.HexRegistries
import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.casting.mishaps.MishapOthersName
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.DyeColor
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.neoforge.registries.DeferredRegister

object FocalJewelry {
    private val actions = DeferredRegister.create(HexRegistries.ACTION, HexGloop.ID)

    private enum class Target(val slot: String) {
        PENDANT("necklace"), RING("ring"), LEFT("ring"), RIGHT("ring")
    }

    init {
        registerPair(Target.PENDANT, "pendant", "waaqqqqqe", "wadeeeeeq",
            HexDir.SOUTH_EAST, "waaqqqqqee", "wadeeeeeqe")
        registerPair(Target.RING, "ring", "aqqqqqeawqwqwqwqwqw", "deeeeeqdwewewewewew",
            HexDir.EAST, "aqqqqqeawqwqwqwqwqwe", "deeeeeqdwewewewewewq")
        registerPair(Target.LEFT, "left_ring", "aqqweeeeewqq", "deewqqqqqwee", HexDir.EAST)
        registerPair(Target.RIGHT, "right_ring", "aqqqqqweeeee", "deeeeewqqqqq", HexDir.EAST)
    }

    private fun registerPair(target: Target, name: String, read: String, write: String, direction: HexDir,
                             checkRead: String? = null, checkWrite: String? = null) {
        actions.register("read_$name") { -> ActionRegistryEntry(HexPattern.fromAngleString(read, direction), Read(target, false)) }
        actions.register("write_$name") { -> ActionRegistryEntry(HexPattern.fromAngleString(write, direction), Write(target, false)) }
        if (checkRead != null)
            actions.register("check_read_$name") { -> ActionRegistryEntry(HexPattern.fromAngleString(checkRead, direction), Read(target, true)) }
        if (checkWrite != null)
            actions.register("check_write_$name") { -> ActionRegistryEntry(HexPattern.fromAngleString(checkWrite, direction), Write(target, true)) }
    }

    @JvmStatic fun register(bus: IEventBus) = actions.register(bus)

    @JvmStatic fun hasWornPendant(env: CastingEnvironment): Boolean =
        find(env.castingEntity as? ServerPlayer, env, Target.PENDANT) != null

    private fun find(player: ServerPlayer?, env: CastingEnvironment, target: Target): WornFocus? {
        if (player == null || !ModList.get().isLoaded("curios")) return null
        return when (target) {
            Target.PENDANT -> FocalJewelryCurios.findPendant(player)
            Target.LEFT -> FocalJewelryCurios.findRing(player, leftFirst = true)
            Target.RIGHT -> FocalJewelryCurios.findRing(player, leftFirst = false)
            Target.RING -> FocalJewelryCurios.findRing(player, leftFirst = env.castingHand == InteractionHand.MAIN_HAND)
        }
    }

    private class Read(private val target: Target, private val check: Boolean) : ConstMediaAction {
        override val argc = 0
        override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
            val worn = find(env.castingEntity as? ServerPlayer, env, target)
            val datum = worn?.let { HexAPI.instance().findIotaHolder(it.stack)?.readIota() }
            if (check) return listOf(BooleanIota(datum != null))
            return listOf(datum ?: throw FocusMishap(target.slot, "iota.read"))
        }
    }

    private class Write(private val target: Target, private val check: Boolean) : Action {
        override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
            if (image.stack.isEmpty()) throw MishapNotEnoughArgs(1, 0)
            val datum = image.stack.last()
            val player = env.castingEntity as? ServerPlayer
            val worn = find(player, env, target)
            val valid = worn != null && HexAPI.instance().findIotaHolder(worn.stack)?.writeIota(datum, true) == true
            val trueName = player?.let { MishapOthersName.getTrueNameMishapFromDatum(env.world, datum, it) }
            val sound = HexEvalSounds.NORMAL_EXECUTE.get()
            if (check) {
                val stack = image.stack.appended(BooleanIota(valid && trueName == null))
                return OperationResult(image.withUsedOp().copy(stack = stack), emptyList(), continuation, sound)
            }
            if (worn == null || !valid) throw FocusMishap(target.slot, "iota.write")
            if (trueName != null) throw trueName
            val write = object : RenderedSpell {
                override fun cast(env: CastingEnvironment) = worn.write(datum)
            }
            return OperationResult(image.withUsedOp().copy(stack = image.stack.init()),
                listOf(OperatorSideEffect.AttemptSpell(write, false, false)), continuation, sound)
        }
    }

    private class FocusMishap(private val slot: String, private val action: String) : Mishap() {
        override fun accentColor(env: CastingEnvironment, errorCtx: Context) = dyeColor(DyeColor.BROWN)
        override fun errorMessage(env: CastingEnvironment, errorCtx: Context): Component =
            Component.translatable("mishap.hexgloop.focal_jewelry",
                Component.translatable("hexgloop.slotname.$slot"), Component.translatable("hexcasting.mishap.bad_item.$action"))
        override fun execute(env: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>) = stack
    }
}

internal class WornFocus(val stack: ItemStack, private val current: () -> ItemStack,
                         private val replace: (ItemStack) -> Unit) {
    fun write(datum: Iota) {
        if (current() !== stack) return
        val result = stack.copy()
        if (HexAPI.instance().findIotaHolder(result)?.writeIota(datum, false) == true) replace(result)
    }
}
