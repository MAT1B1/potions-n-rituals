package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.BlockFamilies;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Passe d'un bloc plein à sa dalle (Nanisme), et d'une forme incomplète à son bloc plein (Géant). */
public final class BlockShapes {
    /** Fins de nom des formes incomplètes, et ce qui peut les remplacer dans le nom du bloc plein. */
    private static final List<String> SHAPES = List.of("_slab", "_stairs", "_wall", "_fence", "_pane", "_carpet");
    private static final List<String> FULL_NAMES = List.of("", "s", "_planks", "_block", "_wool");

    private static @Nullable Map<Block, Block> full;
    private static @Nullable Map<Block, Block> slabs;

    private BlockShapes() {}

    /** Le bloc plein dont celui-ci est une forme, ou null. Une dalle double est déjà pleine. */
    public static @Nullable BlockState grown(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (isDoubleSlab(state) || HorcruxManager.isHorcruxBlock(level, pos)) return null;
        load();
        Block block = full.get(state.getBlock());
        return block == null ? null : block.defaultBlockState();
    }

    /** La dalle de ce bloc plein, ou null s'il n'en a pas. Une dalle double perd sa moitié. */
    public static @Nullable BlockState shrunk(ServerLevel level, BlockPos pos, SlabType half) {
        BlockState state = level.getBlockState(pos);
        if (HorcruxManager.isHorcruxBlock(level, pos)) return null;
        load();
        Block slab = isDoubleSlab(state) ? state.getBlock() : slabs.get(state.getBlock());
        return slab == null ? null : slab.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, half);
    }

    private static boolean isDoubleSlab(BlockState state) {
        return state.getBlock() instanceof SlabBlock && state.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE;
    }

    private static void load() {
        if (full != null) return;
        Map<Block, Block> families = new HashMap<>();
        BlockFamilies.getAllFamilies().forEach(family ->
                family.getVariants().values().forEach(variant -> families.putIfAbsent(variant, family.getBaseBlock())));

        Map<Block, Block> toFull = new HashMap<>(), toSlab = new HashMap<>();
        for (Block block : BuiltInRegistries.BLOCK) {
            if (!isPartial(block)) continue;
            // Les blocs des autres mods, et le cuivre non ciré, ne sont dans aucune famille : leur nom suffit.
            Block base = families.containsKey(block) ? families.get(block) : byName(block);
            if (base == null) continue;
            toFull.put(block, base);
            if (block instanceof SlabBlock) toSlab.putIfAbsent(base, block);
        }
        slabs = toSlab;
        full = toFull;
    }

    private static boolean isPartial(Block block) {
        return block instanceof SlabBlock || block instanceof StairBlock || block instanceof WallBlock
                || block instanceof FenceBlock || block instanceof IronBarsBlock || block instanceof CarpetBlock;
    }

    private static @Nullable Block byName(Block shape) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(shape);
        for (String suffix : SHAPES) {
            if (!id.getPath().endsWith(suffix)) continue;
            String stem = id.getPath().substring(0, id.getPath().length() - suffix.length());
            for (String name : FULL_NAMES) {
                Identifier candidate = Identifier.fromNamespaceAndPath(id.getNamespace(), stem + name);
                if (BuiltInRegistries.BLOCK.containsKey(candidate)) return BuiltInRegistries.BLOCK.getValue(candidate);
            }
        }
        return null;
    }
}
