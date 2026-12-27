package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;

public class ReactivationEffect extends MobEffect {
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
            if (instance.getEffect().value() == this || instance.getEffect().equals(ModEffects.RESURRECTION))
                continue;
            // Une durée infinie (-1) ne se multiplie pas : elle deviendrait négative et expirerait aussitôt.
            if (instance.getDuration() < 0)
                continue;

            mob.addEffect(new MobEffectInstance(
                    instance.getEffect(),
                    (int) Math.min(Integer.MAX_VALUE, (long) instance.getDuration() * multiplier),
                    instance.getAmplifier(),
                    instance.isAmbient(),
                    instance.isVisible(),
                    instance.showIcon()
            ));
        }
        super.applyInstantaneousEffect(level, source, owner, mob, amplification, scale);
    }
}