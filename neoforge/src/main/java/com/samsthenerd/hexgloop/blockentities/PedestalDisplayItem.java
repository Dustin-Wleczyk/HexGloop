package com.samsthenerd.hexgloop.blockentities;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

final class PedestalDisplayItem extends ItemEntity {
    private final BlockEntityPedestal pedestal;

    PedestalDisplayItem(ServerLevel level, BlockEntityPedestal pedestal) {
        super(EntityTypes.ITEM, level);
        this.pedestal = pedestal;
        setUUID(pedestal.displayId());
        setPos(pedestal.displayPosition());
        setDeltaMovement(Vec3.ZERO);
        setNoGravity(true);
        noPhysics = true;
        setNeverPickUp();
        setUnlimitedLifetime();
        setPermanentlyInvulnerable(true);
        refresh(pedestal.displayedStack());
    }

    @Override
    public ItemStack getItem() {
        return pedestal != null && pedestal.ownsDisplay(this) ? pedestal.displayedStack() : super.getItem();
    }

    @Override
    public void setItem(ItemStack stack) {
        if (pedestal != null && pedestal.ownsDisplay(this)) pedestal.replaceDisplayed(this, stack);
        else super.setItem(stack);
    }

    boolean refresh(ItemStack stack) {
        if (ItemStack.matches(super.getItem(), stack)) return false;
        super.setItem(stack.copy());
        return true;
    }

    @Override
    public void tick() {
        if (!pedestal.ownsDisplay(this) || getItem().isEmpty()) {
            discard();
            return;
        }
        var position = pedestal.displayPosition();
        if (!position.equals(position())) setPos(position);
        if (!getDeltaMovement().equals(Vec3.ZERO)) setDeltaMovement(Vec3.ZERO);
    }

    @Override
    public void playerTouch(Player player) {}

    @Override
    protected boolean canRide(Entity vehicle) {
        return false;
    }

    @Override
    public @Nullable Entity teleport(TeleportTransition transition) {
        return null;
    }

    @Override
    public boolean shouldBeSaved() {
        return false;
    }

    @Override
    public void onRemoval(RemovalReason reason) {
        super.onRemoval(reason);
        pedestal.displayRemoved(this, reason);
    }
}
