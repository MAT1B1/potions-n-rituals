package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.custom.active.LoveEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LoveMixin {

    /** Seul addEffect connaît la source (lanceur de la potion, nuage, flèche). */
    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"))
    private void pnr$rememberBeloved(MobEffectInstance instance, Entity source, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && instance.is(ModEffects.LOVE)
                && (Object) this instanceof Mob mob && !mob.level().isClientSide())
            LoveEffect.rememberBeloved(mob, source);
    }
}
