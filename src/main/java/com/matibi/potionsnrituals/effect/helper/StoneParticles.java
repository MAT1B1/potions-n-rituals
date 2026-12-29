package com.matibi.potionsnrituals.effect.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Particules des pierres alchimiques, au moment où elles changent un bloc. */
public final class StoneParticles {

    /** Une pierre réglée sur un grand rayon change des milliers de blocs : seuls quelques-uns, au hasard, en montrent. */
    private static final int MAX_BLOCKS = 125;

    private StoneParticles() {}

    /** Tout autour du bloc. {@code changed} : le nombre de blocs que la pierre regarde cette fois-ci. */
    public static void around(ServerLevel level, ParticleOptions particle, BlockPos pos, int count, double speed, int changed) {
        if (count <= 0 || changed > MAX_BLOCKS && level.getRandom().nextInt(changed) >= MAX_BLOCKS) return;
        level.sendParticles(particle, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, count, 0.45, 0.45, 0.45, speed);
    }

    /** Éclats de ce bloc, tels qu'il en ferait en se cassant. */
    public static ParticleOptions shards(BlockState state) {
        return new BlockParticleOption(ParticleTypes.BLOCK, state);
    }
}
