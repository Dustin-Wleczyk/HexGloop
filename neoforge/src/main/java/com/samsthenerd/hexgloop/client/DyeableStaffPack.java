package com.samsthenerd.hexgloop.client;

import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class DyeableStaffPack {
    private DyeableStaffPack() {}

    public static void register(AddPackFindersEvent event) {
        event.addPackFinders(HexGloop.id("resourcepacks/dyeablestaffs"), PackType.CLIENT_RESOURCES,
                Component.translatable("pack.hexgloop.dyeable_staffs"), PackSource.BUILT_IN, false, Pack.Position.TOP);
    }
}
