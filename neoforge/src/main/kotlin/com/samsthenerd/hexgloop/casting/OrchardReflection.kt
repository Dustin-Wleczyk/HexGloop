package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.ListIota
import net.minecraft.server.level.ServerPlayer

class OrchardReflection(private val list: Boolean) : ConstMediaAction {
    override val argc = 0

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val caster = env.castingEntity as? ServerPlayer ?: return emptyList()
        val values = MindOrchard.values(caster)
        return if (list) listOf(ListIota(values.map(::DoubleIota))) else listOf(DoubleIota(values.first()))
    }
}
