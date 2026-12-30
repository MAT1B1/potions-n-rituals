package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.custom.flame.Flames;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;

public class AsthmaEffect extends MobEffect implements TerrainEffect {
    public AsthmaEffect() {
        super(MobEffectCategory.HARMFUL, 0x5A5A5A);
    }

    /** Étouffe un feu, un feu de camp, une bougie, une torche ou une lanterne. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().asthma_stone_reach + amplifier * ModConfig.get().asthma_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(burning(world, block), radius)) {
            BlockState state = world.getBlockState(pos);
            if (!isBurning(state)) continue;
            switch (state.getBlock()) {
                case CampfireBlock _ -> {
                    CampfireBlock.douse(null, world, pos, state);
                    world.setBlockAndUpdate(pos, state.setValue(CampfireBlock.LIT, false));
                }
                case AbstractCandleBlock _ -> AbstractCandleBlock.extinguish(null, state, world, pos);
                case BaseFireBlock _ -> world.removeBlock(pos, false);
                default -> world.setBlockAndUpdate(pos, Flames.doused(state));
            }
            world.sendParticles(ParticleTypes.LARGE_SMOKE, pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 5, 0.25, 0.2, 0.25, 0.01);
        }
        world.playSound(null, block, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 0.7F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !isBurning(world.getBlockState(burning(world, block)));
    }

    /** Ce qui brûle sur le bloc touché, sinon le bloc lui-même. */
    private static BlockPos burning(ServerLevel world, BlockPos block) {
        return !isBurning(world.getBlockState(block)) && isBurning(world.getBlockState(block.above())) ? block.above() : block;
    }

    private static boolean isBurning(BlockState state) {
        return state.getBlock() instanceof BaseFireBlock || CampfireBlock.isLitCampfire(state) || AbstractCandleBlock.isLit(state)
                || Flames.doused(state) != null;
    }
}
