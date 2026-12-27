package com.matibi.potionsnrituals.mixin;

import com.matibi.potionsnrituals.effect.ActiveEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class ActiveEffectMixin {
    // La version à deux arguments est le passage obligé : potion bue, jetable, persistante, flèche et /effect.
    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void preventMultipleActiveEffects(MobEffectInstance instance, Entity source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;

        // Seuls les joueurs ont une touche d'activation : un mob peut cumuler Amour et Ignition.
        if (!(self instanceof Player)) return;
        if (!(instance.getEffect().value() instanceof ActiveEffect)) return;

        for (MobEffectInstance existing : self.getActiveEffects()) {
            if (existing.getEffect().value() instanceof ActiveEffect
                    && existing.getEffect().value().getClass() != instance.getEffect().value().getClass()) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
