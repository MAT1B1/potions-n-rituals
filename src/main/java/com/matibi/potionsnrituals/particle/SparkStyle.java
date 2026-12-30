package com.matibi.potionsnrituals.particle;

import com.google.gson.annotations.SerializedName;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Locale;

/** Particules semées le long d'un cercle. Seules la poussière et la lueur prennent une couleur. */
public enum SparkStyle implements StringRepresentable {
    @SerializedName("none") NONE,
    @SerializedName("dust") DUST,
    @SerializedName("glow") GLOW,
    @SerializedName("star") STAR,
    @SerializedName("flame") FLAME,
    @SerializedName("soul_flame") SOUL_FLAME;

    public static final Codec<SparkStyle> CODEC = StringRepresentable.fromEnum(SparkStyle::values);
    private static final int GLOW_TICKS = 8;

    /** @param target là où glisse une lueur ; les autres restent sur place */
    public @Nullable ParticleOptions create(int color, float size, Vec3 target) {
        return switch (this) {
            case NONE -> null;
            case DUST -> new DustParticleOptions(color, size);
            case GLOW -> new TrailParticleOption(target, color, GLOW_TICKS);
            case STAR -> ParticleTypes.END_ROD;
            case FLAME -> ParticleTypes.SMALL_FLAME;
            case SOUL_FLAME -> ParticleTypes.SOUL_FIRE_FLAME;
        };
    }

    @Override
    public @NonNull String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }
}
