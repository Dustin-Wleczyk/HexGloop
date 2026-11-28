package com.samsthenerd.hexgloop.book;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.items.storage.ItemScroll;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import at.petrak.hexcasting.server.ScrungledPatternsSave;
import com.mojang.serialization.Codec;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.ItemStackedOnOtherEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class GreatBook {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
        DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, HexGloop.ID);
    private static final StreamCodec<RegistryFriendlyByteBuf, Map<Identifier, HexPattern>> STREAM_CODEC =
        ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, HexPattern.STREAM_CODEC);
    private static final java.util.function.Supplier<AttachmentType<Map<Identifier, HexPattern>>> GLYPHS =
        ATTACHMENTS.register("great_book", () -> AttachmentType.<Map<Identifier, HexPattern>>builder(Map::of)
            .serialize(Codec.unboundedMap(Identifier.CODEC, HexPattern.CODEC).fieldOf("glyphs"))
            .copyOnDeath()
            .sync((holder, recipient) -> holder == recipient, STREAM_CODEC)
            .build());

    private GreatBook() {}

    public static void register(IEventBus bus) {
        ATTACHMENTS.register(bus);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, GreatBook::readScroll);
    }

    @Nullable
    public static HexPattern learned(@Nullable Player player, Identifier action) {
        if (player == null) return null;
        var glyphs = player.getExistingDataOrNull(GLYPHS);
        if (glyphs == null) return null;
        var pattern = glyphs.get(action);
        if (pattern != null && player instanceof ServerPlayer serverPlayer && !action.equals(actionFor(serverPlayer, pattern))) {
            return null;
        }
        return pattern;
    }

    private static void readScroll(ItemStackedOnOtherEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || player.isSpectator() || !player.isAlive()
            || !event.getStackedOnItem().is(HexItems.GUIDEBOOK.get()) || !event.getSlot().mayPickup(player)) return;
        var carried = event.getCarriedItem();
        if (carried.is(Items.SHEARS)) {
            if (player.hasData(GLYPHS)) {
                player.removeData(GLYPHS);
                player.sendSystemMessage(Component.translatable("hexgloop.greatbook.cleared"));
            }
            return;
        }
        if (!(carried.getItem() instanceof ItemScroll) || carried.has(HexDataComponents.NEEDS_PURCHASE.get())) return;
        var pattern = carried.get(HexDataComponents.PATTERN.get());
        if (pattern == null) return;
        var action = actionFor(player, pattern);
        var printedAction = carried.get(HexDataComponents.ACTION.get());
        if (action == null || (printedAction != null && !action.equals(printedAction.identifier()))
            || pattern.equals(learned(player, action))) return;

        var glyphs = new HashMap<>(player.getData(GLYPHS));
        glyphs.put(action, pattern);
        player.setData(GLYPHS, Map.copyOf(glyphs));
        player.sendSystemMessage(Component.translatable("hexgloop.greatbook.saved",
            Component.translatable("hexcasting.action." + action), pattern.toChatString()));
    }

    @Nullable
    private static Identifier actionFor(ServerPlayer player, HexPattern pattern) {
        var entry = ScrungledPatternsSave.open(player.level().getServer().overworld()).lookup(pattern.getSignature());
        if (entry == null) return null;
        return HexActions.REGISTRY.get(entry.key())
            .filter(action -> action.is(HexTags.Actions.PER_WORLD_PATTERN))
            .map(action -> action.key().identifier()).orElse(null);
    }
}
