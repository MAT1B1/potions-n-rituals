package com.matibi.potionsnrituals.effect.custom;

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
import net.minecraft.world.level.block.state.BlockState;

public class RealityCheckEffect extends MobEffect implements TerrainEffect {
    public RealityCheckEffect() {
        super(MobEffectCategory.HARMFUL, 0x8B4513);
    }

    /** Un passage masqué ou un sol glissant redevient un vrai bloc. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().reality_check_stone_reach + amplifier * ModConfig.get().reality_check_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            BlockState state = world.getBlockState(pos);
            if (!isIllusion(state)) continue;
            world.scheduleTick(pos, state.getBlock(), 1);
            world.sendParticles(ParticleTypes.ENCHANTED_HIT, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.6, 0.6, 0.6, 0.0);
        }
        world.playSound(null, block, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.BLOCKS, 1.5F, 0.8F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !isIllusion(world.getBlockState(block));
    }

    private static boolean isIllusion(BlockState state) {
        return state.is(ModBlocks.VEILED) || state.is(ModBlocks.SLIPPERY);
    }
}
