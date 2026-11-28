package com.samsthenerd.hexgloop.casting;

import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.level.storage.LevelResource;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class TruenameVersions extends SavedData {
    private static final Codec<Map<UUID, UUID>> LOCKS = Codec.unboundedMap(UUIDUtil.STRING_CODEC, UUIDUtil.STRING_CODEC);
    private static final Codec<TruenameVersions> CODEC = LOCKS.fieldOf("lockMap").codec()
        .xmap(TruenameVersions::new, state -> state.versions);
    private static final SavedDataType<TruenameVersions> TYPE = new SavedDataType<>(
        HexGloop.id("truename_versions"), level -> readLegacy(level.getServer()), level -> CODEC);
    private final Map<UUID, UUID> versions;

    private TruenameVersions(Map<UUID, UUID> versions) {
        this.versions = new HashMap<>(versions);
    }

    public static void renew(ServerPlayer player) {
        var data = get(player.level());
        data.versions.put(player.getUUID(), UUID.randomUUID());
        data.setDirty();
    }

    public static @Nullable UUID version(ServerLevel world, UUID player) {
        return get(world).versions.get(player);
    }

    public static boolean valid(ServerLevel world, UUID player, @Nullable UUID version) {
        var current = version(world, player);
        return current == null || current.equals(version);
    }

    private static TruenameVersions get(ServerLevel world) {
        return world.getServer().overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    private static TruenameVersions readLegacy(MinecraftServer server) {
        var path = server.getWorldPath(LevelResource.ROOT).resolve("data/hexgloop_truename_lock_state.dat");
        if (Files.isRegularFile(path)) {
            try {
                var root = NbtIo.readCompressed(path, NbtAccounter.create(2_000_000));
                var decoded = root.getCompoundOrEmpty("data").read("lockMap", LOCKS);
                if (decoded.isPresent()) {
                    var migrated = new TruenameVersions(decoded.get());
                    migrated.setDirty();
                    return migrated;
                }
            } catch (IOException failure) {
                LogUtils.getLogger().warn("Could not read original Truename versions", failure);
            }
        }
        return new TruenameVersions(Map.of());
    }
}
