package com.matibi.potionsnrituals.potion;

import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.custom.BerserkEffect;
import com.matibi.potionsnrituals.effect.custom.DoubleHealthEffect;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import org.jspecify.annotations.Nullable;

/** Potions que le corps ne supporte pas pour l'instant : autant les garder plutôt que de les gaspiller. */
public final class RefusedPotions {

    private RefusedPotions() {}

    /** Pourquoi cette potion ne ferait rien, ou {@code null} si un seul de ses effets agirait encore. */
    public static @Nullable Component refusal(LivingEntity entity, PotionContents contents) {
        String reason = null;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            if (effect.is(ModEffects.BERSERK) && BerserkEffect.isExhausted(entity)) reason = "berserk";
            else if (effect.is(ModEffects.DOUBLE_HEALTH) && DoubleHealthEffect.isActive(entity)) reason = "double_health";
            else return null;
        }
        return reason == null ? null : Component.translatable("message.potions-n-rituals." + reason + ".refused");
    }
}
