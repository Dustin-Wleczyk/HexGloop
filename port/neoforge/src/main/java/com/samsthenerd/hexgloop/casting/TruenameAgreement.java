package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class TruenameAgreement extends SavedData {
    private static final Codec<TruenameAgreement> CODEC = UUIDUtil.STRING_CODEC.listOf()
        .fieldOf("agreedPlayers").codec().xmap(TruenameAgreement::new, state -> state.agreed.stream().sorted().toList());
    private static final SavedDataType<TruenameAgreement> TYPE = new SavedDataType<>(
        HexGloop.id("truename_acknowledgements"), level -> readLegacy(level.getServer()), level -> CODEC);
    private final Set<UUID> agreed;

    private TruenameAgreement(java.util.Collection<UUID> players) {
        agreed = new HashSet<>(players);
    }

    public static void toggle(ServerPlayer player) {
        var state = get(player.level().getServer());
        var id = player.getUUID();
        if (!state.agreed.add(id)) state.agreed.remove(id);
        state.setDirty();
    }

    public static void warnAfterWrite(ServerPlayer player, Iota value) {
        if (value instanceof EntityIota reference && reference.getEntityId().equals(player.getUUID())
            && !get(player.level().getServer()).agreed.contains(player.getUUID())) {
            player.sendSystemMessage(Component.translatable("hexgloop.truename_eula"));
        }
    }

    private static TruenameAgreement get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static TruenameAgreement readLegacy(MinecraftServer server) {
        var path = server.getWorldPath(LevelResource.ROOT).resolve("data/hexgloop_truename_eula_state.dat");
        if (Files.isRegularFile(path)) {
            try {
                var root = NbtIo.readCompressed(path, NbtAccounter.create(2_000_000));
                var decoded = root.getCompoundOrEmpty("data").read("agreedPlayers", UUIDUtil.STRING_CODEC.listOf());
                if (decoded.isPresent()) {
                    var migrated = new TruenameAgreement(decoded.get());
                    migrated.setDirty();
                    return migrated;
                }
            } catch (IOException failure) {
                LogUtils.getLogger().warn("Could not read original Truename acknowledgements", failure);
            }
        }
        return new TruenameAgreement(Set.of());
    }
}
