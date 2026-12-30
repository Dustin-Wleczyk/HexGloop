package com.samsthenerd.hexgloop.items

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.casting.eval.env.PackagedItemCastEnv
import at.petrak.hexcasting.api.casting.eval.vm.CastingVM
import at.petrak.hexcasting.common.items.magic.ItemPackagedHex
import net.minecraft.core.component.DataComponents
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.stats.Stats
import net.minecraft.tags.BiomeTags
import net.minecraft.world.InteractionHand
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.Entity
import net.minecraft.world.entity.EquipmentSlot
import net.minecraft.world.entity.animal.frog.FrogVariants
import net.minecraft.world.entity.player.Player
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.component.CustomData
import net.minecraft.world.level.Level

class CastingFrog(properties: Properties) : ItemPackagedHex(properties) {
    override fun cooldown() = 0
    override fun breakAfterDepletion() = false
    override fun canDrawMediaFromInventory(stack: ItemStack) = true
    override fun use(level: Level, player: Player, hand: InteractionHand): InteractionResult = InteractionResult.PASS

    override fun inventoryTick(stack: ItemStack, level: ServerLevel, owner: Entity, slot: EquipmentSlot?) {
        assignVariant(stack, level, owner)
    }

    override fun onCraftedBy(stack: ItemStack, player: Player) {
        super.onCraftedBy(stack, player)
        val level = player.level() as? ServerLevel ?: return
        assignVariant(stack, level, player)
    }

    fun castEquipped(stack: ItemStack, player: ServerPlayer): Boolean {
        val program = getHex(stack, player.level()) ?: return false
        assignVariant(stack, player.level(), player)
        val env = FrogCastEnv(player, stack, this)
        CastingVM.empty(env).queueExecuteAndWrapIotas(program, player.level())
        player.awardStat(Stats.ITEM_USED.get(this))
        return true
    }

    private fun assignVariant(stack: ItemStack, level: ServerLevel, owner: Entity) {
        if (stack.has(DataComponents.FROG_VARIANT)) return
        val variants = level.registryAccess().lookupOrThrow(Registries.FROG_VARIANT)
        val originalId = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getStringOr("frog_variant", "")
        val imported = Identifier.tryParse(originalId)?.let { variants.get(ResourceKey.create(Registries.FROG_VARIANT, it)).orElse(null) }
        val biome = level.getBiome(owner.blockPosition())
        val native = when {
            biome.`is`(BiomeTags.SPAWNS_COLD_VARIANT_FROGS) -> FrogVariants.COLD
            biome.`is`(BiomeTags.SPAWNS_WARM_VARIANT_FROGS) -> FrogVariants.WARM
            else -> FrogVariants.TEMPERATE
        }
        stack.set(DataComponents.FROG_VARIANT, imported ?: variants.getOrThrow(native))
    }
}

internal class FrogCastEnv(player: ServerPlayer, val frog: ItemStack, private val item: CastingFrog) :
    PackagedItemCastEnv(player, InteractionHand.MAIN_HAND) {
    override fun extractMediaEnvironment(cost: Long, simulate: Boolean): Long {
        if (cost <= 0 || caster.isCreative) return 0
        val fromFrog = HexAPI.instance().findMediaHolder(frog)?.withdrawMedia(cost, simulate) ?: 0
        val remaining = cost - fromFrog
        return if (remaining <= 0) 0 else extractMediaFromInventory(remaining, canOvercast(), simulate)
    }

    override fun getPigment() = item.getPigment(frog) ?: HexAPI.instance().getPigment(caster)
}
