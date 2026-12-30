package com.samsthenerd.hexgloop.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.samsthenerd.hexgloop.items.HandMirror;
import java.util.ArrayList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(Player.class)
abstract class HandMirrorCombat {
    @WrapMethod(method = "attack")
    private void hexgloop$attackWithReflectedWeapon(Entity target, Operation<Void> original) {
        if (!((Object) this instanceof ServerPlayer player) || player.isAutoSpinAttack()
            || !(player.getMainHandItem().getItem() instanceof HandMirror)) {
            original.call(target);
            return;
        }
        var held = player.getMainHandItem();
        HandMirror.useMainHandTool(player, () -> {
            var weapon = player.getMainHandItem();
            if (weapon == held) {
                original.call(target);
                return null;
            }

            var restore = new ArrayList<Runnable>();
            try {
                weapon.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
                    if (attribute != Attributes.ATTACK_DAMAGE && attribute != Attributes.ATTACK_SPEED
                        && attribute != Attributes.ATTACK_KNOCKBACK) return;
                    var instance = player.getAttribute(attribute);
                    if (instance == null || instance.getModifier(modifier.id()) != null) return;
                    instance.addTransientModifier(modifier);
                    restore.add(() -> {
                        if (instance.getModifier(modifier.id()) == modifier) instance.removeModifier(modifier);
                    });
                });
                original.call(target);
            } finally {
                restore.forEach(Runnable::run);
            }
            return null;
        });
    }
}
