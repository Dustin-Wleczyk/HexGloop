package com.samsthenerd.hexgloop.casting.mirror

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.CastingEnvironmentComponent
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.misc.MediaConstants
import com.mojang.serialization.codecs.RecordCodecBuilder
import com.samsthenerd.hexgloop.HexGloop
import com.samsthenerd.hexgloop.blockentities.BlockEntityPedestal
import net.minecraft.core.BlockPos
import net.minecraft.core.GlobalPos
import net.minecraft.core.UUIDUtil
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.InteractionHand
import net.minecraft.world.item.ItemStack
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.attachment.AttachmentType
import net.neoforged.neoforge.registries.DeferredRegister
import net.neoforged.neoforge.registries.NeoForgeRegistries
import java.util.Optional
import java.util.UUID
import java.util.function.Predicate
import java.util.function.Supplier

object MirrorBindings {
    private data class Binding(val position: GlobalPos, val generation: UUID) {
        companion object {
            val CODEC = RecordCodecBuilder.create { instance ->
                instance.group(
                    GlobalPos.CODEC.fieldOf("position").forGetter(Binding::position),
                    UUIDUtil.CODEC.fieldOf("generation").forGetter(Binding::generation)
                ).apply(instance, ::Binding)
            }
        }

        fun resolve(player: ServerPlayer): BlockEntityPedestal? {
            val level = player.level().server.getLevel(position.dimension()) ?: return null
            val pos = position.pos()
            if (!level.hasChunkAt(pos) || !level.mayInteract(player, pos)) return null
            if (!level.getBlockState(pos).`is`(HexGloop.MIRROR_PEDESTAL.get())) return null
            val pedestal = level.getBlockEntity(pos) as? BlockEntityPedestal ?: return null
            return pedestal.takeIf { it.generation() == generation }
        }
    }

    private val attachments = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, HexGloop.ID)
    private val longTerm = attachments.register("bound_mirror", Supplier {
        AttachmentType.builder(Supplier { Optional.empty<Binding>() })
            .serialize(Binding.CODEC.optionalFieldOf("binding")).build()
    })
    private val reflectionKey = object : CastingEnvironmentComponent.Key<Reflection> {}

    @JvmStatic
    fun register(bus: IEventBus) = attachments.register(bus)

    @JvmStatic
    fun action(temporary: Boolean): SpellAction = object : SpellAction {
        override val argc = 1

        override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
            val binding = if (args.first() is NullIota) null else {
                val vec = args.getVec3(0, argc)
                env.assertVecInRange(vec)
                val pos = BlockPos.containing(vec)
                val world = env.world
                val pedestal = if (world.hasChunkAt(pos) && world.getBlockState(pos).`is`(HexGloop.MIRROR_PEDESTAL.get()))
                    world.getBlockEntity(pos) as? BlockEntityPedestal else null
                pedestal?.let { Binding(GlobalPos.of(world.dimension(), pos), it.generation()) }
            }
            val effect = object : RenderedSpell {
                override fun cast(env: CastingEnvironment) {
                    val player = env.castingEntity as? ServerPlayer ?: return
                    if (temporary) session(env).temporary = binding
                    else if (binding == null) player.removeData(longTerm)
                    else player.setData(longTerm, Optional.of(binding))
                }
            }
            return SpellAction.Result(effect, if (temporary) 10 else 4 * MediaConstants.DUST_UNIT, emptyList())
        }
    }

    @JvmStatic
    fun reflected(env: CastingEnvironment, player: ServerPlayer): ItemStack? {
        val existing = env.getExtension(reflectionKey)
        val persistent = if (player.hasData(longTerm)) player.getData(longTerm).orElse(null) else null
        val binding = existing?.temporary ?: persistent ?: return null
        val pedestal = binding.resolve(player) ?: return null
        val snapshot = pedestal.stored()
        if (snapshot.isEmpty) return null
        val session = existing ?: session(env)
        val reflected = session.snapshot
        if (reflected != null && reflected.pedestal === pedestal && ItemStack.matches(reflected.before, snapshot))
            return reflected.virtual
        session.flush()
        return snapshot.copy().also { session.snapshot = Snapshot(pedestal, snapshot, it) }
    }

    @JvmStatic
    fun replace(env: CastingEnvironment, player: ServerPlayer, hand: InteractionHand?,
                predicate: Predicate<ItemStack>, replacement: ItemStack): Boolean {
        if (hand == null || hand == env.castingHand || !player.getItemInHand(hand).isEmpty) return false
        val virtual = reflected(env, player) ?: return false
        if (!predicate.test(virtual)) return false
        val state = env.getExtension(reflectionKey) ?: return false
        val snapshot = state.snapshot ?: return false
        if (!snapshot.pedestal.replaceReflected(snapshot.before, replacement)) return false
        state.snapshot = null
        return true
    }

    private fun session(env: CastingEnvironment): Reflection =
        env.getExtension(reflectionKey) ?: Reflection().also(env::addExtension)

    private data class Snapshot(val pedestal: BlockEntityPedestal, val before: ItemStack, val virtual: ItemStack)

    private class Reflection : CastingEnvironmentComponent.PostCast {
        var temporary: Binding? = null
        var snapshot: Snapshot? = null

        fun flush() {
            val state = snapshot ?: return
            if (!ItemStack.matches(state.before, state.virtual))
                state.pedestal.replaceReflected(state.before, state.virtual)
            snapshot = null
        }

        override fun getKey(): CastingEnvironmentComponent.Key<Reflection> = MirrorBindings.reflectionKey

        override fun onPostCast(image: CastingImage) {
            flush()
            temporary = null
        }
    }
}
