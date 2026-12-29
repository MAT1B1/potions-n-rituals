package com.matibi.potionsnrituals.effect.helper;

import net.minecraft.server.level.ServerPlayer;

/** Prend et rend l'XP d'un joueur au point près, sans passer par le gain d'XP que d'autres effets multiplient. */
public final class StoredXp {

    private StoredXp() {}

    /** Tous les points du joueur, niveaux compris. */
    public static int points(ServerPlayer player) {
        double level = player.experienceLevel;
        double total = level <= 16 ? level * level + 6 * level
                : level <= 31 ? 2.5 * level * level - 40.5 * level + 360
                : 4.5 * level * level - 162.5 * level + 2220;
        return (int) Math.min(Integer.MAX_VALUE, total + Math.round(player.experienceProgress * player.getXpNeededForNextLevel()));
    }

    public static int take(ServerPlayer player) {
        int points = points(player);
        set(player, 0);
        player.totalExperience = 0;
        return points;
    }

    public static void give(ServerPlayer player, int points) {
        set(player, (long) points(player) + points);
        player.totalExperience = (int) Math.min(Integer.MAX_VALUE, (long) player.totalExperience + points);
    }

    private static void set(ServerPlayer player, long points) {
        int level = 0;
        player.setExperienceLevels(level);
        while (points >= player.getXpNeededForNextLevel()) {
            points -= player.getXpNeededForNextLevel();
            player.setExperienceLevels(++level);
        }
        player.setExperiencePoints((int) points);
    }
}
