package com.matibi.potionsnrituals.mixin.brewingNpotion;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.config.PotionDurations;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Tout ce qui lit une potion passe ici : la durée choisie vaut pour chaque contenant, sa description et les livres. */
@Mixin(Potion.class)
public abstract class PotionDurationMixin {

    @ModifyReturnValue(method = "getEffects", at = @At("RETURN"))
    private List<MobEffectInstance> withChosenDuration(List<MobEffectInstance> effects) {
        List<MobEffectInstance> changed = PotionDurations.effectsOf((Potion) (Object) this);
        return changed == null ? effects : changed;
    }
}
