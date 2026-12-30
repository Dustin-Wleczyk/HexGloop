package com.samsthenerd.hexgloop.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.items.ItemEssenceStone;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class EssenceStoneModels {
    @SubscribeEvent
    public static void registerCondition(RegisterConditionalItemModelPropertyEvent event) {
        event.register(HexGloop.id("has_essence"), Active.CODEC);
    }

    @SubscribeEvent
    public static void registerTint(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(HexGloop.id("essence_stone"), Tint.CODEC);
    }

    private record Active() implements ConditionalItemModelProperty {
        private static final MapCodec<Active> CODEC = MapCodec.unit(new Active());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner,
                           int seed, ItemDisplayContext displayContext) {
            return ItemEssenceStone.palette(stack) != null;
        }

        @Override
        public MapCodec<Active> type() {
            return CODEC;
        }
    }

    private record Tint(boolean secondary) implements ItemTintSource {
        private static final MapCodec<Tint> CODEC = Codec.BOOL.fieldOf("secondary").xmap(Tint::new, Tint::secondary);

        @Override
        public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            var palette = ItemEssenceStone.palette(stack);
            if (palette == null) return -1;
            return 0xff000000 | (secondary ? palette.secondary() : palette.primary());
        }

        @Override
        public MapCodec<Tint> type() {
            return CODEC;
        }
    }
}
