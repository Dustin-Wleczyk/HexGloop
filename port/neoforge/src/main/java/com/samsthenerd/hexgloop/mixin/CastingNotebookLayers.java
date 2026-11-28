package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.client.gui.GuiSpellcasting;
import at.petrak.hexcasting.interop.modonomicon.HexModonomicon;
import com.klikli_dev.modonomicon.client.gui.book.BookParentScreen;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.klikli_dev.modonomicon.client.gui.BookGuiManager", remap = false)
public abstract class CastingNotebookLayers {
    @WrapOperation(method = "openBookInIndexMode", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/Minecraft;setScreenAndShow(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private void hexgloop$keepCastingUnderNotebook(Minecraft client, Screen screen, Operation<Void> original) {
        if (screen instanceof BookParentScreen parent && parent.getBook().getId().equals(HexModonomicon.BOOK_ID)
            && client.gui.screen() instanceof GuiSpellcasting) {
            client.gui.pushScreenLayer(screen);
        } else {
            original.call(client, screen);
        }
    }

    @WrapOperation(method = "closeParentScreen", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/client/Minecraft;setScreenAndShow(Lnet/minecraft/client/gui/screens/Screen;)V"))
    private void hexgloop$resumeCastingAfterNotebook(Minecraft client, Screen screen, Operation<Void> original,
                                                      @Local(argsOnly = true) BookParentScreen parent) {
        if (screen == null && client.gui.screen() instanceof GuiSpellcasting
            && parent.getBook().getId().equals(HexModonomicon.BOOK_ID)) return;
        original.call(client, screen);
    }
}
