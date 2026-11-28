package com.samsthenerd.hexgloop;

import at.petrak.hexcasting.api.block.HexBlockEntity;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.utils.MediaHelper;
import at.petrak.hexcasting.common.lib.HexItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.Comparator;

public final class GloopEnergizer extends HexBlockEntity {
    static final long MAX_MEDIA = GloopRecipeRules.MAX_MEDIA;
    private static final long INFINITE = -1;
    private final Fuel fuel = new Fuel();
    private long media;

    public GloopEnergizer(BlockPos pos, BlockState state) {
        super(HexGloop.ENERGIZER_ENTITY.get(), pos, state);
    }

    public long media() { return media; }
    public ResourceHandler<ItemResource> fuel() { return fuel; }

    @Override protected void loadModData(ValueInput input) {
        media = Math.clamp(input.getLongOr("media", 0), INFINITE, MAX_MEDIA);
    }

    @Override protected void saveModData(ValueOutput output) {
        output.putLong("media", media);
    }

    void craft(ServerLevel level, BlockPos output) {
        if (media != INFINITE && media < 10 * MediaConstants.DUST_UNIT) return;
        var items = level.getEntitiesOfClass(ItemEntity.class, new AABB(worldPosition).inflate(GloopEnergizerBlock.RADIUS),
                ItemEntity::isAlive);
        var input = new GloopingRecipe.Input(items.stream().map(item -> item.getItem().copy()).toList());
        var recipe = level.recipeAccess().recipeMap().getRecipesFor(HexGloop.GLOOPING.get(), input, level)
                .min(Comparator.comparingInt(entry -> entry.value().priority())).orElse(null);
        if (recipe == null || (media != INFINITE && recipe.value().mediaCost() > media)) return;
        int[] amounts = recipe.value().plan(input);
        if (amounts == null) return;
        var product = new ItemEntity(level, output.getX() + 0.5, output.getY() + 1.5, output.getZ() + 0.5,
                recipe.value().assemble(input));
        product.setPermanentlyInvulnerable(true);
        if (!level.addFreshEntity(product)) return;
        for (int slot = 0; slot < items.size(); slot++) {
            if (amounts[slot] > 0 && (!items.get(slot).isAlive()
                    || !net.minecraft.world.item.ItemStack.matches(items.get(slot).getItem(), input.getItem(slot)))) {
                product.discard();
                return;
            }
        }
        for (int slot = 0; slot < items.size(); slot++) {
            if (amounts[slot] == 0) continue;
            var item = items.get(slot);
            var remaining = item.getItem().copyWithCount(item.getItem().getCount() - amounts[slot]);
            if (remaining.isEmpty()) item.discard();
            else item.setItem(remaining);
        }
        if (media != INFINITE) media -= recipe.value().mediaCost();
        sync();
    }

    private final class Fuel extends SnapshotJournal<Long> implements ResourceHandler<ItemResource> {
        @Override public int size() { return 1; }
        @Override public ItemResource getResource(int index) { return ItemResource.EMPTY; }
        @Override public long getAmountAsLong(int index) { return 0; }
        @Override public long getCapacityAsLong(int index, ItemResource resource) {
            if (index != 0 || media == INFINITE) return 0;
            if (resource.isEmpty()) return media < MAX_MEDIA ? 64 : 0;
            return isValid(index, resource) ? resource.getMaxStackSize() : 0;
        }
        @Override public boolean isValid(int index, ItemResource resource) {
            return index == 0 && !resource.isEmpty() && (resource.is(HexItems.CREATIVE_UNLOCKER.get())
                    || MediaHelper.extractMedia(resource.toStack(), 1, true, true) > 0);
        }
        @Override public int extract(int index, ItemResource resource, int amount, TransactionContext context) { return 0; }

        @Override
        public int insert(int index, ItemResource resource, int amount, TransactionContext context) {
            if (amount <= 0 || media == INFINITE || !isValid(index, resource)) return 0;
            if (resource.is(HexItems.CREATIVE_UNLOCKER.get())) {
                updateSnapshots(context);
                media = INFINITE;
                return 1;
            }
            if (media >= MAX_MEDIA) return 0;
            var stack = resource.toStack(amount);
            long extracted = MediaHelper.extractMedia(stack, MAX_MEDIA - media, true, false);
            int consumed = amount - stack.getCount();
            if (extracted <= 0 || consumed <= 0 || (!stack.isEmpty() && !resource.matches(stack))) return 0;
            updateSnapshots(context);
            media = Math.min(MAX_MEDIA, media + extracted);
            return consumed;
        }

        @Override protected Long createSnapshot() { return media; }
        @Override protected void revertToSnapshot(Long snapshot) { media = snapshot; }
        @Override protected void onRootCommit(Long original) { sync(); }
    }
}
