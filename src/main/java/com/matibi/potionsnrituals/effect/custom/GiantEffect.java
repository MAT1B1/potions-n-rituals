package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import com.matibi.potionsnrituals.effect.helper.BlockShapes;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class GiantEffect extends AttributeEffect implements TerrainEffect {
    public GiantEffect() {
        super(MobEffectCategory.NEUTRAL, 0x228B22);

        scale(Attributes.SCALE, "giant_scale", config -> config.giant_size);
        scale(Attributes.JUMP_STRENGTH, "giant_jump", config -> config.giant_jump);
        scale(Attributes.ATTACK_DAMAGE, "giant_dmg", config -> config.giant_damage);
        scale(Attributes.ATTACK_SPEED, "giant_atk_speed", config -> -config.giant_attack_speed_loss, config -> config.giant_attack_speed_min - 1);
        scale(Attributes.BLOCK_INTERACTION_RANGE, "giant_block_range", config -> config.giant_reach);
        scale(Attributes.ENTITY_INTERACTION_RANGE, "giant_entity_range", config -> config.giant_reach);
        scale(Attributes.STEP_HEIGHT, "giant_step_height", config -> config.giant_step);
        scale(Attributes.MOVEMENT_SPEED, "giant_mvt_speed", config -> config.giant_speed);
    }

    /** L'inverse du Nanisme : dalle, escalier, muret, barrière, vitre ou tapis redevient un bloc plein. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().giant_stone_reach + amplifier * ModConfig.get().giant_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            BlockState full = BlockShapes.grown(world, pos);
            if (full == null) continue;
            // Qui se tenait sur la dalle monte avec elle.
            world.setBlockAndUpdate(pos, Block.pushEntitiesUp(world.getBlockState(pos), full, world, pos));
            world.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 6, 0.5, 0.5, 0.5, 0.01);
        }
        world.playSound(null, block, SoundEvents.PUFFER_FISH_BLOW_UP, SoundSource.BLOCKS, 1.0F, 0.7F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return BlockShapes.grown(world, block) == null;
    }
}
