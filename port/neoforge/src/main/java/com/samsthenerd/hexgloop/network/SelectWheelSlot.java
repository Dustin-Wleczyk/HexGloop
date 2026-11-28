package com.samsthenerd.hexgloop.network;

import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.misc.wnboi.WheelSelection;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.UUID;

public record SelectWheelSlot(boolean mainHand, UUID identity, int page) implements CustomPacketPayload {
    public static final Type<SelectWheelSlot> TYPE = new Type<>(HexGloop.id("select_wheel_slot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SelectWheelSlot> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.BOOL, SelectWheelSlot::mainHand, UUIDUtil.STREAM_CODEC, SelectWheelSlot::identity,
        ByteBufCodecs.VAR_INT, SelectWheelSlot::page, SelectWheelSlot::new);

    @Override public Type<SelectWheelSlot> type() { return TYPE; }

    public boolean apply(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator()) return false;
        var held = player.getItemInHand(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
        if (!WheelSelection.select(held, identity, page)) return false;
        player.containerMenu.broadcastChanges();
        return true;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (message, context) -> {
            if (context.player() instanceof ServerPlayer player) message.apply(player);
        });
    }
}
