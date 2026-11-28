package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironmentComponent;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public record SentinelBedAmbit(CastingEnvironment environment) implements CastingEnvironmentComponent.IsVecInRange {
    private static final Key<SentinelBedAmbit> KEY = new Key<>() {};

    public static void register() {
        CastingEnvironment.addCreateEventListener((environment, image) -> {
            if (environment.getCastingEntity() instanceof ServerPlayer) {
                environment.addExtension(new SentinelBedAmbit(environment));
            }
        });
    }

    @Override
    public Key<SentinelBedAmbit> getKey() {
        return KEY;
    }

    @Override
    public boolean onIsVecInRange(Vec3 point, boolean inRange) {
        if (inRange) return true;
        var pos = BlockPos.containing(point);
        var world = environment.getWorld();
        var chunk = world.getChunkSource().getChunkNow(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()));
        return chunk != null && chunk.getBlockState(pos).is(HexGloop.SENTINEL_BED.get());
    }
}
