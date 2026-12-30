package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.casting.mishaps.MishapOthersName
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import at.petrak.hexcasting.common.lib.hex.HexImageComponents
import com.samsthenerd.hexgloop.items.Gloopifact
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack

class GloopifactRead(private val check: Boolean) : ConstMediaAction {
    override val argc = 0

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val source = env.gloopifact()
        val datum = source.item.readIota(source.stack)
        if (check) return listOf(BooleanIota(datum != null))
        return listOf(datum ?: throw MishapBadOffhandItem.of(source.stack, "iota.read"))
    }
}

class GloopifactWrite(private val check: Boolean) : Action {
    override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
        val source = env.gloopifact()
        val stack = image.stack
        if (stack.isEmpty()) throw MishapNotEnoughArgs(1, 0)
        val datum = stack.last()
        val valid = source.item.canWrite(source.stack, datum)
        val trueName = MishapOthersName.getTrueNameMishapFromDatum(env.world, datum, source.player)
        val remaining = stack.init()
        if (check) {
            val updated = image.withUsedOp().copy(stack = remaining.appended(BooleanIota(valid && trueName == null)))
            return OperationResult(updated, emptyList(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
        }
        if (!valid) throw MishapBadOffhandItem.of(source.stack, "iota.write")
        if (trueName != null) throw trueName
        val write = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                if (source.player.getItemInHand(env.castingHand) === source.stack)
                    source.item.writeDatum(source.stack, datum)
            }
        }
        val updated = image.withUsedOp().copy(stack = remaining)
        return OperationResult(updated, listOf(OperatorSideEffect.AttemptSpell(write, false, false)),
            continuation, HexEvalSounds.NORMAL_EXECUTE.get())
    }
}

class Gloopimind(private val upload: Boolean) : Action {
    override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
        val source = env.gloopifact()
        val ravenmind = HexImageComponents.RAVENMIND.get()
        val api = HexAPI.instance()
        val staff = api.getStaffcastVM(source.player, env.otherHand).image
        val datum = (if (upload) image else staff).getComponent(ravenmind)
        if (datum != null) MishapOthersName.getTrueNameMishapFromDatum(env.world, datum, source.player)?.let { throw it }
        if (!upload) {
            val updated = if (datum == null) image.withoutComponent(ravenmind) else image.withComponent(ravenmind, datum)
            return OperationResult(updated.withUsedOp(), emptyList(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
        }

        val write = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                val current = api.getStaffcastVM(source.player, env.otherHand).image
                val updated = if (datum == null) current.withoutComponent(ravenmind) else current.withComponent(ravenmind, datum)
                api.setStaffcastImage(source.player, updated)
            }
        }
        return OperationResult(image.withUsedOp(), listOf(OperatorSideEffect.AttemptSpell(write, false, false)),
            continuation, HexEvalSounds.NORMAL_EXECUTE.get())
    }
}

private data class GloopifactSource(val player: ServerPlayer, val stack: ItemStack, val item: Gloopifact)

private fun CastingEnvironment.gloopifact(): GloopifactSource {
    if (javaClass != PackagedItemCastEnv::class.java) throw MishapBadCaster()
    val player = castingEntity as? ServerPlayer ?: throw MishapBadCaster()
    val stack = player.getItemInHand(castingHand)
    val item = stack.item as? Gloopifact ?: throw MishapBadCaster()
    if (!item.hasHex(stack)) throw MishapBadCaster()
    return GloopifactSource(player, stack, item)
}
