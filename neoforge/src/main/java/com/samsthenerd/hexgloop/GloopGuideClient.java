package com.samsthenerd.hexgloop;

import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.items.magic.ItemMediaHolder;
import at.petrak.hexcasting.common.lib.HexItems;
import com.klikli_dev.modonomicon.book.BookTextHolder;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.client.render.page.BookTextPageRenderer;
import com.klikli_dev.modonomicon.client.render.page.PageRendererRegistry;
import com.samsthenerd.hexgloop.recipes.ItemFlayingRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RecipesReceivedEvent;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
final class GloopGuideClient {
    private static RecipeMap recipes = RecipeMap.EMPTY;

    @SubscribeEvent
    static void setup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("modonomicon")) event.enqueueWork(() -> {
            Renderer.register();
            PageRendererRegistry.registerPageRenderer(ItemFlayingGuidePage.ID,
                    page -> new ItemFlayingRenderer((ItemFlayingGuidePage) page));
        });
    }

    @SubscribeEvent
    static void recipes(RecipesReceivedEvent event) {
        if (event.getRecipeTypes().contains(HexGloop.GLOOPING.get())
                || event.getRecipeTypes().contains(HexGloop.ITEM_FLAYING.get())) recipes = event.getRecipeMap();
    }

    @SubscribeEvent
    static void disconnected(ClientPlayerNetworkEvent.LoggingOut event) {
        recipes = RecipeMap.EMPTY;
    }

    private static void drawStack(BookEntryScreen screen, GuiGraphicsExtractor graphics, ItemStack stack,
                                  int x, int y, int mouseX, int mouseY) {
        graphics.item(stack, x, y);
        graphics.itemDecorations(Minecraft.getInstance().font, stack, x, y);
        if (mouseX >= x && mouseX < x + 16 && mouseY >= y && mouseY < y + 16) screen.setTooltipStack(stack);
    }

    private static final class Renderer extends BookTextPageRenderer {
        private static final int PER_BATCH = 10;

        Renderer(GloopGuidePage page) { super(page); }

        static void register() {
            PageRendererRegistry.registerPageRenderer(GloopGuidePage.ID, page -> new Renderer((GloopGuidePage) page));
        }

        @Override public int getTextY() { return 76; }

        @Override
        public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float ticks) {
            super.render(graphics, mouseX, mouseY, ticks);
            var level = Minecraft.getInstance().level;
            if (level == null) return;
            var holder = recipes.byKey(ResourceKey.create(Registries.RECIPE, ((GloopGuidePage) getPage()).recipe()));
            if (holder == null || !(holder.value() instanceof GloopingRecipe recipe)) {
                renderTitle(graphics, new BookTextHolder(Component.translatable("hexgloop.guide.missing_recipe")),
                    false, BookEntryScreen.PAGE_WIDTH / 2, 20);
                return;
            }
            var context = SlotDisplayContext.fromLevel(level);
            var result = new ItemStack(recipe.result());
            renderTitle(graphics, new BookTextHolder(result.getHoverName()), false, BookEntryScreen.PAGE_WIDTH / 2, 0);
            int groups = (recipe.ingredients().size() + PER_BATCH - 1) / PER_BATCH;
            long cycles = level.getGameTime() / 20;
            int group = (int) ((cycles / 3) % groups);
            int start = group * PER_BATCH;
            for (int idx = start; idx < Math.min(start + PER_BATCH, recipe.ingredients().size()); idx++) {
                var ingredient = recipe.ingredients().get(idx);
                var options = ingredient.ingredient().display().resolveForStacks(context);
                if (options.isEmpty()) continue;
                var stack = options.get((int) (cycles % options.size())).copyWithCount(ingredient.count());
                int position = idx - start;
                drawStack(parentScreen, graphics, stack, 8 + 20 * (position % 5), 12 + 18 * (position / 5), mouseX, mouseY);
            }
            drawStack(parentScreen, graphics, result, 48, 49, mouseX, mouseY);
            drawStack(parentScreen, graphics, new ItemStack(HexItems.AMETHYST_DUST.get()), 5, 49, mouseX, mouseY);
            var media = Component.translatable("hexgloop.hexdoc.gloopcipe_media_cost",
                recipe.mediaCost() / MediaConstants.DUST_UNIT).withColor(ItemMediaHolder.HEX_COLOR.getValue());
            renderBookTextHolder(graphics, new BookTextHolder(media), 25, 64, BookEntryScreen.PAGE_WIDTH - 25, 10);
        }

    }

    private static final class ItemFlayingRenderer extends BookTextPageRenderer {
        ItemFlayingRenderer(ItemFlayingGuidePage page) { super(page); }

        @Override public int getTextY() { return 72; }

        @Override
        public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float ticks) {
            super.render(graphics, mouseX, mouseY, ticks);
            var level = Minecraft.getInstance().level;
            if (level == null) return;
            var id = ((ItemFlayingGuidePage) getPage()).recipe();
            var holder = recipes.byKey(ResourceKey.create(Registries.RECIPE, id));
            if (holder == null || !(holder.value() instanceof ItemFlayingRecipe recipe)) {
                renderTitle(graphics, new BookTextHolder(Component.translatable("hexgloop.guide.missing_recipe")),
                        false, BookEntryScreen.PAGE_WIDTH / 2, 20);
                return;
            }
            var result = new ItemStack(recipe.result(), recipe.resultCount());
            renderTitle(graphics, new BookTextHolder(result.getHoverName()), false, BookEntryScreen.PAGE_WIDTH / 2, 0);
            var items = recipe.ingredient().display().resolveForStacks(SlotDisplayContext.fromLevel(level));
            if (!items.isEmpty()) {
                var ingredient = items.get((int) ((level.getGameTime() / 20) % items.size())).copyWithCount(recipe.inCount());
                drawStack(parentScreen, graphics, ingredient, 20, 25, mouseX, mouseY);
            }
            drawStack(parentScreen, graphics, result, BookEntryScreen.PAGE_WIDTH - 34, 25, mouseX, mouseY);
            drawStack(parentScreen, graphics, new ItemStack(HexItems.CHARGED_AMETHYST.get(), 10), 5, 49, mouseX, mouseY);
            renderBookTextHolder(graphics, new BookTextHolder(recipe.villager().getName()),
                    28, 49, BookEntryScreen.PAGE_WIDTH - 28, 10);
        }

    }
}
