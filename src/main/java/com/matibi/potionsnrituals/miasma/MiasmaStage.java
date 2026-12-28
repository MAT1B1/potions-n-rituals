package com.matibi.potionsnrituals.miasma;

import com.matibi.potionsnrituals.config.ModConfig;

import java.util.Locale;

/** Paliers de gravité du Miasme ; chaque palier garde les malus des précédents. */
public enum MiasmaStage {
    HEALTHY(0xFFFFFFFF),
    IRRITATION(0xFFE3D26F),
    INTOXICATION(0xFFE09A4B),
    POISONING(0xFFB566D9),
    OVERDOSE(0xFFE04545);

    private final int color;

    MiasmaStage(int color) {
        this.color = color;
    }

    public int color() {
        return color;
    }

    /** Taux de Miasme à partir duquel le palier commence. */
    public float threshold() {
        ModConfig cfg = ModConfig.get();
        return switch (this) {
            case HEALTHY -> 0.0f;
            case IRRITATION -> cfg.miasma_irritation_threshold;
            case INTOXICATION -> cfg.miasma_intoxication_threshold;
            case POISONING -> cfg.miasma_poisoning_threshold;
            case OVERDOSE -> cfg.miasma_overdose_threshold;
        };
    }

    public static MiasmaStage of(float miasma) {
        MiasmaStage[] stages = values();
        for (int i = stages.length - 1; i > 0; i--)
            if (miasma >= stages[i].threshold()) return stages[i];
        return HEALTHY;
    }

    public String translationKey() {
        return "message.potions-n-rituals.miasma.stage." + name().toLowerCase(Locale.ROOT);
    }
}
