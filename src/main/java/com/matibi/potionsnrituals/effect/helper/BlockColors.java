package com.matibi.potionsnrituals.effect.helper;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;

import java.util.HashMap;
import java.util.Map;

/** Fait oublier sa teinture à un bloc : il redevient ce qu'il était avant, ou blanc s'il n'existe qu'en couleurs. */
public final class BlockColors {
    private static final Map<Block, Block> FADED = new HashMap<>();

    static {
        fade(Blocks.WOOL, Blocks.WOOL.white());
        fade(Blocks.WOOL_STAIRS, Blocks.WOOL_STAIRS.white());
        fade(Blocks.WOOL_SLAB, Blocks.WOOL_SLAB.white());
        fade(Blocks.CARPET, Blocks.CARPET.white());
        fade(Blocks.CONCRETE, Blocks.CONCRETE.white());
        fade(Blocks.CONCRETE_STAIRS, Blocks.CONCRETE_STAIRS.white());
        fade(Blocks.CONCRETE_SLAB, Blocks.CONCRETE_SLAB.white());
        fade(Blocks.CONCRETE_POWDER, Blocks.CONCRETE_POWDER.white());
        fade(Blocks.DYED_TERRACOTTA, Blocks.TERRACOTTA);
        fade(Blocks.GLAZED_TERRACOTTA, Blocks.TERRACOTTA);
        fade(Blocks.STAINED_GLASS, Blocks.GLASS);
        fade(Blocks.STAINED_GLASS_PANE, Blocks.GLASS_PANE);
        fade(Blocks.DYED_CANDLE, Blocks.CANDLE);
        fade(Blocks.DYED_CANDLE_CAKE, Blocks.CANDLE_CAKE);
        fade(Blocks.DYED_SHULKER_BOX, Blocks.SHULKER_BOX);
    }

    private BlockColors() {}

    private static void fade(ColorCollection<Block> colors, Block plain) {
        colors.forEach(block -> {
            if (block != plain) FADED.put(block, plain);
        });
    }

    public static boolean isDyed(BlockState state) {
        return FADED.containsKey(state.getBlock());
    }

    public static void forget(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block plain = FADED.get(state.getBlock());
        if (plain == null) return;

        // Une boîte de Shulker garde ce qu'elle contient.
        BlockEntity before = level.getBlockEntity(pos);
        CompoundTag content = before == null ? null : before.saveWithoutMetadata(level.registryAccess());
        level.setBlock(pos, plain.withPropertiesOf(state), Block.UPDATE_ALL | Block.UPDATE_SKIP_BLOCK_ENTITY_SIDEEFFECTS);
        BlockEntity after = level.getBlockEntity(pos);
        if (content != null && after != null) {
            after.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING, level.registryAccess(), content));
            after.setChanged();
        }
    }
}
