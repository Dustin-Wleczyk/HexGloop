package com.samsthenerd.hexgloop.casting

import at.petrak.hexcasting.api.casting.CastingRegistries
import at.petrak.hexcasting.api.casting.castables.ConstMediaAction
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment
import at.petrak.hexcasting.api.casting.iota.BooleanIota
import at.petrak.hexcasting.api.casting.iota.EntityIota
import at.petrak.hexcasting.api.casting.iota.Iota
import at.petrak.hexcasting.api.casting.iota.IotaType
import at.petrak.hexcasting.api.casting.iota.ListIota
import at.petrak.hexcasting.api.casting.iota.Vec3Iota
import at.petrak.hexcasting.api.casting.mishaps.MishapInvalidIota
import net.minecraft.core.BlockPos
import net.minecraft.core.Holder
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.NbtOps
import net.minecraft.nbt.StringTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.Identifier
import net.minecraft.world.entity.decoration.ItemFrame
import net.minecraft.world.entity.item.ItemEntity
import net.minecraft.world.item.BlockItem
import net.minecraft.world.item.Item
import net.minecraft.world.item.ItemStack
import net.minecraft.world.item.Items
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks

private const val STRING = "moreiotas:string"
private const val ITEM_TYPE = "moreiotas:item_type"

class TagQueries(private val check: Boolean) : ConstMediaAction {
    override val argc = if (check) 2 else 1

    override fun execute(args: List<Iota>, env: CastingEnvironment): List<Iota> {
        val tags = tagsFor(args[0], env)
        if (!check) {
            return listOf(ListIota(tags.labels().map { providerIota(STRING, StringTag.valueOf(it)) }))
        }
        val value = providerValue(args[1], STRING) as? StringTag ?: throw MishapInvalidIota.ofType(args[1], 0, "string")
        return listOf(BooleanIota(tags.matches(value.value())))
    }

    private fun tagsFor(input: Iota, env: CastingEnvironment): Tags {
        val tags = Tags()
        when (input) {
            is Vec3Iota -> {
                val position = BlockPos.containing(input.vec3)
                val level = env.world
                if (level.isInWorldBounds(position) && level.hasChunkAt(position)) {
                    tags.addBlockAndItem(level.getBlockState(position).block)
                }
            }
            is EntityIota -> {
                val entity = input.getEntity(env.world) ?: return tags
                tags.add(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.type))
                val stack = when (entity) {
                    is ItemEntity -> entity.item
                    is ItemFrame -> entity.item
                    else -> ItemStack.EMPTY
                }
                if (!stack.isEmpty) tags.addItemAndBlock(stack.item)
            }
            else -> {
                val typed = providerValue(input, ITEM_TYPE) as? CompoundTag ?: return tags
                val item = Identifier.tryParse(typed.getStringOr("item", ""))
                val block = Identifier.tryParse(typed.getStringOr("block", ""))
                if (item != null) BuiltInRegistries.ITEM.get(item).ifPresent { tags.addItemAndBlock(it.value()) }
                if (block != null) BuiltInRegistries.BLOCK.get(block).ifPresent { tags.addBlockAndItem(it.value()) }
            }
        }
        return tags
    }

    private fun providerValue(iota: Iota, type: String): Tag? {
        if (CastingRegistries.active().iotas().get().getKey(iota.type)?.toString() != type) return null
        val encoded = IotaType.TYPED_CODEC.encodeStart(NbtOps.INSTANCE, iota).result().orElse(null) as? CompoundTag
        return encoded?.get("value")
    }

    private class Tags {
        private val registry = mutableSetOf<Identifier>()
        private val owners = mutableSetOf<String>()

        fun add(holder: Holder<*>) {
            holder.tags().forEach { registry.add(it.location()) }
        }

        fun addBlockAndItem(block: Block) {
            addBlock(block)
            addItem(block.asItem())
        }

        fun addItemAndBlock(item: Item) {
            addItem(item)
            if (item is BlockItem) addBlock(item.block)
        }

        fun labels(): List<String> =
            (registry.map(Identifier::toLanguageKey) + owners.map { "modid:$it" }).distinct().sorted()

        fun matches(raw: String): Boolean {
            val id = Identifier.tryParse(raw) ?: return false
            return id in registry || (id.namespace == "modid" && id.path in owners) ||
                (':' !in raw && registry.any { it.toLanguageKey() == raw })
        }

        private fun addBlock(block: Block) {
            if (block == Blocks.AIR) return
            owners += BuiltInRegistries.BLOCK.getKey(block).namespace
            add(BuiltInRegistries.BLOCK.wrapAsHolder(block))
        }

        private fun addItem(item: Item) {
            if (item == Items.AIR) return
            owners += BuiltInRegistries.ITEM.getKey(item).namespace
            add(BuiltInRegistries.ITEM.wrapAsHolder(item))
        }
    }
}
