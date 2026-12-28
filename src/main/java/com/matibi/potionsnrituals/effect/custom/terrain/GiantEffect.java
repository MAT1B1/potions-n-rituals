package com.matibi.potionsnrituals.effect.custom.terrain;

import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class GiantEffect extends AttributeEffect implements TerrainEffect {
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

    @Override
    public void useOnBlock(ServerLevel world, BlockPos pos, int duration, int amplifier) {
        var state = world.getBlockState(pos);
        var block = state.getBlock();
        var rand = world.getRandom();
        // Ces blocs ont une propriété "age" qui n'est pas une croissance (feu, fleur de chorus tuée, glace givrée).
        if (block instanceof net.minecraft.world.level.block.BaseFireBlock
                || block instanceof net.minecraft.world.level.block.ChorusFlowerBlock
                || block instanceof net.minecraft.world.level.block.FrostedIceBlock)
            return;

        var ageOpt = state.getProperties().stream()
                .filter(p -> p instanceof IntegerProperty && p.getName().equals("age"))
                .map(p -> (IntegerProperty) p)
                .findFirst();

        if (ageOpt.isPresent()) {
            var ageProp = ageOpt.get();
            int current = state.getValue(ageProp);
            int max = ageProp.getPossibleValues().stream().mapToInt(i -> i).max().orElse(current);
            if (current < max) {
                world.setBlock(pos, state.setValue(ageProp, max), 2);
                world.levelEvent(2005, pos, 0);
            }
            return;
        }

        if (block instanceof BonemealableBlock fertilizable) {
            int maxTries = ModConfig.get().growth_max_tries + amplifier * ModConfig.get().growth_max_tries_per_level;
            int tries = 0;
            while (tries < maxTries) {
                state = world.getBlockState(pos);
                if (!fertilizable.isValidBonemealTarget(world, pos, state, BonemealSource.INTERACTION)) break;
                if (!fertilizable.isBonemealSuccess(world, rand, pos, state, BonemealSource.INTERACTION)) break;
                fertilizable.performBonemeal(world, rand, pos, state, BonemealSource.INTERACTION);
                tries++;
            }
            if (tries > 0)
                world.levelEvent(2005, pos, 0);
        }
    }
}