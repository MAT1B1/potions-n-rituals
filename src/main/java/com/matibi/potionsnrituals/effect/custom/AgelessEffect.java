package com.matibi.potionsnrituals.effect.custom;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/**
 * Simple témoin visuel du statut Ageless. La vraie source de vérité est
 * {@link com.matibi.potionsnrituals.aging.AgingData#ageless()} : l'effet est réappliqué tant que le statut dure.
 */
public class AgelessEffect extends MobEffect {
    public AgelessEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFE98A);
    }
}
