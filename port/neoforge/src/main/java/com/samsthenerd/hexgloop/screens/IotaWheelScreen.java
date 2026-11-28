package com.samsthenerd.hexgloop.screens;

import com.mojang.blaze3d.vertex.PoseStack;
import com.samsthenerd.hexgloop.misc.wnboi.LabelProvider;
import com.samsthenerd.hexgloop.misc.wnboi.WheelLabel;
import com.samsthenerd.wnboi.screen.AbstractContextWheelScreen;
import com.samsthenerd.wnboi.screen.SpokeRenderer;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.client.render.GuiPatternMesh;
import at.petrak.hexcasting.client.render.PatternColors;
import at.petrak.hexcasting.client.render.PatternMesh;
import at.petrak.hexcasting.client.render.PatternRenderer;
import at.petrak.hexcasting.client.render.WorldlyPatternRenderHelpers;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import java.util.ArrayList;

public class IotaWheelScreen extends AbstractContextWheelScreen {
    protected final LabelProvider labels;
    private final Screen oldScreen;
    private int pageStart;

    public IotaWheelScreen(LabelProvider labels, Screen oldScreen, KeyMapping binding) {
        this(Component.translatable("hexgloop.wheel.iota"), labels, oldScreen, binding);
    }

    protected IotaWheelScreen(Component title, LabelProvider labels, Screen oldScreen, KeyMapping binding) {
        super(title, labels.perPage());
        this.labels = labels;
        this.oldScreen = oldScreen;
        keyBinding = binding;
        requireKeydown = true;
        tooltipTickDelay = 2;
    }

    @Override protected void initConsts() {
        centerX = width / 2.0;
        centerY = height / 2.0;
        outerRadius = height * 0.3;
        upperBoundRadius = outerRadius * 1.1;
        lowerBoundRadius = outerRadius * 0.35;
        angleOffset = Math.PI / 2 + Math.PI / numSections;
    }

    @Override protected void init() {
        pageStart = Math.max(0, labels.currentSlot() - 1) / 8 * 8;
        numSections = Math.min(labels.getCount() - pageStart, 8);
        super.init();
    }

    @Override public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (vertical == 0 || labels.getCount() <= 8) return super.mouseScrolled(x, y, horizontal, vertical);
        int last = (labels.getCount() - 1) / 8 * 8;
        pageStart = Math.clamp(pageStart + (vertical < 0 ? 8 : -8), 0, last);
        numSections = Math.min(labels.getCount() - pageStart, 8);
        selectedSection = -1;
        addAllSections();
        return true;
    }

    @Override public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        if (labels.getCount() > 8) {
            var font = Minecraft.getInstance().font;
            var range = Component.translatable("hexgloop.wheel.pages", pageStart + 1, pageStart + numSections);
            graphics.text(font, range, width / 2 - font.width(range) / 2, (int) (centerY + outerRadius + 10), 0xffffffff);
        }
    }

    @Override public void onClose() { Minecraft.getInstance().gui.setScreen(oldScreen); }

    @Override public void tick() {
        if (!labels.stillHeld()) onClose();
    }

    @Override public void triggerSpoke(int index) {
        selectedSection = -1;
        labels.toSlot(pageStart + index);
    }

    @Override protected SpokeRenderer genSpokeRenderer(double x, double y, double radius, int sections, int index) {
        return new IotaSpokeRenderer(x, y, radius, sections, index)
            .setGap(gap).setInnerRadius(lowerBoundRadius).setAngleOffset(angleOffset);
    }

    @Override protected void doRenderTooltip(GuiGraphicsExtractor graphics, int x, int y) {
        int slot = pageStart + selectedSection;
        var iota = labels.iota(slot);
        var name = labels.getName(slot);
        var label = labels.getLabel(slot);
        var lines = new ArrayList<Component>();
        if (label != null) lines.add(label.description());
        if (name != null) lines.add(name);
        if (iota != null) lines.add(iota.display());
        graphics.setTooltipForNextFrame(Minecraft.getInstance().font, lines.stream().map(Component::getVisualOrderText).toList(), x, y);
    }

    protected class IotaSpokeRenderer extends SpokeRenderer {
        protected final int index;
        private WheelLabel lastLabel;
        private Entity preview;
        IotaSpokeRenderer(double x, double y, double radius, int sections, int index) {
            super(x, y, radius, sections, index);
            this.index = index;
            outerOutlineWeight = innerOutlineWeight = 1;
        }

        @Override public int getColorFill(int v, int outer, int inner, boolean inside) {
            return labels.currentSlot() == pageStart + index + 1 || isSelected ? 0xc08e67b5 : 0xb0554268;
        }

        @Override public void renderLabel(GuiGraphicsExtractor graphics, int x, int y, float ticks) {
            int slot = pageStart + index;
            var label = labels.getLabel(slot);
            if (label != null) {
                if (label.pattern().isPresent()) {
                    pattern(graphics, label.pattern().get(), 0xffffffff);
                    return;
                }
                if (label.item().isPresent()) {
                    labelItemStack = label.item().get();
                    renderItemLabel(graphics, x, y, ticks);
                    return;
                }
                if (label.entityType().isPresent()) {
                    var level = Minecraft.getInstance().level;
                    if (level != null && label.player().isPresent()) {
                        preview = level.getPlayerByUUID(label.player().get());
                    } else if (level != null && label != lastLabel) {
                        preview = BuiltInRegistries.ENTITY_TYPE.getOptional(label.entityType().get())
                            .map(type -> type.create(level, EntitySpawnReason.LOAD)).orElse(null);
                    }
                    lastLabel = label;
                    if (preview != null) {
                        labelEntity = preview;
                        renderEntityLabel(graphics, x, y, ticks);
                        return;
                    }
                }
                labelText = label.description();
            } else {
                var iota = labels.iota(slot);
                var name = labels.getName(slot);
                if (name != null) labelText = name;
                else if (iota != null) labelText = iota.display();
                else labelText = Component.literal(Integer.toString(slot + 1));
            }
            renderTextLabel(graphics, x, y, ticks);
        }

        protected void pattern(GuiGraphicsExtractor graphics, HexPattern pattern, int color) {
            var mesh = new PatternMesh();
            PatternRenderer.renderPattern(pattern, new PoseStack(), WorldlyPatternRenderHelpers.READABLE_SCROLL_SETTINGS,
                PatternColors.singleStroke(color), 0, 512, mesh, false);
            float x = (float)(originX + offsetX + Math.cos(midAngle) * outerRadius * 0.62);
            float y = (float)(originY + offsetY + Math.sin(midAngle) * outerRadius * 0.62);
            var pose = graphics.pose();
            pose.pushMatrix();
            try {
                pose.translate(x - 8, y - 8);
                pose.scale(16);
                GuiPatternMesh.submit(graphics, mesh);
            } finally {
                pose.popMatrix();
            }
        }
    }
}
