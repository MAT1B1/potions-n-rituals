package com.matibi.potionsnrituals.effect.helper;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.List;

/** La glace de la pierre de Gel, de plus en plus dense du bord vers le centre. */
public final class IceLayers {

    private static final List<Block> ICES = List.of(Blocks.BRITTLE_ICE, Blocks.ICE, Blocks.PACKED_ICE, Blocks.BLUE_ICE);

    private IceLayers() {}

    /**
     * Le rayon se partage entre les quatre glaces, la moins dense servie la première : 5 donne 2 blocs de glace cassante
     * au bord, puis 1 de chaque. Le bloc du centre a un cran de plus que ce qui l'entoure.
     */
    public static Block at(int radius, int distance) {
        int depth = radius - distance;
        for (int i = 0; i < ICES.size() && distance > 0; i++) {
            depth -= (radius + ICES.size() - 1 - i) / ICES.size();
            if (depth < 0) return ICES.get(i);
        }
        return ICES.get(Math.clamp(radius, 0, ICES.size() - 1));
    }
}
