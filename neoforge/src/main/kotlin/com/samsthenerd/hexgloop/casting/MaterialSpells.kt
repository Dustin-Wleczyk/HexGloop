package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.RenderedSpell
import at.petrak.hexcasting.api.casting.castables.SpellAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.getInt
import at.petrak.hexcasting.api.casting.getItemEntity
import at.petrak.hexcasting.api.casting.getVec3
import at.petrak.hexcasting.api.casting.iota.DoubleIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapBadItem
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import at.petrak.hexcasting.api.misc.MediaConstants
import com.samsthenerd.hexgloop.misc.OptionalItemType
import com.samsthenerd.hexgloop.mixin.DispenserAccess
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.core.dispenser.BlockSource
import net.minecraft.core.dispenser.DispenseItemBehavior
import net.minecraft.core.dispenser.ProjectileDispenseBehavior
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.ArrowItem
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.crafting.SingleRecipeInput
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.DispenserBlock
import net.minecraft.world.level.block.entity.DispenserBlockEntity
import net.minecraft.world.phys.Vec3

object StoneCut : SpellAction {
    override val argc = 2
    override fun hasCastingSound(env: CastingEnvironment) = false

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val entity = args.getItemEntity(env.world, 0, argc)
        env.assertEntityInRange(entity)
        val expected = entity.item.copy()
        val input = SingleRecipeInput(expected)
        val options = env.world.recipeAccess().stonecutterRecipes().selectByInput(expected).entries()
            .mapNotNull { it.recipe().recipe().orElse(null)?.value()?.assemble(input) }.filterNot(ItemStack::isEmpty)
        if (options.isEmpty()) throw MishapBadItem.of(entity, "no_stonecutting")

        val selector = args[1]
        val product = if (selector is DoubleIota) {
            options[Math.floorMod(args.getInt(1, argc), options.size)]
        } else {
            val item = OptionalItemType.resolve(selector, env.world)
            options.firstOrNull { it.item === item }
                ?: throw MishapInvalidIota.of(selector, 0, "stonecutting_result")
        }
        val effect = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                if (!entity.isAlive || !ItemStack.matches(entity.item, expected) || !env.isEntityInRange(entity)) return
                val created = mutableListOf<ItemEntity>()
                var remaining = expected.count
                while (remaining > 0) {
                    val count = minOf(remaining, product.maxStackSize)
                    val result = ItemEntity(env.world, entity.x, entity.y, entity.z, product.copyWithCount(count), 0.0, 0.0, 0.0)
                    if (!env.world.addFreshEntity(result)) {
                        created.forEach(ItemEntity::discard)
                        return
                    }
                    created.add(result)
                    remaining -= count
                }
                entity.item = ItemStack.EMPTY
            }
        }
        return SpellAction.Result(effect, MediaConstants.DUST_UNIT / 8, emptyList())
    }
}

object DispenseItem : SpellAction {
    override val argc = 3
    override fun hasCastingSound(env: CastingEnvironment) = false

    override fun execute(args: List<Iota>, env: CastingEnvironment): SpellAction.Result {
        val point = args.getVec3(0, argc)
        env.assertVecInRange(point)
        val pos = BlockPos.containing(point)
        val direction = Direction.getApproximateNearest(args.getVec3(1, argc))
        val exit = pos.relative(direction)
        val entity = args.getItemEntity(env.world, 2, argc)
        env.assertEntityInRange(entity)
        val expected = entity.item.copy()
        val behavior = (Blocks.DISPENSER as DispenserAccess).`hexgloop$behavior`(env.world, expected)
        if (behavior === DispenseItemBehavior.NOOP || expected.isEmpty) {
            return SpellAction.Result(object : RenderedSpell {
                override fun cast(env: CastingEnvironment) = Unit
            }, 0, emptyList())
        }

        if (!env.isVecInWorld(Vec3.atCenterOf(exit)) || !env.hasEditPermissionsAt(pos) || !env.hasEditPermissionsAt(exit))
            throw MishapInvalidIota.of(args[0], 2, "dispensing_position")
        val cost = when {
            expected.item is ArrowItem -> MediaConstants.CRYSTAL_UNIT
            behavior is ProjectileDispenseBehavior -> MediaConstants.DUST_UNIT * 3
            else -> MediaConstants.DUST_UNIT / 2
        }

        val effect = object : RenderedSpell {
            override fun cast(env: CastingEnvironment) {
                if (!entity.isAlive || !ItemStack.matches(entity.item, expected) || !env.isEntityInRange(entity) ||
                    !env.hasEditPermissionsAt(pos) || !env.hasEditPermissionsAt(exit)) return
                val state = Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, direction)
                val dispenser = DispenserBlockEntity(pos, state).apply { setLevel(env.world) }
                val source = BlockSource(env.world, pos, state, dispenser)
                entity.item = behavior.dispense(source, expected.copy())
                for (slot in 0 until dispenser.containerSize) {
                    val byproduct = dispenser.getItem(slot)
                    if (byproduct.isEmpty) continue
                    env.world.addFreshEntity(ItemEntity(env.world, pos.x + .5, pos.y + .5, pos.z + .5, byproduct))
                }
            }
        }
        return SpellAction.Result(effect, cost, emptyList())
    }
}
