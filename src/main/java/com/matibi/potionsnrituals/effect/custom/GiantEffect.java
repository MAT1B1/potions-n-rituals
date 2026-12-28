package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class GiantEffect extends AttributeEffect {
    public GiantEffect() {
        super(MobEffectCategory.NEUTRAL, 0x228B22);

        scale(Attributes.SCALE, "giant_scale", config -> config.giant_size);
        scale(Attributes.JUMP_STRENGTH, "giant_jump", config -> config.giant_jump);
        scale(Attributes.ATTACK_DAMAGE, "giant_dmg", config -> config.giant_damage);
        scale(Attributes.ATTACK_SPEED, "giant_atk_speed", config -> -config.giant_attack_speed_loss);
        scale(Attributes.BLOCK_INTERACTION_RANGE, "giant_block_range", config -> config.giant_reach);
        scale(Attributes.ENTITY_INTERACTION_RANGE, "giant_entity_range", config -> config.giant_reach);
        scale(Attributes.STEP_HEIGHT, "giant_step_height", config -> config.giant_step);
        scale(Attributes.MOVEMENT_SPEED, "giant_mvt_speed", config -> config.giant_speed);
    }
}
