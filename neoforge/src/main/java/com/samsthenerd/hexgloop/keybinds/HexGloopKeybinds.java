package com.samsthenerd.hexgloop.keybinds;

import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import at.petrak.hexcasting.forge.network.MsgGuideVisibilityS2C;
import at.petrak.hexcasting.interop.modonomicon.HexGuideClient;
import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import at.petrak.hexcasting.interop.modonomicon.HexSearchHistory;
import com.klikli_dev.modonomicon.client.gui.BookGuiManager;
import com.klikli_dev.modonomicon.client.gui.book.BookAddress;
import com.klikli_dev.modonomicon.data.BookDataManager;
import com.mojang.blaze3d.platform.InputConstants;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.items.ItemFidget;
import com.samsthenerd.hexgloop.network.OpenCastingGrid;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import com.samsthenerd.hexgloop.misc.wnboi.LabelProvider;
import com.samsthenerd.hexgloop.misc.wnboi.WheelSelection;
import com.samsthenerd.hexgloop.screens.FidgetWheelScreen;
import com.samsthenerd.hexgloop.screens.IotaWheelScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class HexGloopKeybinds {
    private HexGloopKeybinds() {}

    private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(HexGloop.id("wheels"));
    private static final KeyMapping CASTING_RING = new KeyMapping("key.hexgloop.casting_ring",
            InputConstants.Type.KEYBOARD, InputConstants.KEY_G, CATEGORY);

    private static final KeyMapping OPEN_HEX_BOOK = new KeyMapping("key.hexgloop.open_hex_book",
        InputConstants.Type.KEYBOARD, InputConstants.KEY_N, CATEGORY);

    @SubscribeEvent static void register(RegisterKeyMappingsEvent event) {
        if (ModList.get().isLoaded("wnboi")) event.register(Wheels.KEY);
        if (ModList.get().isLoaded("curios")) event.register(CASTING_RING);
        if (ModList.get().isLoaded("modonomicon")) event.register(OPEN_HEX_BOOK);
    }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        if (ModList.get().isLoaded("wnboi")) Wheels.open();
        if (ModList.get().isLoaded("curios") && CASTING_RING.consumeClick()) {
            var client = Minecraft.getInstance();
            if (client.gui.screen() == null && OpenCastingGrid.canUseRing(client.player)) {
                ClientPacketDistributor.sendToServer(new OpenCastingGrid(client.player.isShiftKeyDown()));
            }
        }
    }

    @SubscribeEvent static void openNotebook(ScreenEvent.KeyPressed.Pre event) {
        if (!(event.getScreen() instanceof GuiSpellcasting) || !OPEN_HEX_BOOK.matches(event.getKeyEvent())
            || !ModList.get().isLoaded("modonomicon")) return;
        if (Notebook.open()) event.setCanceled(true);
    }

    private static class Notebook {
        static boolean open() {
            var books = BookDataManager.get();
            if (!MsgGuideVisibilityS2C.isSynced() || !books.areBooksBuilt()) return false;
            var book = books.getBook(HexModonomicon.BOOK_ID);
            if (book == null || book.hasBuildFailed()) return false;
            var saved = HexGuideClient.savedReadingAddress(book);
            HexSearchHistory.startReadingSession();
            BookGuiManager.get().openBook(saved == null
                ? BookAddress.ignoreSaved(book.getId(), null, null, -1)
                : saved);
            return true;
        }
    }

    private static class Wheels {
        static final KeyMapping KEY = new KeyMapping("key.hexgloop.open_iota_wheel",
            InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY);

        static void open() {
            var client = Minecraft.getInstance();
            if (!KEY.consumeClick() || client.player == null || client.gui.screen() != null) return;
            var hand = client.player.getMainHandItem();
            boolean main = WheelSelection.slots(hand) > 0;
            var stack = main ? hand : client.player.getOffhandItem();
            if (WheelSelection.slots(stack) == 0 || WheelSelection.identity(stack) == null) return;
            var labels = new LabelProvider(stack, main);
            client.gui.setScreen(stack.getItem() instanceof ItemFidget fidget
                ? new FidgetWheelScreen(labels, null, KEY, fidget.style())
                : new IotaWheelScreen(labels, null, KEY));
        }
    }
}
