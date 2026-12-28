package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class XpMixin {
    /** Fraction de point pas encore versée : sans elle, les orbes d'un point ne rapporteraient rien en Jeunesse. */
    @Unique
    private double pnr$xpRemainder;

    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true, name = "i")
    private int pnr$boostXpGain(int i) {
        if (i <= 0) return i;

        Player player = (Player) (Object) this;
        MobEffectInstance xpBoost = player.getEffect(ModEffects.XP_BOOST);
        MobEffectInstance xpReduction = player.getEffect(ModEffects.XP_REDUCTION);

        ModConfig config = ModConfig.get();
        double exact = i;
        if (xpReduction != null)
            exact /= Math.max(1.0F, config.xp_reduction_divisor + xpReduction.getAmplifier() * config.xp_reduction_divisor_per_level);
        else if (xpBoost != null)
            exact *= config.xp_boost_multiplier + xpBoost.getAmplifier() * config.xp_boost_multiplier_per_level;
        exact = exact * AgingManager.xpMultiplier(player) + pnr$xpRemainder;

        // La marge absorbe les arrondis : trois tiers de point font bien un point.
        int whole = (int) Math.clamp((long) Math.floor(exact + 1.0E-6), 0L, Integer.MAX_VALUE);
        pnr$xpRemainder = Math.clamp(exact - whole, 0.0, 1.0);
        return whole;
    }
}
