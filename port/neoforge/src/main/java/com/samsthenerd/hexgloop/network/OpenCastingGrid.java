package com.samsthenerd.hexgloop.network;

import at.petrak.hexcasting.common.lib.HexAttributes;
import at.petrak.hexcasting.common.lib.hex.HexImageComponents;
import at.petrak.hexcasting.common.msgs.MsgClearSpiralPatternsS2C;
import at.petrak.hexcasting.common.msgs.MsgOpenSpellGuiS2C;
import at.petrak.hexcasting.forge.casting.CastingPlayerData;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.casting.FocalJewelryCurios;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public record OpenCastingGrid(boolean reset) implements CustomPacketPayload {
    public static final Type<OpenCastingGrid> TYPE = new Type<>(HexGloop.id("open_casting_grid"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenCastingGrid> STREAM_CODEC =
            ByteBufCodecs.BOOL.map(OpenCastingGrid::new, OpenCastingGrid::reset).cast();

    @Override
    public Type<OpenCastingGrid> type() {
        return TYPE;
    }

    public static boolean canUseRing(Player player) {
        return player != null && player.isAlive() && !player.isSpectator()
                && player.getAttributeValue(HexAttributes.FEEBLE_MIND) <= 0
                && ModList.get().isLoaded("curios") && FocalJewelryCurios.hasCastingRing(player);
    }

    public boolean apply(ServerPlayer player) {
        if (!canUseRing(player)) return false;
        if (reset) {
            CastingPlayerData.clearCastingData(player);
            var clear = new MsgClearSpiralPatternsS2C(player.getUUID());
            PacketDistributor.sendToPlayer(player, clear);
            PacketDistributor.sendToPlayersTrackingEntity(player, clear);
        }
        var hand = InteractionHand.MAIN_HAND;
        var image = CastingPlayerData.getStaffcastVM(player, hand).getImage();
        var patterns = CastingPlayerData.getPatternsSavedInUi(player);
        PacketDistributor.sendToPlayer(player, new MsgOpenSpellGuiS2C(hand, patterns, image.getStack(),
                image.getComponent(HexImageComponents.RAVENMIND.get()), image.getParenCount()));
        return true;
    }

    public static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, (message, context) -> {
            if (context.player() instanceof ServerPlayer player) message.apply(player);
        });
    }
}
