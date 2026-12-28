package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class MaskingEffect extends MobEffect {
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
}
