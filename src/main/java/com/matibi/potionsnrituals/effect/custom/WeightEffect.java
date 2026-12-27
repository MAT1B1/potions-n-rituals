package com.matibi.potionsnrituals.effect.custom;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Trop lourd pour sauter ou nager ; l'eau porte assez pour sauter depuis le fond (voir WeightMixin). */
public class WeightEffect extends MobEffect {
    public WeightEffect() {
        super(MobEffectCategory.NEUTRAL, 0x4A4E57);
    }
}
