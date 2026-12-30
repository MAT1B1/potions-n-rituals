package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.RedstoneAura;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

import java.util.List;

/** Le porteur alimente la redstone comme un bloc de redstone posé là où il se tient (voir RedstoneAura). */
public class ActivationEffect extends MobEffect implements TerrainEffect {
    public ActivationEffect() {
        super(MobEffectCategory.NEUTRAL, 0xD01B0B);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel level, @NonNull LivingEntity entity, int amplifier) {
        RedstoneAura.track(entity);
        return true;
    }

    /** Le bloc touché devient pour un moment un bloc de redstone. */
    @Override
    public void useOnBlock(ServerLevel level, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().activation_stone_reach + amplifier * ModConfig.get().activation_stone_reach_per_level;
        List<BlockPos> zone = TerrainEffect.cube(block, radius);
        for (BlockPos pos : zone) {
            if (level.getBlockState(pos).isAir()) continue;
            RedstoneAura.powerBlock(level, pos, durationOnBlock());
            StoneParticles.around(level, DustParticleOptions.REDSTONE, pos, 20, 0.0, zone.size());
        }
        level.playSound(null, block, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 0.5F, 0.8F);
    }

    @Override
    public int durationOnBlock() {
        return Math.max(1, ModConfig.get().activation_stone_duration);
    }
}
