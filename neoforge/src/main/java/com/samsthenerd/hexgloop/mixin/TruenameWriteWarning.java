package com.samsthenerd.hexgloop.mixin;

import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.iota.Iota;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.samsthenerd.hexgloop.casting.TruenameAgreement;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "at.petrak.hexcasting.common.casting.actions.rw.OpWrite$Spell", remap = false)
abstract class TruenameWriteWarning {
    @WrapOperation(method = "cast", at = @At(value = "INVOKE",
        target = "Lat/petrak/hexcasting/api/addldata/ADIotaHolder;writeIota(Lat/petrak/hexcasting/api/casting/iota/Iota;Z)Z"))
    private boolean hexgloop$warnOnCommittedWrite(ADIotaHolder holder, Iota datum, boolean simulate,
                                                   Operation<Boolean> original, @Local(argsOnly = true) CastingEnvironment env) {
        boolean written = original.call(holder, datum, simulate);
        if (written && !simulate && env.getCastingEntity() instanceof ServerPlayer player) {
            TruenameAgreement.warnAfterWrite(player, datum);
        }
        return written;
    }
}
