package com.matibi.potionsnrituals.ritual.staging;

import net.minecraft.world.phys.Vec3;

/** Où et comment dessiner l'objet d'un piédestal pendant un rituel. */
public final class ItemPose {
    public Vec3 position;
    /** Rotation ajoutée à celle au repos, en degrés. */
    public float spin = 0;
    public float scale = 1;

    public ItemPose(Vec3 position) {
        this.position = position;
    }
}
