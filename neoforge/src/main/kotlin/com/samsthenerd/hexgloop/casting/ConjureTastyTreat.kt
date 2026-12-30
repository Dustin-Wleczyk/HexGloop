package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ItemStack

object ConjureTastyTreat : SpellAction {
    override val argc = 1

    override fun hasCastingSound(env: CastingEnvironment) = false

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val position = args.getVec3(0, argc)
        env.assertVecInRange(position)
        val effect = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                val level = env.world
                level.addFreshEntity(ItemEntity(level, position.x, position.y, position.z, ItemStack(HexGloop.HEX_SNACK.get())))
            }
        }
        return SpellAction.Result(effect, MediaConstants.DUST_UNIT, emptyList())
    }
}
