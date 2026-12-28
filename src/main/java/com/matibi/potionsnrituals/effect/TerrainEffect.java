package com.matibi.potionsnrituals.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public interface TerrainEffect {

    TerrainEffect LEVITATION = new LevitationTerrain();

    /** Ce que l'effet fait au terrain quand une pierre alchimique le porte, ou null s'il n'y fait rien. */
    static @Nullable TerrainEffect of(Holder<MobEffect> effect) {
        if (effect.value() instanceof TerrainEffect terrain) return terrain;
        return effect == MobEffects.LEVITATION ? LEVITATION : null;
    }

    default void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {}

    default void useOnBlock(ServerLevel world, Player player, BlockPos block, int duration, int amplifier) {
        useOnBlock(world, block, duration, amplifier);
    }

    default boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return false;
    }
}
