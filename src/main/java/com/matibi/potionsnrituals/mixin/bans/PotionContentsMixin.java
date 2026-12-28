package com.matibi.potionsnrituals.mixin.bans;

import com.matibi.potionsnrituals.config.Bans;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

/** Tout ce qui lit une fiole passe ici : boire, jeter, nuage, flèche, pierre et description. */
@Mixin(PotionContents.class)
public abstract class PotionContentsMixin {

    @Inject(method = "getAllEffects", at = @At("RETURN"), cancellable = true)
    private void onlyAllowed(CallbackInfoReturnable<Iterable<MobEffectInstance>> cir) {
        if (!Bans.keepsPotions())
            cir.setReturnValue(Bans.effectsOf((PotionContents) (Object) this, cir.getReturnValue()));
    }

    @Inject(method = "forEachEffect", at = @At("HEAD"), cancellable = true)
    private void eachAllowed(Consumer<MobEffectInstance> consumer, float durationScale, CallbackInfo ci) {
        if (Bans.keepsPotions()) return;
        for (MobEffectInstance effect : ((PotionContents) (Object) this).getAllEffects())
            consumer.accept(effect.withScaledDuration(durationScale));
        ci.cancel();
    }

    @Inject(method = "hasEffects", at = @At("RETURN"), cancellable = true)
    private void hasAllowed(CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && !Bans.keepsPotions())
            cir.setReturnValue(((PotionContents) (Object) this).getAllEffects().iterator().hasNext());
    }
}
