package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.casting.iota.IotaType;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.ValueInput;

import java.util.List;

public final class MindOrchard {
    private static final String VALUES = "hexgloop:minds_orchard";
    private static final String LEGACY_VALUES = "mindsorchard";
    private static final String RETAINED_LEGACY = "hexgloop:legacy_minds_orchard";
    private static final Codec<List<Double>> CODEC = Codec.DOUBLE.listOf(1, IotaType.MAX_SERIALIZATION_TOTAL - 1);
    private static final List<Double> DEFAULT = List.of(0d);

    private MindOrchard() {}

    public static List<Double> values(ServerPlayer player) {
        return player.getPersistentData().read(VALUES, CODEC).orElse(DEFAULT);
    }

    public static void select(ServerPlayer player, int page) {
        player.getPersistentData().store(VALUES, CODEC, List.of((double) page));
    }

    public static void readLegacy(ServerPlayer player, ValueInput input) {
        var saved = player.getPersistentData();
        if (saved.contains(VALUES) || saved.contains(RETAINED_LEGACY)) return;
        input.read(LEGACY_VALUES, Codec.PASSTHROUGH).ifPresent(legacy -> {
            var raw = legacy.convert(NbtOps.INSTANCE).getValue();
            CODEC.parse(NbtOps.INSTANCE, raw).result().ifPresentOrElse(
                recognized -> saved.store(VALUES, CODEC, recognized),
                () -> saved.put(RETAINED_LEGACY, raw.copy()));
        });
    }
}
