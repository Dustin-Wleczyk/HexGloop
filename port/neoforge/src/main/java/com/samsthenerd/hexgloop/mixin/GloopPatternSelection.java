package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.ActionRegistryEntry;
import at.petrak.hexcasting.api.casting.CastingRegistries;
import at.petrak.hexcasting.api.casting.PatternShapeMatch;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.math.HexDir;
import at.petrak.hexcasting.api.casting.math.HexPattern;
import at.petrak.hexcasting.common.casting.PatternRegistryManifest;
import com.samsthenerd.hexgloop.casting.FocalJewelry;
import com.samsthenerd.hexgloop.items.InventortyCastEnv;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PatternRegistryManifest.class, remap = false)
abstract class GloopPatternSelection {
    @Unique private static final HexPattern HEXGLOOP_ITEM_TYPE_DRAWING =
            HexPattern.fromAngleString("qwaeawqaqded", HexDir.NORTH_EAST);
    @Unique private static final ResourceKey<ActionRegistryEntry> HEXGLOOP_ITEM_TYPE =
            ResourceKey.create(HexRegistries.ACTION, Identifier.parse("hexgloop:torty_get_type"));
    @Unique private static final ResourceKey<ActionRegistryEntry> HEXGLOOP_DEEP_SIZE =
            ResourceKey.create(HexRegistries.ACTION, Identifier.parse("ephemera:getstacksizedeep"));

    @Unique private static final HexPattern PENDANT_WRITE_DRAWING =
            HexPattern.fromAngleString("wadeeeeeq", HexDir.SOUTH_EAST);
    @Unique private static final ResourceKey<ActionRegistryEntry> PENDANT_WRITE =
            ResourceKey.create(HexRegistries.ACTION, Identifier.parse("hexgloop:write_pendant"));
    @Unique private static final ResourceKey<ActionRegistryEntry> ACOSH =
            ResourceKey.create(HexRegistries.ACTION, Identifier.parse("complexhex:acosh"));

    @Inject(method = "matchPattern", at = @At("HEAD"), cancellable = true)
    private static void hexgloop$selectContextualDrawing(HexPattern pattern, CastingEnvironment env,
            CallbackInfoReturnable<PatternShapeMatch> result) {
        var drawing = pattern.getSignature();
        boolean inventoryDrawing = drawing.equals(HEXGLOOP_ITEM_TYPE_DRAWING.getSignature());
        boolean pendantDrawing = drawing.equals(PENDANT_WRITE_DRAWING.getSignature());
        if (!inventoryDrawing && !pendantDrawing) return;
        var actions = CastingRegistries.active().actions().get();
        if (inventoryDrawing && actions.get(HEXGLOOP_ITEM_TYPE).isPresent() && actions.get(HEXGLOOP_DEEP_SIZE).isPresent()) {
            var action = env instanceof InventortyCastEnv ? HEXGLOOP_ITEM_TYPE : HEXGLOOP_DEEP_SIZE;
            result.setReturnValue(new PatternShapeMatch.Normal(action));
        }
        if (pendantDrawing && actions.get(PENDANT_WRITE).isPresent() && actions.get(ACOSH).isPresent()) {
            var action = FocalJewelry.hasWornPendant(env) ? PENDANT_WRITE : ACOSH;
            result.setReturnValue(new PatternShapeMatch.Normal(action));
        }
    }
}
