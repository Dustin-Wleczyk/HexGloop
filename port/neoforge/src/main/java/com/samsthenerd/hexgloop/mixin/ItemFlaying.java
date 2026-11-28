package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.HexAPI;
import at.petrak.hexcasting.api.casting.ParticleSpray;
import at.petrak.hexcasting.api.casting.RenderedSpell;
import at.petrak.hexcasting.api.casting.castables.SpellAction;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.common.casting.actions.spells.great.OpBrainsweep;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blockentities.BlockEntityPedestal;
import com.samsthenerd.hexgloop.items.ItemMindJar;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = OpBrainsweep.class, remap = false)
abstract class ItemFlaying {
    @WrapMethod(method = "execute")
    private SpellAction.Result hexgloop$useMindJar(List<Iota> args, CastingEnvironment env,
                                                  Operation<SpellAction.Result> original) {
        var world = env.getWorld();
        if (args.size() != 2 || !(args.getFirst() instanceof EntityIota entity)
                || !(entity.getEntity(world) instanceof ItemEntity item) || !item.getItem().is(HexGloop.MIND_JAR.get())
                || item.getItem().getCount() != 1) return original.call(args, env);
        var before = item.getItem().copy();
        var mind = ItemMindJar.storedMind(before).orElse(null);
        if (mind == null) return original.call(args, env);

        var donor = new Villager(EntityTypes.VILLAGER, world);
        donor.setVillagerData(mind);
        donor.setPos(item.position());
        var transientDonor = new EntityIota(donor.getUUID(), donor.getName()) {
            @Override public Villager getEntity(ServerLevel level) {
                return level == world && item.isAlive() ? donor : null;
            }
        };
        var cast = original.call(List.of(transientDonor, args.get(1)), env);
        return new SpellAction.Result(casting -> {
            if (!item.isAlive() || !casting.isEntityInRange(item) || !ItemStack.matches(item.getItem(), before)) return;
            cast.getEffect().cast(casting);
            if (HexAPI.instance().isBrainswept(donor)) item.setItem(new ItemStack(HexGloop.EMPTY_JAR.get()));
        }, cast.getCost(), cast.getParticles(), cast.getOpCount());
    }

    @Inject(method = "execute", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"),
            cancellable = true)
    private void hexgloop$tryPedestal(List<Iota> args, CastingEnvironment env,
                                      CallbackInfoReturnable<SpellAction.Result> result,
                                      @Local Mob sacrifice, @Local BlockPos pos) {
        var world = env.getWorld();
        if (!(sacrifice instanceof Villager villager)
                || !(world.getBlockEntity(pos) instanceof BlockEntityPedestal pedestal)) return;
        var recipe = pedestal.recipeFor(world, villager);
        if (recipe == null && !pedestal.canStoreMind()) return;

        RenderedSpell effect = cast -> {
            var level = cast.getWorld();
            var hex = HexAPI.instance();
            if (level.getBlockEntity(pos) != pedestal || !cast.canEditBlockAt(pos) || !villager.isAlive()
                    || hex.isBrainswept(villager) || !cast.isEntityInRange(villager)) return;
            boolean accepted = recipe == null ? pedestal.storeMind(level, villager) : pedestal.flay(level, recipe, villager);
            if (!accepted) return;
            hex.brainsweep(villager);
            level.playSound(null, villager, SoundEvents.VILLAGER_DEATH, SoundSource.AMBIENT, .8f, 1f);
            level.playSound(null, pos, SoundEvents.PLAYER_LEVELUP, SoundSource.AMBIENT, .5f, .8f);
        };
        result.setReturnValue(new SpellAction.Result(effect, 10 * MediaConstants.CRYSTAL_UNIT,
                List.of(ParticleSpray.cloud(villager.position(), 1.0, 20),
                        ParticleSpray.burst(Vec3.atCenterOf(pos), .3, 100)), 1L));
    }
}
