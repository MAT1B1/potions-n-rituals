package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class StunEffect extends AttributeEffect {
    public StunEffect() {
        super(MobEffectCategory.HARMFUL, 0xede13b);

        scale(Attributes.MOVEMENT_SPEED, "stun_movement", config -> -config.stun_loss);
        scale(Attributes.ATTACK_DAMAGE, "stun_knockback", config -> -config.stun_loss);
        scale(Attributes.JUMP_STRENGTH, "stun_jump", config -> -config.stun_loss);
        scale(Attributes.BLOCK_BREAK_SPEED, "stun_break_block", config -> -config.stun_loss);
        scale(Attributes.BLOCK_INTERACTION_RANGE, "stun_interaction", config -> -config.stun_loss);
        scale(Attributes.ENTITY_INTERACTION_RANGE, "stun_entity_interaction", config -> -config.stun_loss);
        scale(Attributes.MOVEMENT_EFFICIENCY, "stun_movement_efficiency", config -> -config.stun_loss);
    }
}