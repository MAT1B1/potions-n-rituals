package com.matibi.potionsnrituals.mixin;

import com.matibi.potionsnrituals.datacomponent.ImbuedEffect;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Un trident lancé ne passe pas par {@code Item#hurtEnemy} : son effet imprégné s'applique ici. */
@Mixin(ThrownTrident.class)
public abstract class ThrownTridentMixin {

    @Inject(method = "onHitEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/arrow/ThrownTrident;doPostHurtEffects(Lnet/minecraft/world/entity/LivingEntity;)V"))
    private void pnr$applyImbue(EntityHitResult hitResult, CallbackInfo ci) {
        if (hitResult.getEntity() instanceof LivingEntity target)
            ImbuedEffect.applyOnHit(((ThrownTrident) (Object) this).getWeaponItem(), target);
    }
}
