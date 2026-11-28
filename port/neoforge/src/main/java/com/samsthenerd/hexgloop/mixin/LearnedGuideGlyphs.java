package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.iota.PatternIota;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import com.klikli_dev.modonomicon.book.page.BookTextPage;
import com.klikli_dev.modonomicon.client.gui.book.entry.BookEntryScreen;
import com.klikli_dev.modonomicon.client.render.page.BookTextPageRenderer;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.mojang.blaze3d.platform.InputConstants;
import com.samsthenerd.hexgloop.book.GreatBook;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "at.petrak.hexcasting.interop.modonomicon.HexGuidePageRenderer", remap = false)
abstract class LearnedGuideGlyphs extends BookTextPageRenderer {
    @Unique private Identifier hexgloop$greatAction;

    protected LearnedGuideGlyphs(BookTextPage page) {
        super(page);
    }

    @WrapOperation(method = "renderPatterns", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/core/Holder$Reference;is(Lnet/minecraft/tags/TagKey;)Z"))
    private boolean hexgloop$showLearnedStrokeOrder(Holder.Reference<ActionRegistryEntry> action,
        TagKey<ActionRegistryEntry> tag, Operation<Boolean> original, @Share("hexgloop$glyph") LocalRef<HexPattern> glyph) {
        boolean great = original.call(action, tag);
        hexgloop$greatAction = great ? action.key().identifier() : null;
        var learned = great ? GreatBook.learned(mc.player, hexgloop$greatAction) : null;
        glyph.set(learned);
        return great && learned == null;
    }

    @ModifyExpressionValue(method = "renderPatterns", at = @At(value = "INVOKE",
        target = "Lat/petrak/hexcasting/api/casting/ActionRegistryEntry;prototype()Lat/petrak/hexcasting/api/casting/math/HexPattern;"))
    private HexPattern hexgloop$displayLearnedGlyph(HexPattern prototype, @Share("hexgloop$glyph") LocalRef<HexPattern> glyph) {
        var learned = glyph.get();
        return learned == null ? prototype : learned;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (hexgloop$greatAction != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT
            && event.x() >= 0 && event.x() < BookEntryScreen.PAGE_WIDTH && event.y() >= 11 && event.y() < 73) {
            var learned = GreatBook.learned(mc.player, hexgloop$greatAction);
            if (learned != null) {
                mc.keyboardHandler.setClipboard(new PatternIota(learned).display().getString());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
