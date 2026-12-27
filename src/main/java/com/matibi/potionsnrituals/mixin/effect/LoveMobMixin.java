package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.effect.custom.active.LoveEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class LoveMobMixin {

    /** Le mob ne choisit plus le joueur aimé pour cible. */
    @Inject(method = "canAttack", at = @At("HEAD"), cancellable = true)
    private void pnr$sparesBeloved(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        if (target instanceof Player player && LoveEffect.loves((Mob) (Object) this, player))
            cir.setReturnValue(false);
    }

    /** Et il l'oublie s'il le poursuivait déjà. */
    @Inject(method = "asValidTarget", at = @At("HEAD"), cancellable = true)
    private void pnr$forgetsBeloved(LivingEntity target, CallbackInfoReturnable<LivingEntity> cir) {
        if (target instanceof Player player && LoveEffect.loves((Mob) (Object) this, player))
            cir.setReturnValue(null);
    }
}
