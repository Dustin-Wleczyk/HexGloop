package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.HexRegistries
import at.petrak.hexcasting.api.casting.CastingRegistries
import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.Action
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastResult
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.eval.CastingEnvironmentComponent
import at.petrak.hexcasting.api.casting.eval.OperationResult
import at.petrak.hexcasting.api.casting.eval.ResolvedPatternType
import at.petrak.hexcasting.api.casting.eval.sideeffects.OperatorSideEffect
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.eval.vm.ContinuationFrame
import at.petrak.hexcasting.api.casting.eval.vm.FrameEvaluate
import at.petrak.hexcasting.api.casting.eval.vm.FrameFinishEval
import at.petrak.hexcasting.api.casting.eval.vm.SpellContinuation
import at.petrak.hexcasting.api.casting.getEvaluatable
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.NullIota
import at.petrak.hexcasting.api.casting.mishaps.MishapInternalException
import at.petrak.hexcasting.api.casting.mishaps.MishapNotEnoughArgs
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import com.mojang.serialization.MapCodec
import com.samsthenerd.hexgloop.HexGloop
import net.minecraft.nbt.StringTag
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.chat.Component
import net.minecraft.network.codec.StreamCodec
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.neoforged.bus.api.IEventBus
import net.neoforged.neoforge.registries.DeferredRegister
import java.util.function.Supplier

object Athena : Action {
    private val frames = DeferredRegister.create(HexRegistries.CONTINUATION_TYPE, HexGloop.ID)
    private val stateKey = object : CastingEnvironmentComponent.Key<MishapMemory> {}
    private val mieCatch = Identifier.parse("miehex:catch")

    @JvmStatic
    fun register(bus: IEventBus) {
        frames.register("catchy_eval", Supplier { Finish.TYPE })
        frames.register(bus)
    }

    override fun operate(env: CastingEnvironment, image: CastingImage, continuation: SpellContinuation): OperationResult {
        val stack = image.stack
        if (stack.isEmpty()) throw MishapNotEnoughArgs(1, 0)
        val code = stack.getEvaluatable(stack.lastIndex, stack.size)
        val next = if (code.right().isPresent && (continuation as? SpellContinuation.NotDone)?.frame != FrameFinishEval)
            continuation.pushFrame(FrameFinishEval) else continuation
        val sequence = code.map({ TreeList.from(listOf(it)) }, { it })
        return OperationResult(image.withUsedOp().copy(stack = stack.init()), emptyList(),
            next.pushFrame(Finish).pushFrame(FrameEvaluate(sequence, true)), HexEvalSounds.HERMES.get())
    }

    @JvmStatic
    fun handle(vm: CastingVM, continuation: SpellContinuation, result: CastResult): CastResult {
        if (result.resolutionType.success) return result
        val failure = result.sideEffects.filterIsInstance<OperatorSideEffect.DoMishap>().firstOrNull() ?: return result
        if (failure.mishap is MishapInternalException) return result
        val memory = vm.env.getExtension(stateKey) ?: MishapMemory().also(vm.env::addExtension)
        memory.last = failure
        var frame = continuation
        while (frame is SpellContinuation.NotDone) {
            if (frame.frame === Finish)
                return result.copy(continuation = frame.next,
                    newData = vm.image.copy(stack = vm.image.stack.appended(BooleanIota(true))),
                    sideEffects = emptyList(), resolutionType = ResolvedPatternType.EVALUATED, sound = HexEvalSounds.HERMES.get())
            if (CastingRegistries.active().continuations().get().getKey(frame.frame.type) == mieCatch) return result
            frame = frame.next
        }
        return result
    }

    private fun message(env: CastingEnvironment): Component =
        env.getExtension(stateKey)?.last?.let { it.mishap.errorMessageWithName(env, it.errorCtx) }
            ?.let { Component.translatable("hexgloop.mishap.catch_wrapper", it) }
            ?: Component.translatable("hexgloop.mishap.catch_wrapper.none")

    object Reveal : SpellAction {
        override val argc = 0

        override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
            return SpellAction.Result(object : RenderedSpell {
                override fun cast(env: CastingEnvironment) {
                    (env.castingEntity as? ServerPlayer)?.sendSystemMessage(message(env))
                }
            }, 0, emptyList())
        }
    }

    object Describe : ConstMediaAction {
        override val argc = 0

        override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> =
            listOf(providerIota("moreiotas:string", StringTag.valueOf(message(env).string)))
    }

    private class MishapMemory : CastingEnvironmentComponent {
        var last: OperatorSideEffect.DoMishap? = null
        override fun getKey(): CastingEnvironmentComponent.Key<MishapMemory> = stateKey
    }

    private object Finish : ContinuationFrame {
        override val type get() = TYPE
        override fun size() = 0
        override fun breakDownwards(stack: TreeList<Iota>) = false to stack

        override fun evaluate(continuation: SpellContinuation, level: ServerLevel, harness: CastingVM): CastResult =
            CastResult(NullIota(), continuation,
                harness.image.copy(stack = harness.image.stack.appended(BooleanIota(false))),
                emptyList(), ResolvedPatternType.EVALUATED, HexEvalSounds.HERMES.get())

        val TYPE: ContinuationFrame.Type<Finish> = object : ContinuationFrame.Type<Finish> {
            override fun codec(): MapCodec<Finish> = MapCodec.unit(Finish)

            override fun streamCodec(): StreamCodec<RegistryFriendlyByteBuf, Finish> = StreamCodec.unit(Finish)
        }
    }
}
