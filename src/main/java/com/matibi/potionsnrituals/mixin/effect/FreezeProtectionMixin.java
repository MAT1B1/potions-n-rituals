package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class FreezeProtectionMixin {

    /** Ignition empêche de geler, même dans l'eau où l'entité n'est plus en feu. */
    @Inject(method = "canFreeze", at = @At("HEAD"), cancellable = true)
    private void pnr$ignitionPreventsFreezing(CallbackInfoReturnable<Boolean> cir) {
        if (((LivingEntity) (Object) this).hasEffect(ModEffects.IGNITION))
            cir.setReturnValue(false);
    }
}
