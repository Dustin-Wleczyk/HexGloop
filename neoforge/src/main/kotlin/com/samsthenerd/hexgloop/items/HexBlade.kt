package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.items.magic.ItemPackagedHex
import net.minecraft.core.BlockPos
import net.minecraft.core.HolderSet
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.tags.BlockTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.entity.EquipmentSlotGroup
import net.minecraft.world.entity.LivingEntity
import net.minecraft.world.entity.ai.attributes.AttributeModifier
import net.minecraft.world.entity.ai.attributes.Attributes
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.ItemAttributeModifiers
import net.minecraft.world.item.component.Tool
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.state.BlockState

class HexBlade(properties: Properties) : ItemPackagedHex(bladeProperties(properties)) {
    override fun breakAfterDepletion() = false
    override fun cooldown() = 0
    override fun canDrawMediaFromInventory(stack: ItemStack) = false

    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
        val world = attacker.level() as? ServerLevel ?: return
        if (getMedia(stack) <= 0) return
        withdrawMedia(stack, minOf(MediaConstants.DUST_UNIT, getMedia(stack)), false)
        val source = world.damageSources().magic()
        target.hurtServer(world, source, EnchantmentHelper.modifyDamage(world, stack, target, source, 8f))

        val player = attacker as? ServerPlayer ?: return
        val program = getHex(stack, world) ?: return
        val hand = if (player.mainHandItem === stack) InteractionHand.MAIN_HAND
            else if (player.offhandItem === stack) InteractionHand.OFF_HAND else return
        val operands: List<Iota> = listOf(EntityIota(target))
        val image = CastingImage(TreeList.from(operands), 0, TreeList.empty(), false, false, 0, emptyMap())
        CastingVM(image, PackagedItemCastEnv(player, hand)).queueExecuteAndWrapIotas(program, world)
        player.awardStat(Stats.ITEM_USED.get(this))
    }

    override fun mineBlock(stack: ItemStack, world: Level, state: BlockState, pos: BlockPos, miner: LivingEntity): Boolean {
        if (world.isClientSide || getMedia(stack) <= 0) return false
        if (state.getDestroySpeed(world, pos) != 0f)
            withdrawMedia(stack, minOf(2 * MediaConstants.DUST_UNIT, getMedia(stack)), false)
        return true
    }

    companion object {
        private fun bladeProperties(properties: Properties): Properties {
            val propertiesWithAttack = properties.enchantable(25).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                    AttributeModifier(BASE_ATTACK_DAMAGE_ID, 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                    AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build())
            val lookup = BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK)
            val rules = listOf(
                Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.builtInRegistryHolder()), 15f),
                Tool.Rule.overrideSpeed(lookup.getOrThrow(BlockTags.SWORD_EFFICIENT), 1.5f),
            )
            return propertiesWithAttack.component(DataComponents.TOOL, Tool(rules, 1f, 0, false))
        }
    }
}
