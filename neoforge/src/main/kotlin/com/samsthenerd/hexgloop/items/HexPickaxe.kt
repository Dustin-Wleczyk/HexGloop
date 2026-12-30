package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.misc.MediaConstants
import at.petrak.hexcasting.api.utils.TreeList
import at.petrak.hexcasting.common.items.magic.ItemPackagedHex
import net.minecraft.core.BlockPos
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
import net.minecraft.world.item.enchantment.EnchantmentHelper
import net.minecraft.world.level.Level
import net.minecraft.world.level.block.state.BlockState
import net.minecraft.world.phys.Vec3

class HexPickaxe(properties: Properties) : ItemPackagedHex(pickaxeProperties(properties)) {
    override fun breakAfterDepletion() = false
    override fun cooldown() = 0
    override fun canDrawMediaFromInventory(stack: ItemStack) = false

    override fun getDestroySpeed(stack: ItemStack, state: BlockState): Float {
        if (getMedia(stack) <= 0) return 0.5f
        return if (state.`is`(BlockTags.MINEABLE_WITH_PICKAXE)) 10f else 1f
    }

    override fun isCorrectToolForDrops(stack: ItemStack, state: BlockState): Boolean =
        state.`is`(BlockTags.MINEABLE_WITH_PICKAXE)

    override fun hurtEnemy(stack: ItemStack, target: LivingEntity, attacker: LivingEntity) {
        val world = attacker.level() as? ServerLevel ?: return
        val media = getMedia(stack)
        if (media <= 0) return
        withdrawMedia(stack, minOf(MediaConstants.DUST_UNIT, media), false)
        val source = world.damageSources().magic()
        target.hurtServer(world, source, EnchantmentHelper.modifyDamage(world, stack, target, source, 2f))
        (attacker as? ServerPlayer)?.awardStat(Stats.ITEM_USED.get(this))
    }

    override fun mineBlock(stack: ItemStack, world: Level, state: BlockState, pos: BlockPos, miner: LivingEntity): Boolean {
        if (world !is ServerLevel) return false
        val media = getMedia(stack)
        if (media <= 0) return false
        if (state.getDestroySpeed(world, pos) != 0f) {
            withdrawMedia(stack, minOf(2 * MediaConstants.DUST_UNIT, media), false)
        }

        val player = miner as? ServerPlayer ?: return false
        val program = getHex(stack, world) ?: return false
        val hand = when {
            player.mainHandItem === stack -> InteractionHand.MAIN_HAND
            player.offhandItem === stack -> InteractionHand.OFF_HAND
            else -> return false
        }
        val operands = TreeList.from<Iota>(listOf(Vec3Iota(Vec3.atLowerCornerOf(pos))))
        val image = CastingImage(operands, 0, TreeList.empty(), false, false, 0, emptyMap())
        CastingVM(image, PackagedItemCastEnv(player, hand)).queueExecuteAndWrapIotas(program, world)
        player.awardStat(Stats.ITEM_USED.get(this))
        return true
    }

    companion object {
        private fun pickaxeProperties(properties: Properties): Properties =
            properties.enchantable(25).attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                    AttributeModifier(BASE_ATTACK_DAMAGE_ID, 2.0, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                    AttributeModifier(BASE_ATTACK_SPEED_ID, -2.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .build())
    }
}
