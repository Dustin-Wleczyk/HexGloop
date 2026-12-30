package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.ParticleSpray
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadOffhandItem
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.common.items.storage.ItemSpellbook
import com.samsthenerd.hexgloop.misc.wnboi.WheelLabel

object SetWheelLabel : SpellAction {
    override val argc = 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val held = env.getHeldItemToOperateOn { it.item is ItemSpellbook }
            ?: throw MishapBadOffhandItem.of(null, "labely_item")
        val stack = held.stack()
        val page = ItemSpellbook.getPage(stack, 1)
        val label = WheelLabel.from(args[0], env.world)
        val effect = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                val replacement = stack.copy()
                WheelLabel.write(replacement, page, label)
                env.replaceItem({ it === stack && ItemSpellbook.getPage(it, 1) == page }, replacement, held.hand())
            }
        }
        return SpellAction.Result(effect, MediaConstants.DUST_UNIT, listOf(ParticleSpray.cloud(env.mishapSprayPos(), 1.0, 1)))
    }
}
