package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.IceLayers;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.FreezingMobEffect;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

/** Donne à l'effet Freezing vanilla son action de pierre alchimique : changer les sources d'eau en glace, plus dense au centre. */
@Mixin(FreezingMobEffect.class)
public abstract class FreezingEffectMixin implements TerrainEffect {

    @Override
    public boolean targetWater() {
        return true;
    }

    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = pnr$radius(amplifier);
        // Relevées avant de geler : l'eau qui touche de la glace compactée ou bleue devient aussitôt cassante.
        List<BlockPos> sources = TerrainEffect.cube(block, radius).stream().filter(pos -> pnr$isSource(world, pos)).toList();
        for (BlockPos pos : sources) {
            int distance = pos.distChessboard(block);
            world.setBlock(pos, IceLayers.at(radius, distance).defaultBlockState(), 3);
            StoneParticles.around(world, ParticleTypes.SNOWFLAKE, pos, 3 + 9 * (radius - distance) / Math.max(1, radius), 0.02, sources.size());
        }
        world.playSound(null, block, SoundEvents.BRITTLE_ICE_CRACK, SoundSource.BLOCKS, 1.0F, 0.8F);
    }

    @Override
    public boolean refuses(ServerLevel world, @Nullable Player player, BlockPos block, int amplifier) {
        return TerrainEffect.cube(block, pnr$radius(amplifier)).stream().noneMatch(pos -> pnr$isSource(world, pos));
    }

    @Unique
    private static int pnr$radius(int amplifier) {
        ModConfig cfg = ModConfig.get();
        return cfg.freezing_stone_reach + amplifier * cfg.freezing_stone_reach_per_level;
    }

    /** Un coffre ou une plante immergés contiennent aussi de l'eau : seule une vraie source gèle. */
    @Unique
    private static boolean pnr$isSource(ServerLevel world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return state.is(Blocks.WATER) && state.getFluidState().isSource();
    }
}
