package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ClumsinessEffect extends MobEffect implements TerrainEffect {
    public ClumsinessEffect() {
        super(MobEffectCategory.HARMFUL, 0x484957);
    }

    /** Le bloc glisse comme la glace, un moment. Voir DisguiseBlock. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int ticks = durationOnBlock();
        int radius = ModConfig.get().clumsiness_stone_reach + amplifier * ModConfig.get().clumsiness_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            if (isBlockNonApplicable(world, pos)) continue;
            ModBlocks.SLIPPERY.disguise(world, pos, ticks);
            world.sendParticles(ParticleTypes.SPLASH, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 4, 0.4, 0.0, 0.4, 0.0);
        }
        world.playSound(null, block, SoundEvents.HONEY_BLOCK_SLIDE, SoundSource.BLOCKS, 1.0F, 1.2F);
    }

    /** Il faut pouvoir marcher dessus. */
    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !DisguiseBlock.canDisguise(world, block)
                || !world.getBlockState(block.above()).getCollisionShape(world, block.above()).isEmpty();
    }

    @Override
    public int durationOnBlock() {
        return Math.max(1, ModConfig.get().clumsiness_stone_duration);
    }
}
