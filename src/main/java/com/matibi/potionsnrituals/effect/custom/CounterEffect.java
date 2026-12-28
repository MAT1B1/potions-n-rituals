package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;

/** Refuse tout nouvel effet, bon ou mauvais, dont le niveau ne dépasse pas le sien. Les effets déjà présents restent. */
public class CounterEffect extends MobEffect {
    public CounterEffect() {
        super(MobEffectCategory.NEUTRAL, 0xE0A526);
    }

    public static void register() {
        // Au même endroit que les immunités vanilla (LivingEntity#canBeAffected), côté serveur seulement :
        // le client doit accepter les effets déjà actifs que le serveur lui renvoie.
        ServerMobEffectEvents.ALLOW_ADD.register((instance, entity, _) -> {
            MobEffectInstance counter = entity.getEffect(ModEffects.COUNTER_EFFECT);
            return counter == null
                    || instance.is(ModEffects.COUNTER_EFFECT)
                    || instance.getAmplifier() > counter.getAmplifier()
                    || ModUtils.isListed(ModConfig.get().counter_effect_exceptions, instance.getEffect());
        });
    }
}
