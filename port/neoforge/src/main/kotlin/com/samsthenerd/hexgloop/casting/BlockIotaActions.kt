package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.asActionResult
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getBlockPos
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadBlock
import com.samsthenerd.hexgloop.misc.BlockIotas
import net.minecraft.world.phys.Vec3

class ReadBlockIota(private val probe: Boolean) : ConstMediaAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val pos = args.getBlockPos(0, argc)
        env.assertVecInRange(Vec3.atCenterOf(pos))
        val datum = env.world.getCapability(BlockIotas.IOTA, pos, null)?.readIota()
        if (probe) return (datum != null).asActionResult
        return listOf(datum ?: throw MishapBadBlock.of(pos, "iota.read"))
    }
}

class WriteBlockIota(private val probe: Boolean) : ConstMediaAction {
    override val argc = 2

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val pos = args.getBlockPos(0, argc)
        env.assertVecInRange(Vec3.atCenterOf(pos))
        val holder = env.world.getCapability(BlockIotas.IOTA, pos, null)
        val datum = args[1]
        val permitted = env.canEditBlockAt(pos)
        if (probe) return (permitted && holder?.writeIota(datum, true) == true).asActionResult
        if (!permitted || holder?.writeIota(datum, false) != true) throw MishapBadBlock.of(pos, "iota.write")
        return emptyList()
    }
}
