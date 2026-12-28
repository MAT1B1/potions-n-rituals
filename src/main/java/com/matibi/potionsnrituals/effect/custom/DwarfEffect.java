package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class DwarfEffect extends AttributeEffect {
    public DwarfEffect() {
        super(MobEffectCategory.NEUTRAL, 0xCC7722);

        scale(Attributes.SCALE, "dwarf_scale", config -> -config.dwarf_size_loss);
        scale(Attributes.JUMP_STRENGTH, "dwarf_jump", config -> -config.dwarf_jump_loss);
        scale(Attributes.ATTACK_DAMAGE, "dwarf_dmg", config -> -config.dwarf_damage_loss);
        scale(Attributes.ATTACK_SPEED, "dwarf_atk_speed", config -> config.dwarf_attack_speed);
        scale(Attributes.BLOCK_INTERACTION_RANGE, "dwarf_block_range", config -> -config.dwarf_reach_loss);
        scale(Attributes.ENTITY_INTERACTION_RANGE, "dwarf_entity_range", config -> -config.dwarf_reach_loss);
        scale(Attributes.STEP_HEIGHT, "dwarf_step_height", config -> -config.dwarf_step_loss);
        scale(Attributes.MOVEMENT_SPEED, "dwarf_mvt_speed", config -> -config.dwarf_speed_loss);
    }
}