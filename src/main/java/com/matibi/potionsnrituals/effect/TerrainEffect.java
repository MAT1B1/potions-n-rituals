package com.matibi.potionsnrituals.effect;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public interface TerrainEffect {

    /** Les effets vanilla n'ont pas de classe à eux où écrire leur action. */
    Map<Holder<MobEffect>, TerrainEffect> VANILLA = Map.of(
            MobEffects.LEVITATION, new LevitationTerrain(),
            MobEffects.GLOWING, new GlowingTerrain()
    );

    /** Ce que l'effet fait au terrain quand une pierre alchimique le porte, ou null s'il n'y fait rien. */
    static @Nullable TerrainEffect of(Holder<MobEffect> effect) {
        return effect.value() instanceof TerrainEffect terrain ? terrain : VANILLA.get(effect);
    }

    default void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {}

    /** À redéfinir quand l'action dépend du joueur ou de la face touchée. */
    default void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        useOnBlock(world, block, duration, amplifier);
    }

    /** Vrai si l'action vise le joueur lui-même : un distributeur ne peut alors rien en faire. */
    default boolean needsPlayer() {
        return false;
    }

    default boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return false;
    }
}
