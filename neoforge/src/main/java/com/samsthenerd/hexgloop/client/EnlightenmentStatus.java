package com.samsthenerd.hexgloop.client;

import at.petrak.hexcasting.api.HexAPI;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

public final class EnlightenmentStatus {
    private EnlightenmentStatus() {}

    public static boolean isLocalPlayerEnlightened(Player player) {
        var minecraft = Minecraft.getInstance();
        var connection = minecraft.getConnection();
        if (minecraft.player != player || connection == null) return false;
        var advancements = connection.getAdvancements();
        var advancement = advancements.tree().get(HexAPI.modLoc("enlightenment"));
        if (advancement == null) return false;
        var progress = advancements.progress().get(advancement.holder());
        return progress != null && progress.isDone();
    }
}
