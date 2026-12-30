package com.samsthenerd.hexgloop.blockentities;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.block.HexBlockEntity;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blocks.BlockPedestal;
import com.samsthenerd.hexgloop.recipes.ItemFlayingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.Comparator;
import java.util.UUID;

public final class BlockEntityPedestal extends HexBlockEntity {
    private final SimpleContainer inventory = new SimpleContainer(1) {
        @Override public void setChanged() {
            super.setChanged();
            syncInventory();
        }
    };
    private final ResourceHandler<ItemResource> storage = VanillaContainerWrapper.of(inventory);
    private @Nullable VillagerData storedMind;
    private @Nullable Villager flayingDonor;
    private UUID generation = UUID.randomUUID();
    private UUID displayId = UUID.randomUUID();
    private @Nullable PedestalDisplayItem display;

    public BlockEntityPedestal(BlockPos pos, BlockState state) {
        super(HexGloop.PEDESTAL_ENTITY.get(), pos, state);
    }

    public ItemStack stored() {
        return inventory.getItem(0).copy();
    }

    public ResourceHandler<ItemResource> storage() { return storage; }

    public UUID generation() { return generation; }

    public boolean replaceReflected(ItemStack expected, ItemStack replacement) {
        if (isRemoved() || !ItemStack.matches(inventory.getItem(0), expected)) return false;
        inventory.setItem(0, replacement.copy());
        return true;
    }

    public boolean hasStoredMind() { return storedMind != null; }

    public @Nullable Iota circleIota() {
        var stored = inventory.getItem(0);
        if (stored.isEmpty() || stored.is(HexGloop.PEDESTAL_PATTERN_BLACKLIST)) return null;
        var holder = HexAPI.instance().findIotaHolder(stored);
        return holder == null ? null : holder.readIota();
    }

    public InteractionResult use(Player player, InteractionHand hand) {
        var held = player.getItemInHand(hand);
        var stored = inventory.getItem(0);
        if (stored.isEmpty() && held.isEmpty()) return InteractionResult.PASS;
        boolean matches = !stored.isEmpty() && ItemStack.isSameItemSameComponents(stored, held);
        var otherHand = hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        if (!matches && !stored.isEmpty() && ItemStack.isSameItemSameComponents(stored, player.getItemInHand(otherHand))) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide()) return InteractionResult.SUCCESS;

        if (stored.isEmpty()) {
            inventory.setItem(0, held.split(held.getCount()));
        } else if (matches) {
            int moved = Math.min(stored.getMaxStackSize() - stored.getCount(), held.getCount());
            stored.grow(moved);
            held.shrink(moved);
            if (moved > 0) inventory.setChanged();
        } else {
            var previous = stored;
            inventory.setItem(0, hand == InteractionHand.MAIN_HAND ? held.split(held.getCount()) : ItemStack.EMPTY);
            if (player.getMainHandItem().isEmpty()) player.setItemInHand(InteractionHand.MAIN_HAND, previous);
            else player.getInventory().placeItemBackInInventory(previous, Prediction.SERVER_ONLY);
        }
        return InteractionResult.SUCCESS;
    }

    private void syncInventory() {
        var stored = inventory.getItem(0);
        if (stored.isEmpty()) detachDisplay();
        else if (display != null) display.refresh(stored);
        if (level instanceof ServerLevel server) {
            sync();
            server.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    public void tickDisplay(ServerLevel world) {
        var stored = inventory.getItem(0);
        if (stored.isEmpty()) {
            detachDisplay();
            return;
        }
        if (display == null && world.getEntity(displayId) == null) {
            var created = new PedestalDisplayItem(world, this);
            display = created;
            if (!world.addFreshEntity(created)) display = null;
        }
        if (display != null && display.refresh(stored)) {
            // Item-entity spells can mutate the live stack without replacing it.
            syncInventory();
        }
    }

    UUID displayId() { return displayId; }

    ItemStack displayedStack() { return inventory.getItem(0); }

    boolean ownsDisplay(PedestalDisplayItem item) { return display == item && !isRemoved(); }

    void replaceDisplayed(PedestalDisplayItem item, ItemStack replacement) {
        if (ownsDisplay(item)) inventory.setItem(0, replacement.copy());
    }

    void displayRemoved(PedestalDisplayItem item, Entity.RemovalReason reason) {
        if (display != item) return;
        display = null;
        if (!isRemoved() && (reason == Entity.RemovalReason.DISCARDED
                || reason == Entity.RemovalReason.KILLED && inventory.getItem(0).isEmpty())) {
            inventory.setItem(0, ItemStack.EMPTY);
        }
    }

    private void detachDisplay() {
        var item = display;
        display = null;
        if (item != null && !item.isRemoved()) item.discard();
    }

    Vec3 displayPosition() {
        var normal = getBlockState().getValue(BlockStateProperties.FACING);
        double vertical = normal.getStepY();
        return new Vec3(worldPosition.getX() + 0.5 + 0.46 * normal.getStepX(),
                worldPosition.getY() + 0.2 + 0.26 * vertical + 0.3 * Math.abs(vertical) - (vertical < 0 ? 0.7 : 0),
                worldPosition.getZ() + 0.5 + 0.46 * normal.getStepZ());
    }

    public void collectDroppedItem(ServerLevel world) {
        var stored = inventory.getItem(0);
        if (!stored.isEmpty() && stored.getCount() >= stored.getMaxStackSize()) return;
        var center = Vec3.atCenterOf(worldPosition);
        var closest = world.getEntitiesOfClass(ItemEntity.class, new AABB(worldPosition),
                item -> !(item instanceof PedestalDisplayItem) && item.isAlive() && (stored.isEmpty() || ItemStack.isSameItemSameComponents(item.getItem(), stored)))
                .stream().min(Comparator.comparingDouble(item -> item.distanceToSqr(center))).orElse(null);
        if (closest == null) return;
        var offered = closest.getItem();
        if (stored.isEmpty()) {
            inventory.setItem(0, offered.copy());
            closest.discard();
        } else {
            int moved = Math.min(stored.getMaxStackSize() - stored.getCount(), offered.getCount());
            stored.grow(moved);
            var remainder = offered.copyWithCount(offered.getCount() - moved);
            if (remainder.isEmpty()) closest.discard();
            else closest.setItem(remainder);
            inventory.setChanged();
        }
    }

    public boolean flay(ServerLevel world, ItemFlayingRecipe recipe, Villager sacrifice) {
        var stored = inventory.getItem(0);
        var input = new ItemFlayingRecipe.Input(stored, sacrifice);
        if (!recipe.matches(input, world)) return false;
        var output = recipe.assemble(input);
        if (stored.getCount() == recipe.inCount()) {
            inventory.setItem(0, output);
        } else {
            var dropPos = Vec3.atCenterOf(worldPosition);
            var drop = new ItemEntity(world, dropPos.x, dropPos.y + .5, dropPos.z, output, 0, 0, 0);
            if (!world.addFreshEntity(drop)) return false;
            stored.shrink(recipe.inCount());
            inventory.setChanged();
        }
        return true;
    }

    public @Nullable ItemFlayingRecipe recipeFor(ServerLevel world, Villager sacrifice) {
        var stored = inventory.getItem(0);
        if (stored.isEmpty()) return null;
        var input = new ItemFlayingRecipe.Input(stored, sacrifice);
        return world.recipeAccess().recipeMap().getRecipesFor(HexGloop.ITEM_FLAYING.get(), input, world)
                .findFirst().map(entry -> entry.value()).orElse(null);
    }

    public boolean canStoreMind() {
        return getBlockState().getBlock() instanceof BlockPedestal block
                && block.hasMindStorage() && storedMind == null;
    }

    public boolean storeMind(ServerLevel world, Villager sacrifice) {
        if (!canStoreMind()) return false;
        storedMind = sacrifice.getVillagerData();
        updateMindState(world);
        return true;
    }

    public void transferStoredMind(ServerLevel world) {
        if (storedMind == null || inventory.isEmpty()) return;
        if (flayingDonor == null) {
            flayingDonor = new Villager(EntityTypes.VILLAGER, world);
            flayingDonor.setVillagerData(storedMind);
            flayingDonor.setPos(Vec3.atCenterOf(worldPosition));
        }
        var recipe = recipeFor(world, flayingDonor);
        if (recipe != null && flay(world, recipe, flayingDonor)) {
            storedMind = null;
            flayingDonor = null;
            updateMindState(world);
        }
    }

    private void updateMindState(ServerLevel world) {
        world.setBlockAndUpdate(worldPosition, getBlockState().setValue(BlockPedestal.MINDFUL, storedMind != null));
        sync();
    }

    @Override
    protected void saveModData(ValueOutput output) {
        output.store("generation", UUIDUtil.CODEC, generation);
        output.store("persistent_uuid", UUIDUtil.CODEC, displayId);
        var stored = inventory.getItem(0);
        if (!stored.isEmpty()) output.store("inv_storage", ItemStack.CODEC, stored);
        if (storedMind != null) output.child("stored_mind").store("VillagerData", VillagerData.CODEC, storedMind);
    }

    @Override
    protected void loadModData(ValueInput input) {
        generation = input.read("generation", UUIDUtil.CODEC).orElse(generation);
        displayId = input.read("persistent_uuid", UUIDUtil.CODEC).orElse(displayId);
        inventory.getItems().set(0, input.read("inv_storage", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        storedMind = input.child("stored_mind").flatMap(tag -> tag.read("VillagerData", VillagerData.CODEC)).orElse(null);
        flayingDonor = null;
    }

    @Override
    public void setRemoved() {
        detachDisplay();
        super.setRemoved();
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        detachDisplay();
        super.preRemoveSideEffects(pos, state);
        if (level != null && !level.isClientSide() && !inventory.isEmpty()) {
            var drop = inventory.removeItemNoUpdate(0);
            Containers.dropItemStack(level, pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5, drop);
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
    }
}
