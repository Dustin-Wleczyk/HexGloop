package com.samsthenerd.hexgloop.client;

import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.client.gui.PatternTooltipComponent;
import at.petrak.hexcasting.client.render.GuiPatternMesh;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternMesh;
import at.petrak.hexcasting.client.render.PatternRenderer;
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.items.PatternScript;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public record ScriptTooltip(PatternScript.Preview preview) implements ClientTooltipComponent {
    private static final int SIZE = 128;

    @SubscribeEvent
    public static void register(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(PatternScript.Preview.class, ScriptTooltip::new);
    }

    @SubscribeEvent
    public static void registerModelCondition(RegisterConditionalItemModelPropertyEvent event) {
        event.register(HexGloop.id("has_written_pattern"), WrittenPattern.CODEC);
    }

    private record WrittenPattern() implements ConditionalItemModelProperty {
        private static final MapCodec<WrittenPattern> CODEC = MapCodec.unit(new WrittenPattern());

        @Override
        public boolean get(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner,
                           int seed, ItemDisplayContext displayContext) {
            return stack.getItem() instanceof IotaHolderItem holder && holder.readIota(stack) != null;
        }

        @Override
        public MapCodec<WrittenPattern> type() {
            return CODEC;
        }
    }

    @Override
    public int getWidth(Font font) {
        return SIZE;
    }

    @Override
    public int getHeight(Font font) {
        return SIZE;
    }

    @Override
    public void extractImage(Font font, int x, int y, int width, int height, GuiGraphicsExtractor graphics) {
        var patterns = preview.patterns();
        int columns = (int) Math.ceil(Math.sqrt(patterns.size()));
        int rows = (patterns.size() + columns - 1) / columns;
        float cell = SIZE * 0.8f / columns;
        float left = x + (SIZE - columns * cell) / 2;
        float top = y + (SIZE - rows * cell) / 2;
        graphics.blit(RenderPipelines.GUI_TEXTURED, PatternTooltipComponent.ANCIENT_BG,
            x, y, 0, 0, SIZE, SIZE, 48, 48, 48, 48);
        var color = PatternRenderer.shouldDoStrokeGradient() ? PatternColors.DEFAULT_GRADIENT_COLOR : PatternColors.DEFAULT_PATTERN_COLOR;
        for (int index = 0; index < patterns.size(); index++) {
            graphics.pose().pushMatrix();
            graphics.pose().translate(left + (index % columns) * cell, top + (index / columns) * cell);
            graphics.pose().scale(cell, cell);
            var mesh = new PatternMesh();
            PatternRenderer.renderPattern(patterns.get(index), new PoseStack(), WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS,
                color.withDots(true, true), 0, 512, mesh, GuiPatternMesh.controlDown());
            GuiPatternMesh.submit(graphics, mesh);
            graphics.pose().popMatrix();
        }
    }
}
