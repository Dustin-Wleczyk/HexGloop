package org.hexcasting.addons.acceptance;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.lib.HexItems;
import com.samsthenerd.hexgloop.GloopEnergizer;
import com.samsthenerd.hexgloop.HexGloop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.util.Collections;
import java.util.List;

@Mod("hexgloop_acceptance")
public final class HexGloopAcceptance {
    private static final Logger LOG = LoggerFactory.getLogger(HexGloopAcceptance.class);
    private static final BlockPos ENERGIZER = new BlockPos(5, 82, 7);
    private static final BlockPos STRIKE = ENERGIZER.east(3);
    private static final BlockPos CHEST = ENERGIZER.west(2);
    private static final long CRYSTAL = MediaConstants.CRYSTAL_UNIT;
    private boolean restoring;

    public HexGloopAcceptance() {
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> {
            var world = event.getServer().overworld();
            world.setChunkForced(0, 0, true);
            world.getChunk(0, 0);
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> {
            var server = event.getServer();
            int tick = server.getTickCount();
            if (tick != 25 && tick != 65) return;
            try {
                if (tick == 25) prepare(server.overworld());
                else verify(server.overworld());
            } catch (Throwable failure) {
                LOG.error("HEXGLOOP ACCEPTANCE FAIL", failure);
                server.halt(false);
            }
        });
    }

    private static void check(boolean success, String message) {
        if (!success) throw new AssertionError(message);
    }

    private static ItemStack craft(ServerLevel world, String id, CraftingInput input) {
        var key = ResourceKey.create(Registries.RECIPE, HexGloop.id(id));
        var recipe = (CraftingRecipe) world.recipeAccess().recipeMap().byKey(key).value();
        check(recipe.matches(input, world), "real shaped recipe " + id);
        return recipe.assemble(input);
    }

    private void prepare(ServerLevel world) {
        var profile = FMLPaths.GAMEDIR.get();
        restoring = Files.exists(profile.resolve("captured.txt"));
        check(!ModList.get().isLoaded("wnboi"), "independent material path loads absent the wheel provider");
        var crystals = new ItemStack(HexItems.CHARGED_AMETHYST.get());
        if (restoring) {
            check(world.getBlockEntity(ENERGIZER) instanceof GloopEnergizer energized && energized.media() == 2 * CRYSTAL,
                    "second JVM restores the actual energized block's exact balance");
            var chest = (ChestBlockEntity) world.getBlockEntity(CHEST);
            var gloop = chest.getItem(0).copy();
            check(gloop.is(HexGloop.GLOOP.get())
                    && HexAPI.instance().findMediaHolder(gloop).withdrawMedia(1, true) == 1 && gloop.getCount() == 1,
                    "second JVM restores the original product and simulates its real media");
            check(HexAPI.instance().findMediaHolder(gloop).withdrawMedia(1, false) == 1 && gloop.isEmpty(),
                    "real native capability consumes one complete Gloop for a partial withdrawal");
            return;
        }

        var block = craft(world, "charged_amethyst_block", CraftingInput.of(3, 3, Collections.nCopies(9, crystals)));
        var reversed = craft(world, "charged_amethyst_block_reverse", CraftingInput.of(1, 1, List.of(block)));
        check(block.is(HexGloop.CHARGED.asItem()) && reversed.is(HexItems.CHARGED_AMETHYST.get()) && reversed.getCount() == 9,
                "charged block craft and decompression conserve nine crystals");

        var scrap = new ItemStack(Items.NETHERITE_SCRAP);
        var slate = new ItemStack(world.registryAccess().lookupOrThrow(Registries.ITEM)
                .getOrThrow(ResourceKey.create(Registries.ITEM, HexAPI.modLoc("slate_block"))));
        var result = craft(world, "gloop_energizer", CraftingInput.of(3, 3,
                List.of(scrap, crystals, scrap, crystals, new ItemStack(Items.BLAST_FURNACE), crystals, slate, scrap, slate)));
        check(result.is(HexGloop.ENERGIZER.asItem()), "original components craft the energy machine");

        world.setBlockAndUpdate(ENERGIZER, HexGloop.ENERGIZER.get().defaultBlockState());
        world.setBlockAndUpdate(ENERGIZER.above(), Blocks.HOPPER.defaultBlockState());
        for (int step = 1; step <= 3; step++) {
            var pos = ENERGIZER.east(step);
            world.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
            world.setBlockAndUpdate(pos.north(), Blocks.STONE.defaultBlockState());
            world.setBlockAndUpdate(pos.south(), Blocks.STONE.defaultBlockState());
            world.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        }
        world.setBlockAndUpdate(STRIKE.east(), Blocks.STONE.defaultBlockState());
        var capability = world.getCapability(Capabilities.Item.BLOCK, ENERGIZER, Direction.UP);
        try (var aborted = Transaction.openRoot()) {
            check(capability.insert(ItemResource.of(crystals), 2, aborted) == 2, "prepare simulated fuel insertion");
        }
        check(((GloopEnergizer) world.getBlockEntity(ENERGIZER)).media() == 0, "aborted fuel insertion conserves media");
        ((HopperBlockEntity) world.getBlockEntity(ENERGIZER.above())).setItem(0, crystals.copyWithCount(3));
    }

    private void verify(ServerLevel world) throws Exception {
        var device = (GloopEnergizer) world.getBlockEntity(ENERGIZER);
        var hopper = (HopperBlockEntity) world.getBlockEntity(ENERGIZER.above());
        // In a fixture without players, advance the real hopper ticker until the queued fuel is transferred.
        for (int tick = 0; !hopper.getItem(0).isEmpty() && tick < 40; tick++) {
            HopperBlockEntity.pushItemsTick(world, ENERGIZER.above(), hopper.getBlockState(), hopper);
        }
        check(device.media() == (restoring ? 2 : 3) * CRYSTAL,
                "real hopper delivered exactly three crystals, or saved charge remained exact (" + device.media() + ", hopper " + hopper.getItem(0) + ")");
        check(hopper.getItem(0).isEmpty(),
                "hopper inventory tracks fuel consumption");

        var charge = drop(world, new ItemStack(HexItems.CHARGED_AMETHYST.get(), 4), ENERGIZER.east(1));
        var slime = drop(world, new ItemStack(Items.SLIME_BALL, 3), ENERGIZER.east(1));
        var catalyst = drop(world, new ItemStack(restoring ? Items.ENDER_PEARL : Items.AMETHYST_SHARD), ENERGIZER.east(1));
        world.setBlockAndUpdate(ENERGIZER.east(2), Blocks.STONE.defaultBlockState());
        strike(world);
        check(charge.getItem().getCount() == 4 && slime.isAlive() && catalyst.isAlive()
                && device.media() == (restoring ? 2 : 3) * CRYSTAL, "disconnected lightning conserves ingredients and charge (media " + device.media()
                + ", crystals " + charge.getItem().getCount() + ", slime " + slime.isAlive()
                + ", catalyst " + catalyst.isAlive() + ")");
        world.setBlockAndUpdate(ENERGIZER.east(2), Blocks.WATER.defaultBlockState());
        strike(world);
        var resultItem = restoring ? HexGloop.SYNC_GLOOP.get() : HexGloop.GLOOP.get();
        var products = world.getEntitiesOfClass(ItemEntity.class, new AABB(STRIKE).inflate(2),
                item -> item.isAlive() && item.getItem().is(resultItem));
        check(products.size() == 1 && products.getFirst().getItem().getCount() == 1
                && products.getFirst().isPermanentlyInvulnerable(), "actual lightning through connected water produces one protected material");
        check(charge.getItem().getCount() == 1 && !slime.isAlive() && !catalyst.isAlive()
                && device.media() == (restoring ? 1 : 2) * CRYSTAL, "exact split ingredient and one-crystal payment");
        strike(world);
        check(charge.getItem().getCount() == 1 && device.media() == (restoring ? 1 : 2) * CRYSTAL,
                "incomplete recipe never charges or consumes the remainder");

        if (!restoring) {
            world.setBlockAndUpdate(CHEST, Blocks.CHEST.defaultBlockState());
            ((ChestBlockEntity) world.getBlockEntity(CHEST)).setItem(0, products.getFirst().getItem().copy());
            Files.writeString(FMLPaths.GAMEDIR.get().resolve("captured.txt"), "energizer and Gloop");
        }
        charge.discard();
        products.getFirst().discard();
        LOG.info(restoring ? "HEXGLOOP RESTART PASS" : "HEXGLOOP CAPTURE PASS");
        var dir = FMLPaths.GAMEDIR.get();
        Files.writeString(dir.resolve("acceptance-result.txt"), "PASS " + Files.readString(dir.resolve("expected-token.txt")));
        world.getServer().halt(false);
    }

    private static ItemEntity drop(ServerLevel world, ItemStack stack, BlockPos pos) {
        var entity = new ItemEntity(world, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, stack);
        entity.setNoGravity(true);
        check(world.addFreshEntity(entity), "native dropped recipe input");
        return entity;
    }

    private static void strike(ServerLevel world) {
        var bolt = EntityTypes.LIGHTNING_BOLT.create(world, EntitySpawnReason.TRIGGERED);
        bolt.setPos(STRIKE.getX() + 0.5, STRIKE.getY() + 1.0, STRIKE.getZ() + 0.5);
        check(world.addFreshEntity(bolt), "native lightning strike spawned");
        bolt.tick();
        bolt.discard();
    }
}
