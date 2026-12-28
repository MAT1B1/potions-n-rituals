package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Blocs que Détection de minerais cherche en plus des minerais, écrits « bloc=#couleur » dans la config. */
public final class OreBlocks {

    private record Parsed(List<String> lines, Map<Block, Integer> colors) {}

    private static volatile @Nullable Parsed parsed;

    private OreBlocks() {}

    /** Une ligne mal écrite est ignorée. */
    public static Map<Block, Integer> of(ModConfig config) {
        Parsed current = parsed;
        if (current != null && current.lines.equals(config.ore_blocks)) return current.colors;
        Map<Block, Integer> colors = new HashMap<>();
        for (String line : config.ore_blocks) {
            Identifier id = Identifier.tryParse(name(line));
            if (id != null) BuiltInRegistries.BLOCK.getOptional(id).ifPresent(block -> colors.put(block, color(line)));
        }
        parsed = new Parsed(List.copyOf(config.ore_blocks), Map.copyOf(colors));
        return colors;
    }

    public static String name(String line) {
        return line.split("=", 2)[0].strip();
    }

    /** Blanc si la couleur manque ou ne se lit pas. */
    public static int color(String line) {
        String[] parts = line.split("=", 2);
        String hex = parts.length < 2 ? "" : parts[1].strip().replace("#", "");
        return hex.matches("[0-9a-fA-F]{6}") ? Integer.parseInt(hex, 16) : 0xFFFFFF;
    }

    public static String line(String name, int color) {
        return name + String.format(Locale.ROOT, "=#%06X", color & 0xFFFFFF);
    }

    /** Couleur de la lueur chez ce joueur : son choix, sinon celui du serveur, sinon celle du minerai. */
    public static int glow(Block block) {
        Integer color = of(ModConfig.local()).get(block);
        if (color == null) color = of(ModConfig.get()).get(block);
        if (color != null) return color;
        Ore ore = Ore.of(block.defaultBlockState());
        return ore == null ? 0xFFFFFF : ore.color();
    }
}
