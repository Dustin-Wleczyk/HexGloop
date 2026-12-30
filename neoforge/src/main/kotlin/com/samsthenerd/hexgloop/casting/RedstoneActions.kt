package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.getInt
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadBlock
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.forge.casting.SpellPermissions
import com.samsthenerd.hexgloop.HexGloop
import com.samsthenerd.hexgloop.blockentities.ConjuredRedstoneEntity
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.context.DirectionalPlaceContext
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.state.properties.BlockStateProperties
import net.minecraft.world.phys.Vec3

class ReadRedstone(private val comparator: Boolean) : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val pos = args.getBlockPos(0, argc)
        env.assertVecInRange(Vec3.atCenterOf(pos))
        val state = env.world.getBlockState(pos)
        val strength = if (comparator && state.hasAnalogOutputSignal())
            Direction.entries.maxOf { state.getAnalogOutputSignal(env.world, pos, it) }
        else env.world.getBestNeighborSignal(pos)
        return strength.toDouble().asActionResult
    }
}

object ConjureRedstone : SpellAction {
    override val argc = 2

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val pos = args.getBlockPos(0, argc)
        val strength = args.getInt(1, argc).coerceIn(0, 15)
        env.assertPosInRangeForEditing(pos)
        if (!canReplace(env, pos)) throw MishapBadBlock.of(pos, "replaceable")
        val effect = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                val stack = ItemStack(HexGloop.CONJURED_REDSTONE_ITEM.get())
                if (!env.canEditBlockAt(pos) || !canReplace(env, pos) ||
                    !SpellPermissions.isPlacingAllowed(env.world, pos, stack, env.castingEntity as? ServerPlayer)) return
                val state = HexGloop.CONJURED_REDSTONE.get().defaultBlockState()
                    .setValue(BlockStateProperties.POWER, strength)
                if (env.world.setBlock(pos, state, Block.UPDATE_ALL)) {
                    (env.world.getBlockEntity(pos) as? ConjuredRedstoneEntity)?.setPigment(env.pigment)
                }
            }
        }
        return SpellAction.Result(effect, MediaConstants.DUST_UNIT, listOf(ParticleSpray.cloud(Vec3.atCenterOf(pos), 1.0, 1)))
    }

    private fun canReplace(env: CastingEnvironment, pos: BlockPos) = env.world.getBlockState(pos)
        .canBeReplaced(DirectionalPlaceContext(env.world, pos, Direction.DOWN, ItemStack.EMPTY, Direction.UP))
}
