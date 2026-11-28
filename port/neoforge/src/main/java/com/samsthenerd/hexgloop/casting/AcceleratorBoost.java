package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType;
import at.petrak.hexcasting.api.misc.MediaConstants;
import com.mojang.serialization.Codec;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public final class AcceleratorBoost {
    private static final int LIFETIME = 10;
    private static final int BASE_SPEED = 5; // Speed measured in fifths of the native speed.
    private static final DeferredRegister<ImageComponentType<?>> COMPONENTS =
        DeferredRegister.create(HexRegistries.IMAGE_COMPONENT, HexGloop.ID);
    private static final DeferredHolder<ImageComponentType<?>, ImageComponentType<List<Integer>>> BOOSTS =
        COMPONENTS.register("accelerator_boosts", () -> new ImageComponentType<>(
            Codec.intRange(0, LIFETIME - 1).listOf(1, LIFETIME),
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(LIFETIME)), false));

    private AcceleratorBoost() {}

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }

    public static CastingImage age(CastingImage image) {
        var boosts = image.getComponent(BOOSTS.get());
        if (boosts == null) return image;
        var aged = boosts.stream().map(age -> age + 1).filter(age -> age < LIFETIME).toList();
        return aged.isEmpty() ? image.withoutComponent(BOOSTS.get()) : image.withComponent(BOOSTS.get(), aged);
    }

    public static CastingImage add(CastingImage image, CircleCastEnv env) {
        var boosts = new ArrayList<Integer>();
        boosts.add(0);
        var previous = image.getComponent(BOOSTS.get());
        if (previous != null) boosts.addAll(previous);
        int speed = speed(boosts);
        long cost = MediaConstants.DUST_UNIT * (speed - BASE_SPEED) / BASE_SPEED
            + MediaConstants.SHARD_UNIT * ((speed - 3 * BASE_SPEED) / BASE_SPEED);
        var impetus = env.getImpetus();
        if (impetus != null && impetus.getMedia() > 0) {
            env.extractMediaEnvironment(Math.min(cost, impetus.getMedia()), false);
        }
        return image.withComponent(BOOSTS.get(), List.copyOf(boosts));
    }

    /** Negative delay requests another step in this server tick. */
    public static int delay(CastingImage image, int baseDelay) {
        var boosts = image.getComponent(BOOSTS.get());
        if (boosts == null) return baseDelay;
        if (boosts.getFirst() == 0) return -1;
        return (int) Math.round(baseDelay * (double) BASE_SPEED / speed(boosts));
    }

    private static int speed(List<Integer> boosts) {
        return BASE_SPEED + boosts.stream().mapToInt(age -> LIFETIME - age).sum();
    }
}
