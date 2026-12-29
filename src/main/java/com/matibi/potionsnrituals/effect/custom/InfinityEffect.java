package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.util.AttributeUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class InfinityEffect extends MobEffect {
    public InfinityEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9f00ff);
    }

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        applyEffect(entity);
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, @NonNull LivingEntity target, int amplifier, double proximity) {
        applyEffect(target);
        // Pas d'appel à super : il rejouerait applyEffectTick, donc l'effet une seconde fois.
    }

    private static void applyEffect(LivingEntity target) {
        List<MobEffectInstance> snapshot = List.copyOf(target.getActiveEffects());

        double cost = 0;

        for (MobEffectInstance effect : snapshot) {
            if (ModConfig.get().infinity_blacklist.contains(effect.getEffect())) continue;
            if (effect.getEffect().equals(ModEffects.INFINITY)) continue;

            if (effect.getDuration() <= 0 ) continue;
            // Un effet refusé (Contre-effet) ne coûte pas de vie.
            if (target.addEffect(new MobEffectInstance(
                    effect.getEffect(),
                    -1,
                    effect.getAmplifier(),
                    effect.isAmbient(),
                    effect.isVisible(),
                    effect.showIcon()
            ))) cost++;
        }
        if (!(target instanceof Player player)) return;

        cost *= ModConfig.get().max_health_lost_per_effect;
        if (AttributeUtils.canLoseHealth(player, cost) || player.getAbilities().invulnerable)
            AttributeUtils.changeHealthBy(player, -cost);
        else if (player.level() instanceof ServerLevel level)
            // Même source que /kill : la vie elle-même est dépensée, ni Totem, ni Résurrection, ni Berserk, ni Horcruxe n'y répondent.
            player.hurtServer(level, level.damageSources().genericKill(), Float.MAX_VALUE);
    }
}