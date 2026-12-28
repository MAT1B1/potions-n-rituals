package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class LongLegEffect extends AttributeEffect {
    public LongLegEffect() {
        super(MobEffectCategory.NEUTRAL, 0x89D964);

        change(Attributes.STEP_HEIGHT, "long_legs_step", AttributeModifier.Operation.ADD_VALUE, config -> config.long_leg_step);
        change(Attributes.MOVEMENT_SPEED, "long_legs_speed", AttributeModifier.Operation.ADD_MULTIPLIED_BASE, config -> config.long_leg_speed);
    }
}