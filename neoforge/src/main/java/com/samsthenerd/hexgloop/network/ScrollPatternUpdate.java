package com.samsthenerd.hexgloop.network;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.entities.EntityWallScroll;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.common.lib.HexItems;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.UUID;

public record ScrollPatternUpdate(int entityId, UUID uuid, HexPattern pattern) implements CustomPacketPayload {
    public static final Type<ScrollPatternUpdate> TYPE = new Type<>(
        Identifier.fromNamespaceAndPath(HexGloop.ID, "scroll_pattern_update"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ScrollPatternUpdate> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VAR_INT, ScrollPatternUpdate::entityId,
        UUIDUtil.STREAM_CODEC, ScrollPatternUpdate::uuid,
        HexPattern.STREAM_CODEC, ScrollPatternUpdate::pattern,
        ScrollPatternUpdate::new);

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(TYPE, STREAM_CODEC);
    }

    public static boolean canWrite(EntityWallScroll scroll) {
        return scroll.isAlive() && !scroll.scroll.has(HexDataComponents.ACTION.get())
            && (scroll.scroll.is(HexItems.SCROLL_SMOL.get()) || scroll.scroll.is(HexItems.SCROLL_MEDIUM.get())
                || scroll.scroll.is(HexItems.SCROLL_LARGE.get()));
    }

    public static void apply(EntityWallScroll scroll, HexPattern pattern) {
        var stack = scroll.scroll.copy();
        stack.set(HexDataComponents.PATTERN.get(), pattern);
        scroll.scroll = stack;
        scroll.recalculateDisplay();
    }

    @Override
    public Type<ScrollPatternUpdate> type() {
        return TYPE;
    }

    @EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void register(RegisterClientPayloadHandlersEvent event) {
            event.register(TYPE, (update, context) -> {
                if (context.player().level().getEntity(update.entityId()) instanceof EntityWallScroll scroll
                    && scroll.getUUID().equals(update.uuid()) && canWrite(scroll)) apply(scroll, update.pattern());
            });
        }
    }
}
