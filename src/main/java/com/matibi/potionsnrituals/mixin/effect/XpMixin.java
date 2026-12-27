package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public abstract class XpMixin {
    @ModifyVariable(method = "giveExperiencePoints", at = @At("HEAD"), argsOnly = true, name = "i")
    private int pnr$boostXpGain(int i) {
        if (i <= 0) return i;

        Player player = (Player) (Object) this;
        MobEffectInstance xpBoost = player.getEffect(ModEffects.XP_BOOST);
        MobEffectInstance xpReduction = player.getEffect(ModEffects.XP_REDUCTION);

        long result = i;
        if (xpReduction != null)
            result = result / (2 + xpReduction.getAmplifier());
        else if (xpBoost != null)
            result = result * (2 + xpBoost.getAmplifier());

        float aging = AgingManager.xpMultiplier(player);
        if (aging != 1.0f)
            result = (long) (result * (double) aging);

        return (int) Math.clamp(result, 0L, Integer.MAX_VALUE);
    }
}
