package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.mishaps.Mishap
import at.petrak.hexcasting.api.casting.mishaps.MishapEntityNotFound
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.world.item.DyeColor
import net.minecraft.world.level.Level

class EntityInDimension(private val dimension: ResourceKey<Level>) : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val reference = args[0] as? EntityIota ?: throw MishapInvalidIota.of(args[0], 0, "entity")
        val entity = reference.getEntity(env.world)
            ?: env.world.server.allLevels.firstNotNullOfOrNull { reference.getEntity(it) }
            ?: throw MishapEntityNotFound.of(reference)
        return (entity.level().dimension() == dimension).asActionResult
    }
}

object CheckAmbit : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> =
        when (val value = args[0]) {
            is Vec3Iota -> env.isVecInRange(value.vec3)
            is EntityIota -> value.getEntity(env.world)?.let(env::isEntityInRange) ?: false
            else -> throw MishapInvalidIota.of(value, 0, "entity_or_vector")
        }.asActionResult
}

object NoOp : ConstMediaAction {
    override val argc = 0
    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> = emptyList()
}

object AssertTrue : Action {
    override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
        val stack = image.stack
        val top = stack.lastOrNull() ?: throw MishapNotEnoughArgs(1, 0)
        val operands = if (top is BooleanIota) 1 else 2
        if (stack.size < operands) throw MishapNotEnoughArgs(operands, stack.size)
        val test = stack[stack.size - operands]
        val expected = test as? BooleanIota ?: throw MishapInvalidIota.of(test, operands - 1, "boolean")
        if (!expected.bool) throw AssertionFailed(if (operands == 2) top.display() else null)
        return OperationResult(image.withUsedOp().copy(stack = stack.dropRight(operands)), emptyList(),
            continuation, HexEvalSounds.NORMAL_EXECUTE.get())
    }

    private class AssertionFailed(val label: Component?) : Mishap() {
        override fun accentColor(env: CastingEnvironment, errorCtx: Context) = dyeColor(DyeColor.BROWN)

        override fun execute(env: CastingEnvironment, errorCtx: Context, stack: TreeList<Iota>) = stack

        override fun errorMessage(env: CastingEnvironment, errorCtx: Context): Component =
            if (label == null) error("assertion", actionName(errorCtx.name))
            else error("assertion.labeled", actionName(errorCtx.name), label)
    }
}
