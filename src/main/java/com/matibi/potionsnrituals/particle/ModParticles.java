package com.matibi.potionsnrituals.particle;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModParticles {
    /**
     * Échappe au réglage « Particules », qui en supprime au hasard : perdre un cercle entier se verrait.
     * Celles qu'il sème, elles, y obéissent.
     */
    public static final ParticleType<RingParticleOptions> RING = Registry.register(BuiltInRegistries.PARTICLE_TYPE, ModUtils.id("ring"),
            FabricParticleTypes.complex(true, RingParticleOptions.CODEC, RingParticleOptions.STREAM_CODEC));

    private ModParticles() {}

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering particles for " + PotionsNRituals.MOD_ID);
    }
}
