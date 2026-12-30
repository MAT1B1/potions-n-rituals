package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.particle.RingParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.OptionalInt;

public class ResonanceEffect extends MobEffect {
    private static final int COLOR = 0xC29DC7;
    /** L'orbite est renvoyée avant de s'éteindre : elle paraît continue, et disparaît peu après l'effet. */
    private static final int ORBIT_RENEWAL = 10, ORBIT_DURATION = 20;

    public ResonanceEffect() {
        super(MobEffectCategory.NEUTRAL, COLOR);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, LivingEntity entity, int amplifier) {
        int maxRadius = ModConfig.get().resonance_radius + amplifier * ModConfig.get().resonance_radius_per_level;

        Collection<MobEffectInstance> effects = entity.getActiveEffects().stream()
                .filter(e -> !e.getEffect().equals(ModEffects.RESONANCE) && e.getDuration() > 0)
                .toList();

        for (RingParticleOptions ring : rings(entity, amplifier, maxRadius, effects, world.getGameTime()))
            world.sendParticles(ring, entity.getX(), entity.getY(), entity.getZ(), 1, 0, 0, 0, 0);

        MobEffectInstance self = entity.getEffect(ModEffects.RESONANCE);
        if (self != null && entity.tickCount % 40 == 0 && !effects.isEmpty()) {
            List<LivingEntity> nearby = world.getEntitiesOfClass(
                    LivingEntity.class,
                    entity.getBoundingBox().inflate(maxRadius),
                    e -> e != entity && e.isAlive()
            );
            for (LivingEntity target : nearby) {
                for (MobEffectInstance effect : effects) {
                    MobEffectInstance copy = new MobEffectInstance(
                            effect.getEffect(),
                            Math.max(1, effect.getDuration() / 2),
                            effect.getAmplifier()
                    );
                    target.addEffect(copy);
                }
            }
        }
        return true;
    }

    /** Les cercles à envoyer à ce tick, le plus souvent aucun : chaque client anime ensuite les siens. */
    public static List<RingParticleOptions> rings(LivingEntity entity, int amplifier, float radius,
                                                  Collection<MobEffectInstance> effects, long gameTime) {
        ModConfig config = ModConfig.get();
        // Décalés d'un porteur à l'autre, pour ne pas tous partir au même tick.
        long time = gameTime + (entity.getId() & 7);
        int period = Math.max(8, config.pulse_period - amplifier * 2);
        boolean pulses = time % period == 0, orbits = time % ORBIT_RENEWAL == 0;
        if (!pulses && !orbits) return List.of();

        OptionalInt mixed = PotionContents.getColorOptional(effects);
        OptionalInt pulse = config.pulse_effect_colors ? mixed : OptionalInt.empty();
        OptionalInt orbit = config.orbit_effect_colors ? mixed : OptionalInt.empty();
        List<RingParticleOptions> rings = new ArrayList<>();
        if (pulses) rings.add(new RingParticleOptions(config.pulse_particle, config.pulse_ring,
                color(pulse, config.pulse_particle_color), color(pulse, config.pulse_ring_color), config.pulse_ring_speed)
                .radius(0.5F, radius).width(config.pulse_ring_width).lasting(period)
                .sparks(config.pulse_particles, config.scale_pulse)
                .following(entity, entity.getBbHeight() * 0.55F));
        if (orbits) rings.add(new RingParticleOptions(config.orbit_particle, config.orbit_ring,
                color(orbit, config.orbit_particle_color), color(orbit, config.orbit_ring_color),
                (float) config.orbit_speed_base + amplifier * 0.02F)
                .radius(radius, radius).width(config.orbit_ring_width).lasting(ORBIT_DURATION)
                .sparks(config.orbit_particles, config.scale_orbit)
                .following(entity, entity.getBbHeight() * 0.6F));
        rings.removeIf(RingParticleOptions::isEmpty);
        return rings;
    }

    private static int color(OptionalInt mixed, int chosen) {
        return mixed.orElse(chosen) & 0xFFFFFF;
    }
}
