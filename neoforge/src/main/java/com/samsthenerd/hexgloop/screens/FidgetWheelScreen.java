package com.samsthenerd.hexgloop.screens;

import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import com.samsthenerd.hexgloop.items.ItemFidget;
import com.samsthenerd.hexgloop.misc.wnboi.LabelProvider;
import com.samsthenerd.wnboi.screen.SpokeRenderer;
import com.samsthenerd.wnboi.utils.RenderUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FidgetWheelScreen extends IotaWheelScreen {
    private static final String[] NUMBERS = {"aqaaw","aqaawa","aqaawaw","aqaawaa","aqaaed","aqaaqw"};
    private static final int[] RAINBOW_DARK = {0xff990001,0xff8c3d00,0xff8a8c00,0xff218c00,0xff00678b,0xff4d008c};
    private static final int[] RAINBOW_MID = {0xffcc1413,0xffca825b,0xffc5c20e,0xff50b011,0xff3269d2,0xff8800cf};
    private static final int[] RAINBOW_LIGHT = {0xffff6060,0xffffa248,0xffffff5b,0xff5afe73,0xff4187f8,0xffb55af9};
    private final ItemFidget.Style style;

    public FidgetWheelScreen(LabelProvider labels, Screen oldScreen, KeyMapping key, ItemFidget.Style style) {
        super(Component.translatable("hexgloop.wheel.fidget"), labels, oldScreen, key);
        this.style = style;
        tooltipTickDelay = 5;
    }

    @Override protected void initConsts() {
        super.initConsts();
        angleOffset = style.startAngle;
    }

    @Override protected SpokeRenderer genSpokeRenderer(double x, double y, double radius, int sections, int index) {
        return new FidgetSpokeRenderer(x, y, radius, sections, index)
            .setGap(gap).setInnerRadius(lowerBoundRadius).setAngleOffset(angleOffset);
    }

    private final class FidgetSpokeRenderer extends IotaSpokeRenderer {
        FidgetSpokeRenderer(double x, double y, double radius, int sections, int index) {
            super(x, y, radius, sections, index);
            curveOptions = RenderUtils.buildCurveOptions(0, 5, false, false);
        }

        private boolean current() { return labels.currentSlot() == index+1; }

        @Override public int getColorFill(int vertex, int outer, int inner, boolean inside) {
            if (style == ItemFidget.Style.RAINBOW)
                return 0xc0000000 | ((current() ? RAINBOW_MID[index] : RAINBOW_LIGHT[index]) & 0xffffff);
            return current() ? style.selected : style.fill;
        }

        @Override public int getColorOutline(int vertex) {
            if (style == ItemFidget.Style.RAINBOW) return current() ? RAINBOW_DARK[index] : RAINBOW_MID[index];
            return current() ? style.selectedStroke : style.stroke;
        }

        @Override public void render(GuiGraphicsExtractor graphics, int x, int y, float ticks) {
            if (style == ItemFidget.Style.PEN) {
                boolean curved = current() || isSelected;
                curveOptions = RenderUtils.buildCurveOptions(curved ? 1 : 0, curved ? 1 : 0, false, false);
                numDivisions = curved ? 2 : 10;
            }
            super.render(graphics, x, y, ticks);
        }

        @Override public void renderLabel(GuiGraphicsExtractor graphics, int x, int y, float ticks) {
            var name = labels.getName(index);
            if (name != null) { labelText = name; renderTextLabel(graphics, x, y, ticks); return; }
            var pattern = style == ItemFidget.Style.RAINBOW && index == 0
                ? HexPattern.fromAngleString("dewdeqawwqwwedwewdweqaqedaqw", HexDir.EAST, false)
                : HexPattern.fromAngleString(NUMBERS[index], HexDir.SOUTH_EAST, false);
            pattern(graphics, pattern, getColorOutline(0));
        }
    }
}
