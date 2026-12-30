package com.samsthenerd.hexgloop.book;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.api.mod.HexTags;
import at.petrak.hexcasting.common.entities.EntityWallScroll;
import at.petrak.hexcasting.common.lib.HexItems;
import at.petrak.hexcasting.common.lib.hex.HexActions;
import com.mojang.serialization.JsonOps;
import com.klikli_dev.modonomicon.book.PageDisplayMode;
import com.klikli_dev.modonomicon.book.entries.BookContentEntry;
import com.klikli_dev.modonomicon.book.page.BookPage;
import com.klikli_dev.modonomicon.bookstate.BookServices;
import com.klikli_dev.modonomicon.bookstate.BookVisualStateManager;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.samsthenerd.hexgloop.network.ScrollPatternUpdate;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public final class NotebookScrollCopy {
    private static final Identifier BOOK_ID = Identifier.parse("hexcasting:thehexbook");
    private static final Identifier PATTERN_PAGE = Identifier.parse("hexcasting:pattern");

    private NotebookScrollCopy() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, NotebookScrollCopy::interact);
    }

    private static void interact(PlayerInteractEvent.EntityInteract event) {
        var player = event.getEntity();
        var hand = event.getHand();
        if (!(event.getTarget() instanceof EntityWallScroll scroll) || !ScrollPatternUpdate.canWrite(scroll)
            || !player.getItemInHand(hand).is(HexItems.GUIDEBOOK.get())
            || !player.isAlive() || player.isSpectator() || !player.getAbilities().mayBuild
            || !player.isWithinEntityInteractionRange(scroll, 0) || !player.hasLineOfSight(scroll)
            || !player.level().mayInteract(player, scroll.getPos())) return;

        var pattern = selectedPattern(player, hand);
        if (pattern == null) return;
        if (player instanceof ServerPlayer) {
            ScrollPatternUpdate.apply(scroll, pattern);
            PacketDistributor.sendToPlayersTrackingEntity(scroll, new ScrollPatternUpdate(scroll.getId(), scroll.getUUID(), pattern));
        }
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
    }

    @Nullable
    private static HexPattern selectedPattern(Player player, InteractionHand hand) {
        var book = BookDataManager.get().getBook(BOOK_ID);
        if (book == null || book.hasBuildFailed()) return null;
        var state = BookVisualStateManager.get().getBookStateFor(player, book);
        if (state.openCategory == null) return null;
        var category = book.getCategory(state.openCategory);
        var categoryState = state.categoryStates.get(state.openCategory);
        var visibility = BookServices.visibility();
        if (category == null || categoryState == null || categoryState.openEntry == null
            || !visibility.isVisible(player, category)) return null;
        if (!(book.getEntry(categoryState.openEntry) instanceof BookContentEntry entry)
            || entry.getCategory() != category || !visibility.isAccessible(player, entry)) return null;
        var entryState = categoryState.entryStates.get(entry.getId());
        if (entryState == null) return null;
        var pages = entry.getUnlockedPagesFor(player);
        int left = entryState.openPagesIndex;
        if (left < 0 || left >= pages.size()) return null;
        var first = patternOf(player, pages.get(left));
        if (book.getPageDisplayMode() == PageDisplayMode.SINGLE_PAGE || left + 1 >= pages.size()) return first;
        if (hand == InteractionHand.OFF_HAND && first != null) return first;
        var second = patternOf(player, pages.get(left + 1));
        return second == null ? first : second;
    }

    @Nullable
    private static HexPattern patternOf(Player player, BookPage page) {
        if (!PATTERN_PAGE.equals(page.getType()) || !BookServices.visibility().isAccessible(player, page)) return null;
        var ops = player.registryAccess().createSerializationContext(JsonOps.INSTANCE);
        var encoded = BookPage.CODEC.encodeStart(ops, page).result();
        if (encoded.isEmpty()) return null;
        var data = encoded.get().getAsJsonObject();
        if (!data.has("op_id")) return null;
        var id = Identifier.parse(data.get("op_id").getAsString());
        return HexActions.REGISTRY.get(id).map(action -> action.is(HexTags.Actions.PER_WORLD_PATTERN)
            ? GreatBook.learned(player, id) : action.value().prototype()).orElse(null);
    }
}
