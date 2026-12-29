package com.matibi.potionsnrituals.effect.helper;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.phys.Vec3;

/** Orbes d'une XP déjà gagnée puis rangée : ni Boost d'XP ni l'âge ne la multiplient, sinon la ranger en boucle en créerait. */
public final class ExactXpOrbs {

    private static final String TAG = "potions-n-rituals.exact_xp";

    private ExactXpOrbs() {}

    public static void award(ServerLevel level, Vec3 pos, Vec3 direction, int points) {
        while (points > 0) {
            int value = ExperienceOrb.getExperienceValue(points);
            points -= value;
            ExperienceOrb orb = new ExperienceOrb(level, pos, direction, value);
            orb.addTag(TAG);
            level.addFreshEntity(orb);
        }
    }

    public static boolean isExact(Entity orb) {
        return orb.entityTags().contains(TAG);
    }
}
