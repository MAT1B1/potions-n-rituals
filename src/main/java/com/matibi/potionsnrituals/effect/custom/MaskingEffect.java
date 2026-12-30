package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.block.custom.spectral.SpectralBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class MaskingEffect extends MobEffect implements TerrainEffect {
    public MaskingEffect() {super(MobEffectCategory.NEUTRAL, 0x444444);}

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        applyMasking(entity);
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel level, @Nullable Entity source, @Nullable Entity owner, @NonNull LivingEntity mob, int amplification, double scale) {
        // Pas d'appel à super : il rejouerait applyEffectTick, donc l'effet une seconde fois.
        applyMasking(mob);
    }

    private static void applyMasking(LivingEntity mob) {
        List<MobEffectInstance> effects = mob.getActiveEffects().stream()
                .filter(e -> !e.getEffect().equals(ModEffects.MASKING)
                        && !ModUtils.isListed(ModConfig.get().masking_exceptions, e.getEffect()))
                .map(e -> new MobEffectInstance(
                        e.getEffect(),
                        e.getDuration(),
                        e.getAmplifier(),
                        e.isAmbient(),
                        false,
                        false
                ))
                .toList();

        // Pas de removeEffect : cela déclencherait onEffectRemoved (grossesse, berserk...). addEffect fusionne et met à jour la visibilité.
        effects.forEach(effect -> AgingManager.addEffectUnscaled(mob, effect));
    }

    /** Le bloc s'efface et laisse passer. Il revient de lui-même : voir SpectralBlock. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().masking_stone_reach + amplifier * ModConfig.get().masking_stone_reach_per_level;
        List<BlockPos> zone = TerrainEffect.cube(block, radius);
        for (BlockPos pos : zone) {
            if (isBlockNonApplicable(world, pos)) continue;
            ModBlocks.SPECTRAL.fade(world, pos);
            StoneParticles.around(world, ParticleTypes.SMOKE, pos, 20, 0.0, zone.size());
        }
        world.playSound(null, block, SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.BLOCKS, 0.6F, 0.8F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !SpectralBlock.canFade(world, block);
    }

    @Override
    public int durationOnBlock() {
        return Math.max(1, ModConfig.get().masking_passage_duration);
    }
}
