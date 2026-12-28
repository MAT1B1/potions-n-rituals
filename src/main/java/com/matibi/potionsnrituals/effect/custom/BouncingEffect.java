package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/**
 * Repose sur l'attribut vanilla {@code bounciness} : niveau I = rebond d'un lit, niveau II = bloc de slime (l'attribut plafonne à 1).
 * Comme sur un bloc de slime, s'accroupir annule le rebond et rend les dégâts de chute (voir BouncingMixin).
 */
public class BouncingEffect extends AttributeEffect {
    public BouncingEffect() {
        super(MobEffectCategory.NEUTRAL, 0x7EBF6E);
        change(Attributes.BOUNCINESS, "bouncing_bounciness", AttributeModifier.Operation.ADD_VALUE, config -> config.bouncing_restitution);
    }
}
