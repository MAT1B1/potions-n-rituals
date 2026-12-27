package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jspecify.annotations.NonNull;

import java.util.function.BiConsumer;

/**
 * Repose sur l'attribut vanilla {@code bounciness} : niveau I = rebond d'un lit, niveau II = bloc de slime (l'attribut plafonne à 1).
 * Comme sur un bloc de slime, s'accroupir annule le rebond et rend les dégâts de chute (voir BouncingMixin).
 */
public class BouncingEffect extends MobEffect {
    private static final Identifier MODIFIER_ID = ModUtils.id("bouncing_bounciness");

    public BouncingEffect() {
        super(MobEffectCategory.NEUTRAL, 0x7EBF6E);
    }

    // Pas d'addAttributeModifier dans le constructeur : les effets sont créés pendant le chargement de la config.
    private static AttributeModifier modifier(int amplifier) {
        return new AttributeModifier(MODIFIER_ID, ModConfig.get().bouncing_restitution * (amplifier + 1), AttributeModifier.Operation.ADD_VALUE);
    }

    @Override
    public void createModifiers(int amplifier, @NonNull BiConsumer<Holder<Attribute>, AttributeModifier> consumer) {
        consumer.accept(Attributes.BOUNCINESS, modifier(amplifier));
    }

    @Override
    public void addAttributeModifiers(@NonNull AttributeMap attributes, int amplifier) {
        AttributeInstance bounciness = attributes.getInstance(Attributes.BOUNCINESS);
        if (bounciness != null) bounciness.addOrReplacePermanentModifier(modifier(amplifier));
    }

    @Override
    public void removeAttributeModifiers(@NonNull AttributeMap attributes) {
        AttributeInstance bounciness = attributes.getInstance(Attributes.BOUNCINESS);
        if (bounciness != null) bounciness.removeModifier(MODIFIER_ID);
    }
}
