package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class HydrophobiaEffect extends MobEffect implements TerrainEffect {
    public HydrophobiaEffect() {
        super(MobEffectCategory.HARMFUL, 0x2A7FFF);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        if (entity.isInWater() || entity.isInWaterOrRain()) {
            float damage = ModConfig.get().hydrophobia_damage + amplifier * ModConfig.get().hydrophobia_damage_per_level;
            entity.hurtServer(world, world.damageSources().drown(), damage);
        }
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean targetWater() {
        return true;
    }

    /** Absorbe l'eau autour. Un bloc immergé reste, sans son eau. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        List<BlockPos> zone = zone(block, amplifier);
        for (BlockPos pos : zone) {
            if (!isWater(world, pos)) continue;
            absorb(world, pos);
            if (isWater(world, pos)) continue;
            StoneParticles.around(world, ParticleTypes.SPLASH, pos, 8, 0.0, zone.size());
            StoneParticles.around(world, ParticleTypes.CLOUD, pos, 2, 0.02, zone.size());
        }
        world.playSound(null, block, SoundEvents.SPONGE_ABSORB, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    @Override
    public boolean refuses(ServerLevel world, @Nullable Player player, BlockPos block, int amplifier) {
        return zone(block, amplifier).stream().noneMatch(pos -> isWater(world, pos));
    }

    private static List<BlockPos> zone(BlockPos block, int amplifier) {
        ModConfig cfg = ModConfig.get();
        return TerrainEffect.cube(block, cfg.hydrophobia_stone_reach + amplifier * cfg.hydrophobia_stone_reach_per_level);
    }

    private static boolean isWater(ServerLevel world, BlockPos pos) {
        return world.getFluidState(pos).is(FluidTags.WATER);
    }

    /** Les plantes qui ne vivent que dans l'eau tombent en objet. */
    private static void absorb(ServerLevel world, BlockPos pos) {
        if (!isWater(world, pos)) return;
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof BucketPickup bucket && !bucket.pickupBlock(null, world, pos, state).isEmpty()) return;
        if (!(state.getBlock() instanceof LiquidBlock)) {
            if (!state.is(Blocks.KELP) && !state.is(Blocks.KELP_PLANT) && !state.is(Blocks.SEAGRASS) && !state.is(Blocks.TALL_SEAGRASS)) return;
            Block.dropResources(state, world, pos);
        }
        world.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
    }
}
