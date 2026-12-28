package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.function.ToIntFunction;

/** Minerai que Détection de minerais repère toujours. Chaque joueur garde ses couleurs. */
public enum Ore {
    COAL(config -> config.coal_color),
    IRON(config -> config.iron_color),
    GOLD(config -> config.gold_color),
    DIAMOND(config -> config.diamond_color),
    EMERALD(config -> config.emerald_color),
    LAPIS(config -> config.lapis_color),
    REDSTONE(config -> config.redstone_color),
    COPPER(config -> config.copper_color),
    ANCIENT_DEBRIS(config -> config.ancient_debris_color),
    QUARTZ(config -> config.quartz_color);

    private final ToIntFunction<ModConfig> color;

    Ore(ToIntFunction<ModConfig> color) {
        this.color = color;
    }

    public int color() {
        return this.color.applyAsInt(ModConfig.local());
    }

    public static @Nullable Ore of(BlockState state) {
        if (state.is(Blocks.COAL_ORE) || state.is(Blocks.DEEPSLATE_COAL_ORE))         return COAL;
        if (state.is(BlockTags.IRON_ORES))                                            return IRON;
        if (state.is(BlockTags.GOLD_ORES))                                            return GOLD;
        if (state.is(Blocks.DIAMOND_ORE) || state.is(Blocks.DEEPSLATE_DIAMOND_ORE))   return DIAMOND;
        if (state.is(Blocks.EMERALD_ORE) || state.is(Blocks.DEEPSLATE_EMERALD_ORE))   return EMERALD;
        if (state.is(Blocks.LAPIS_ORE) || state.is(Blocks.DEEPSLATE_LAPIS_ORE))       return LAPIS;
        if (state.is(Blocks.REDSTONE_ORE) || state.is(Blocks.DEEPSLATE_REDSTONE_ORE)) return REDSTONE;
        if (state.is(BlockTags.COPPER_ORES))                                          return COPPER;
        if (state.is(Blocks.ANCIENT_DEBRIS))                                          return ANCIENT_DEBRIS;
        if (state.is(Blocks.NETHER_QUARTZ_ORE))                                       return QUARTZ;
        return null;
    }
}
