package com.matibi.potionsnrituals.effect.helper;

import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

/** Effets entretenus par un état du joueur (âge, Miasme) plutôt que par une potion. */
public final class PersistentEffects {

    private static final int DURATION = 20 * 10;
    private static final int REFRESH_BELOW = 20 * 5;

    private PersistentEffects() {
    }

    /**
     * Maintient un effet discret (ambiant, sans particules) tant qu'il est voulu, puis le retire.
     * Un même effet reçu d'une potion est visible : il n'est jamais retiré ici.
     */
    public static void keep(ServerPlayer player, Holder<MobEffect> effect, boolean wanted) {
        MobEffectInstance current = player.getEffect(effect);
        if (wanted) {
            if (current == null || current.endsWithin(REFRESH_BELOW))
                player.addEffect(new MobEffectInstance(effect, DURATION, 0, true, false, true));
        } else if (current != null && current.isAmbient() && !current.isVisible()) {
            player.removeEffect(effect);
        }
    }
}
