package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import com.matibi.potionsnrituals.particle.RingParticleOptions;
import com.matibi.potionsnrituals.particle.RingStyle;
import com.matibi.potionsnrituals.particle.SparkStyle;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ChronosBenedictionEffect extends MobEffect implements ActiveEffect {
    private static final int COLOR = 0x9FB4E0;
    /** Ticks que met l'onde à atteindre le bord, où un cercle la remplace. */
    private static final int WAVE = 12;

    public ChronosBenedictionEffect() {
        super(MobEffectCategory.BENEFICIAL, COLOR);
    }

    @Override
    public boolean useOnKeybind(ServerLevel world, Player player, int duration, int amplifier) {
        ModConfig config = ModConfig.get();
        double radius = config.chronos_range + config.chronos_range_per_level * amplifier;
        int ticks = Math.max(1, config.chronos_duration);
        Vec3 center = player.getBoundingBox().getCenter();
        // Vu à plat depuis les yeux, un cercle à mi-hauteur ne serait qu'un trait.
        Vec3 ground = player.position().add(0, 0.12, 0);

        TimeBubbles.open(world, player.getUUID(), center, radius, ticks);
        world.playSound(null, center.x, center.y, center.z, SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 1.5F, 0.6F);
        show(world, ground, new RingParticleOptions(SparkStyle.GLOW, RingStyle.TRAIL, COLOR, COLOR, 0.05F)
                .radius(0.5F, (float) radius).width(1.5F).lasting(WAVE).sparks(16, 1));
        if (ticks > WAVE) TickManager.runLater(WAVE - 4, _ -> show(world, ground,
                new RingParticleOptions(SparkStyle.GLOW, RingStyle.RUNES, COLOR, COLOR, 0.004F)
                        .radius((float) radius, (float) radius).width(1.5F).lasting(ticks - WAVE + 4).sparks(6, 1)));
        return true;
    }

    private static void show(ServerLevel world, Vec3 pos, RingParticleOptions ring) {
        world.sendParticles(ring, true, true, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
    }

    @Override
    public int[] getCooldowns(int amplifier) {
        return new int[]{
                ModConfig.get().chronos_short_cooldown,
                ModConfig.get().chronos_cooldown,
                ModConfig.get().chronos_long_cooldown
        };
    }
}
