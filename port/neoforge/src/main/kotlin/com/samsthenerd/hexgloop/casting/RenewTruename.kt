package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.env.StaffCastEnv
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import net.minecraft.server.level.ServerPlayer

object RenewTruename : SpellAction {
    override val argc = 0

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        if (env !is StaffCastEnv && env !is PackagedItemCastEnv) throw MishapBadCaster()
        return SpellAction.Result(object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                (env.castingEntity as? ServerPlayer)?.let(TruenameVersions::renew)
            }
        }, 0, emptyList())
    }
}
