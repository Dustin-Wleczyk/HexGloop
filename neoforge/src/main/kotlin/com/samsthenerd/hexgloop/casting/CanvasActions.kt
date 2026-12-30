package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.getDoubleBetween
import at.petrak.hexcasting.api.casting.getIntBetween
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.world.item.MapItem
import net.minecraft.world.level.material.MapColor
import net.minecraft.world.phys.Vec3

object ReadMapColor : Action {
    override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
        val stack = image.stack
        val argc = if (stack.lastOrNull() is DoubleIota) 2 else 1
        if (stack.size < argc) throw MishapNotEnoughArgs(argc, stack.size)
        val args = stack.takeRight(argc)
        val pos = args.getBlockPos(0, argc)
        val brightness = if (argc == 2) MapColor.Brightness.byId(args.getDoubleBetween(1, 0.0, 3.0, argc).toInt())
            else MapColor.Brightness.NORMAL
        env.assertVecInRange(Vec3.atCenterOf(pos))
        val color = env.world.getBlockState(pos).getMapColor(env.world, pos).calculateARGBColor(brightness)
        val result = stack.dropRight(argc).appended(Vec3Iota(rgb(color)))
        return OperationResult(image.withUsedOp().copy(stack = result), emptyList(), continuation, HexEvalSounds.NORMAL_EXECUTE.get())
    }
}

object PaintCanvas : Action {
    private val palette = (0..255).map { rgb(MapColor.getColorFromPackedId(it)) }

    override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
        val stack = image.stack
        val argc = if (stack.lastOrNull() is DoubleIota) 4 else 3
        if (stack.size < argc) throw MishapNotEnoughArgs(argc, stack.size)
        val args = stack.takeRight(argc)
        val brush = if (argc == 4) args.getIntBetween(3, 1, MapItem.IMAGE_WIDTH, argc) else 1
        val x = if (args[0] is NullIota) null else args.getIntBetween(0, 0, MapItem.IMAGE_WIDTH - 1, argc)
        val y = if (args[1] is NullIota) null else args.getIntBetween(1, 0, MapItem.IMAGE_HEIGHT - 1, argc)
        val color = if (args[2] is NullIota) MapColor.NONE.getPackedId(MapColor.Brightness.NORMAL) else {
            val vector = args.getVec3(2, argc)
            val target = Vec3(vector.x.toInt().toDouble(), vector.y.toInt().toDouble(), vector.z.toInt().toDouble())
            palette.indices.minBy { palette[it].distanceToSqr(target) }.toByte()
        }
        val held = env.getHeldItemToOperateOn { it.`is`(HexGloop.SLATE_CANVAS.get()) }
            ?: throw MishapBadOffhandItem.of(null, "slate_canvas")
        val canvas = HexGloop.SLATE_CANVAS.get()
        val effect = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                val stack = held.stack()
                val newCanvas = MapItem.getSavedData(stack, env.world) == null
                val replacement = if (newCanvas) stack.copy() else stack
                val map = canvas.getOrCreateCanvas(replacement, env.world)
                for (row in brushRange(y, brush, MapItem.IMAGE_HEIGHT)) {
                    for (column in brushRange(x, brush, MapItem.IMAGE_WIDTH)) {
                        map.updateColor(column, row, color)
                    }
                }
                if (newCanvas) env.replaceItem({ it === stack }, replacement, held.hand())
            }
        }
        val result = image.withUsedOp().copy(stack = stack.dropRight(argc))
        return OperationResult(result, listOf(OperatorSideEffect.AttemptSpell(effect, false, false)),
            continuation, HexEvalSounds.NORMAL_EXECUTE.get())
    }

    private fun brushRange(center: Int?, size: Int, limit: Int): IntRange {
        if (center == null) return 0 until limit
        val start = center - (size - 1) / 2
        return start.coerceAtLeast(0) until (start + size).coerceAtMost(limit)
    }
}

private fun rgb(color: Int) = Vec3((color ushr 16 and 255).toDouble(), (color ushr 8 and 255).toDouble(), (color and 255).toDouble())
