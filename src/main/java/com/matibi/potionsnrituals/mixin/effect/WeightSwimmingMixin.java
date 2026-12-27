package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class WeightSwimmingMixin {

    /** On marche au fond de l'eau, on n'y nage pas. */
    @Inject(method = "updateSwimming", at = @At("HEAD"), cancellable = true)
    private void pnr$tooHeavyToSwim(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (!self.hasEffect(ModEffects.WEIGHT)) return;
        self.setSwimming(false);
        ci.cancel();
    }
}
