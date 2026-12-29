package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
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
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

public class ReactivationEffect extends MobEffect implements TerrainEffect {
    public ReactivationEffect() {
        super(MobEffectCategory.NEUTRAL, 0x7F00FF);
    }

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel level, @Nullable Entity source, @Nullable Entity owner, LivingEntity mob, int amplification, double scale) {
        int multiplier = ModConfig.get().reactivation_duration + amplification * ModConfig.get().reactivation_duration_per_level;
        Collection<MobEffectInstance> snapshot = java.util.List.copyOf(mob.getActiveEffects());
        for (MobEffectInstance instance : snapshot) {
            if (instance.getEffect().value() == this || ModConfig.get().reactivation_blacklist.contains(instance.getEffect()))
                continue;
            // Une durée infinie (-1) ne se multiplie pas : elle deviendrait négative et expirerait aussitôt.
            if (instance.getDuration() < 0)
                continue;

            // Sans plafond, chaque prise doublerait la précédente.
            int duration = (int) Math.min(ModConfig.get().reactivation_max_duration, (long) instance.getDuration() * multiplier);
            if (duration <= instance.getDuration()) continue;

            AgingManager.addEffectUnscaled(mob, new MobEffectInstance(
                    instance.getEffect(),
                    duration,
                    instance.getAmplifier(),
                    instance.isAmbient(),
                    instance.isVisible(),
                    instance.showIcon()
            ));
        }
        super.applyInstantaneousEffect(level, source, owner, mob, amplification, scale);
    }

    /** Un générateur d'épreuve qui se repose est prêt tout de suite, comme si son repos était fini. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().reactivation_stone_reach + amplifier * ModConfig.get().reactivation_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius))
            if (!isBlockNonApplicable(world, pos)) restart(world, pos);
        world.playSound(null, block, SoundEvents.TRIAL_SPAWNER_DETECT_PLAYER, SoundSource.BLOCKS, 1.0F, 0.8F);
    }

    private static void restart(ServerLevel world, BlockPos block) {
        if (!(world.getBlockEntity(block) instanceof TrialSpawnerBlockEntity entity)) return;
        TrialSpawner spawner = entity.getTrialSpawner();
        spawner.removeOminous(world, block);
        spawner.getStateData().reset();
        spawner.setState(world, TrialSpawnerState.WAITING_FOR_PLAYERS);
        world.sendParticles(ParticleTypes.WITCH, block.getX() + 0.5, block.getY() + 0.5, block.getZ() + 0.5, 30, 0.5, 0.5, 0.5, 0.1);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !(world.getBlockEntity(block) instanceof TrialSpawnerBlockEntity entity)
                || entity.getTrialSpawner().getState() != TrialSpawnerState.COOLDOWN;
    }
}
