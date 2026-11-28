package com.samsthenerd.hexgloop.casting;

import at.petrak.hexcasting.api.HexRegistries;
import at.petrak.hexcasting.api.casting.eval.env.CircleCastEnv;
import at.petrak.hexcasting.api.casting.eval.vm.CastingImage;
import at.petrak.hexcasting.api.casting.eval.vm.ImageComponentType;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blockentities.SlateChestEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;

public final class GloopyChestLoci {
    private static final DeferredRegister<ImageComponentType<?>> COMPONENTS =
        DeferredRegister.create(HexRegistries.IMAGE_COMPONENT, HexGloop.ID);
    private static final DeferredHolder<ImageComponentType<?>, ImageComponentType<List<BlockPos>>> CHESTS =
        COMPONENTS.register("visited_gloopy_chests", () -> new ImageComponentType<>(
            BlockPos.CODEC.listOf(), BlockPos.STREAM_CODEC.apply(ByteBufCodecs.list()), false));

    private GloopyChestLoci() {}

    public static void register(IEventBus bus) {
        COMPONENTS.register(bus);
    }

    public static CastingImage visit(CastingImage image, BlockPos pos) {
        var reached = image.getComponent(CHESTS.get());
        if (reached == null) return image.withComponent(CHESTS.get(), List.of(pos));
        if (reached.contains(pos)) return image;
        var next = new ArrayList<>(reached);
        next.add(pos);
        return image.withComponent(CHESTS.get(), List.copyOf(next));
    }

    public static List<ItemStack> addStacks(CircleCastEnv env, List<ItemStack> original) {
        var chests = loadedChests(env);
        if (chests.isEmpty()) return original;
        var stacks = new ArrayList<>(original);
        for (var chest : chests) {
            for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                var stack = chest.getItem(slot);
                if (!stack.isEmpty()) stacks.add(stack);
            }
        }
        return stacks;
    }

    public static void markWithdrawn(CircleCastEnv env, ItemStack stack) {
        for (var chest : loadedChests(env)) {
            for (int slot = 0; slot < chest.getContainerSize(); slot++) {
                if (chest.getItem(slot) == stack) {
                    chest.setChanged();
                    return;
                }
            }
        }
    }

    private static List<SlateChestEntity> loadedChests(CircleCastEnv env) {
        var reached = env.circleState().currentImage.getComponent(CHESTS.get());
        if (reached == null) return List.of();
        var result = new ArrayList<SlateChestEntity>(reached.size());
        var level = env.getWorld();
        for (var pos : reached) {
            if (level.hasChunkAt(pos) && level.getBlockEntity(pos) instanceof SlateChestEntity chest && chest.isGloopy()) {
                result.add(chest);
            }
        }
        return result;
    }
}
