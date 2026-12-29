package com.matibi.potionsnrituals.effect;

import com.matibi.potionsnrituals.block.custom.StoneGlowBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** Action de la pierre de Surbrillance : une lueur invisible contre chaque face libre, qui tient tant que le bloc est là. */
final class GlowingTerrain implements TerrainEffect {

    @Override
    public void useOnBlock(ServerLevel level, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().glowing_stone_reach + amplifier * ModConfig.get().glowing_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius))
            if (pos.equals(block) || level.getBlockState(pos).isSolidRender()) light(level, pos);
        level.playSound(null, block, SoundEvents.GLOW_INK_SAC_USE, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static void light(ServerLevel level, BlockPos block) {
        for (Direction side : Direction.values()) {
            BlockPos pos = block.relative(side);
            if (!isFree(level, pos)) continue;
            boolean water = level.getFluidState(pos).is(Fluids.WATER);
            level.setBlock(pos, ModBlocks.STONE_GLOW.defaultBlockState()
                    .setValue(StoneGlowBlock.HOST, side.getOpposite())
                    .setValue(LightBlock.WATERLOGGED, water), Block.UPDATE_ALL);
        }
        level.sendParticles(ParticleTypes.GLOW, block.getX() + 0.5, block.getY() + 0.5, block.getZ() + 0.5, 20, 0.5, 0.5, 0.5, 0.0);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel level, BlockPos block) {
        for (Direction side : Direction.values())
            if (isFree(level, block.relative(side))) return false;
        return true;
    }

    private static boolean isFree(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !level.isOutsideBuildHeight(pos) && (state.isAir() || state.is(Blocks.WATER) && state.getFluidState().isSource());
    }
}
