package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.HexRegistries
import at.petrak.hexcasting.api.casting.ActionRegistryEntry
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getLivingEntityButNotArmorStand
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.math.HexDir
import at.petrak.hexcasting.api.casting.math.HexPattern
import at.petrak.hexcasting.api.casting.mishaps.MishapBadCaster
import at.petrak.hexcasting.api.casting.mishaps.MishapBadEntity
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.common.casting.actions.spells.OpMakePackagedSpell
import com.samsthenerd.hexgloop.HexGloop
import com.samsthenerd.hexgloop.items.FrogCastEnv
import net.minecraft.server.level.ServerPlayer
import net.minecraft.sounds.SoundEvents
import net.minecraft.sounds.SoundSource
import net.minecraft.world.entity.Entity.RemovalReason
import net.minecraft.world.entity.EntitySpawnReason
import net.minecraft.world.entity.EntityTypes
import net.minecraft.world.entity.animal.frog.Frog
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModList
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.tick.PlayerTickEvent
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.WeakHashMap

object FrogCasting {
    private val actions = DeferredRegister.create(HexRegistries.ACTION, HexGloop.ID)
    private val jumpStates = WeakHashMap<ServerPlayer, JumpState>()

    init {
        actions.register("craft/casting_frog") { ->
            ActionRegistryEntry(HexPattern.fromAngleString("wwaqqqqqeaqdqaqedeqaqdqqeaqwdwqae", HexDir.EAST),
                OpMakePackagedSpell(HexGloop.CASTING_FROG.get(), 4 * MediaConstants.CRYSTAL_UNIT))
        }
        actions.register("frog_eat") { ->
            ActionRegistryEntry(HexPattern.fromAngleString("wawadawaewqaw", HexDir.EAST), Eat)
        }
    }

    @JvmStatic
    fun register(bus: IEventBus) {
        actions.register(bus)
        if (ModList.get().isLoaded("curios")) NeoForge.EVENT_BUS.addListener(::afterPlayerTick)
    }

    private fun afterPlayerTick(event: PlayerTickEvent.Post) {
        val player = event.entity as? ServerPlayer ?: return
        val jump = player.lastClientInput.jump()
        val water = player.isInWater
        val supported = player.onGround() || player.onClimbable()
        val state = jumpStates.getOrPut(player) { JumpState() }
        if (supported && !water) state.spent = false

        val jumpedAgain = jump && !state.jump && !state.supported && !supported
        state.jump = jump
        state.supported = supported
        if (!jumpedAgain || state.spent || water || player.isPassenger || player.abilities.flying || player.isSpectator) return

        state.spent = true
        val equipped = FocalJewelryCurios.castingFrogs(player)
        val item = HexGloop.CASTING_FROG.get()
        var used = ItemStack.EMPTY
        for (worn in equipped) {
            val stack = worn.stack
            if (!player.cooldowns.isOnCooldown(stack) && item.castEquipped(stack, player)) {
                worn.commit(stack)
                used = stack
            }
        }
        if (!used.isEmpty) player.cooldowns.addCooldown(used, 5)
    }

    private class JumpState(var jump: Boolean = false, var supported: Boolean = true, var spent: Boolean = false)

    private object Eat : SpellAction {
        override val argc = 1

        override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
            val frogEnv = env as? FrogCastEnv ?: throw MishapBadCaster()
            val target = args.getLivingEntityButNotArmorStand(env.world, 0, argc)
            env.assertEntityInRange(target)
            if (!Frog.canEat(target)) throw MishapBadEntity.of(target, "not_frog_food")
            val bite = object : RenderedSpell {
                override fun cast(env: CastingEnvironment) {
                    if (!target.isAlive || !Frog.canEat(target)) return
                    val frog = EntityTypes.FROG.create(env.world, EntitySpawnReason.COMMAND) ?: return
                    frog.applyComponentsFromItemStack(frogEnv.frog)
                    frog.setPos(env.castingEntity?.position() ?: target.position())
                    env.world.playSound(null, frog.x, frog.y, frog.z, SoundEvents.FROG_EAT, SoundSource.NEUTRAL, 2f, 1f)
                    frog.doHurtTarget(env.world, target)
                    if (!target.isAlive) target.remove(RemovalReason.KILLED)
                }
            }
            return SpellAction.Result(bite, MediaConstants.SHARD_UNIT, emptyList())
        }
    }
}
