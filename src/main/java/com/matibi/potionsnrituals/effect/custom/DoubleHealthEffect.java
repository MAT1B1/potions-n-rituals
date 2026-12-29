package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class DoubleHealthEffect extends MobEffect {
    public DoubleHealthEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xf4c542);
    }

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int tickCount, int amplification) {
        return true;
    }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel level, @Nullable Entity effectEntity,
                                        @Nullable Entity attacker, @NonNull LivingEntity target,
                                        int amplifier, double proximity) {
        applyDoubleHealth(target, amplifier);
        // Pas d'appel à super : il rejouerait applyEffectTick, donc l'effet une seconde fois.
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel level, @NonNull LivingEntity entity, int amplifier) {
        applyDoubleHealth(entity, amplifier);
        return super.applyEffectTick(level, entity, amplifier);
    }

    /** Vrai tant qu'il reste des cœurs de la dernière prise. L'absorption d'une pomme dorée, elle, a une durée. */
    public static boolean isActive(LivingEntity entity) {
        MobEffectInstance absorption = entity.getEffect(MobEffects.ABSORPTION);
        return absorption != null && absorption.isInfiniteDuration() && entity.getAbsorptionAmount() > 0;
    }

    private static void applyDoubleHealth(LivingEntity target, int amplifier) {
        if (isActive(target)) return;
        // Par défaut, autant d'absorption que de vie max actuelle (deux fois plus au niveau II).
        float bonus = Math.max(target.getAbsorptionAmount(), target.getMaxHealth() * ModConfig.get().double_health_bonus * (amplifier + 1));
        // L'Absorption vanilla plafonne à 4 points par niveau : on prend le niveau qui suffit, puis on règle au point près.
        int level = Math.clamp(Mth.ceil(bonus / 4.0F) - 1, 0, MobEffectInstance.MAX_AMPLIFIER);
        target.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, -1, level, false, false, false));
        target.setAbsorptionAmount(bonus);
    }
}