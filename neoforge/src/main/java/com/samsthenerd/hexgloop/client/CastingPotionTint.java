package com.samsthenerd.hexgloop.client;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.items.CastingPotion;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public record CastingPotionTint(int section) implements ItemTintSource {
    public static final MapCodec<CastingPotionTint> CODEC =
            Codec.intRange(0, 3).fieldOf("section").xmap(CastingPotionTint::new, CastingPotionTint::section);

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity user) {
        var pigment = CastingPotion.brewedPigment(stack);
        if (pigment == null) return 0xffffffff;
        return pigment.getColorProvider().getColor(level == null ? 0 : level.getGameTime(), new Vec3(5.0 * section, 0, 0));
    }

    @Override
    public MapCodec<CastingPotionTint> type() {
        return CODEC;
    }

    @SubscribeEvent
    public static void register(RegisterColorHandlersEvent.ItemTintSources event) {
        event.register(Identifier.fromNamespaceAndPath(HexGloop.ID, "casting_potion"), CODEC);
    }
}
