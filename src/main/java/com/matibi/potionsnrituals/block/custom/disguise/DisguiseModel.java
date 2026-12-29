package com.matibi.potionsnrituals.block.custom.disguise;

import com.matibi.potionsnrituals.block.ModBlocks;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.model.loading.v1.wrapper.WrapperBlockStateModel;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.IntStream;

/** Dessine un {@link DisguiseBlock} avec le modèle et les teintes du bloc qu'il cache. */
public class DisguiseModel extends WrapperBlockStateModel {
    /** Nombre de teintes reprises : aucun bloc plein n'en a autant. */
    private static final int TINTS = 4;

    private DisguiseModel(BlockStateModel empty) {
        super(empty);
    }

    public static void register() {
        Block[] disguises = ModBlocks.DISGUISES.toArray(Block[]::new);
        ModelLoadingPlugin.register(context -> context.modifyBlockModelAfterBake().register((model, baking) ->
                baking.state().getBlock() instanceof DisguiseBlock ? new DisguiseModel(model) : model));
        BlockColorRegistry.register(IntStream.range(0, TINTS).<BlockTintSource>mapToObj(Tint::new).toList(), disguises);
    }

    private static @Nullable BlockState original(BlockAndTintGetter level, BlockPos pos) {
        return level.getBlockEntityRenderData(pos) instanceof BlockState state && !state.isAir() ? state : null;
    }

    private static BlockStateModel model(BlockState original) {
        return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(original);
    }

    @Override
    public void emitQuads(@NonNull QuadEmitter emitter, @NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @NonNull BlockState state,
                          @NonNull RandomSource random, @NonNull Predicate<@Nullable Direction> cullTest) {
        BlockState original = original(level, pos);
        if (original != null) model(original).emitQuads(emitter, level, pos, original, random, cullTest);
    }

    @Override
    public @Nullable Object createGeometryKey(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull RandomSource random) {
        BlockState original = original(level, pos);
        return original == null ? null : model(original).createGeometryKey(level, pos, original, random);
    }

    @Override
    public Material.@NonNull Baked particleMaterial(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @NonNull BlockState state) {
        BlockState original = original(level, pos);
        return original == null ? super.particleMaterial(level, pos, state) : model(original).particleMaterial(level, pos, original);
    }

    @Override
    public int materialFlags(@NonNull BlockAndTintGetter level, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull RandomSource random) {
        BlockState original = original(level, pos);
        return original == null ? super.materialFlags(level, pos, state, random) : model(original).materialFlags(level, pos, original, random);
    }

    private record Tint(int index) implements BlockTintSource {
        @Override
        public int color(@NonNull BlockState state) {
            return -1;
        }

        @Override
        public int colorInWorld(@NonNull BlockState state, @NonNull BlockAndTintGetter level, @NonNull BlockPos pos) {
            BlockTintSource source = source(level, pos);
            return source == null ? -1 : source.colorInWorld(original(level, pos), level, pos);
        }

        @Override
        public int colorAsTerrainParticle(@NonNull BlockState state, @NonNull BlockAndTintGetter level, @NonNull BlockPos pos) {
            BlockTintSource source = source(level, pos);
            return source == null ? -1 : source.colorAsTerrainParticle(original(level, pos), level, pos);
        }

        private @Nullable BlockTintSource source(BlockAndTintGetter level, BlockPos pos) {
            BlockState original = original(level, pos);
            if (original == null) return null;
            List<BlockTintSource> sources = Minecraft.getInstance().getBlockColors().getTintSources(original);
            return index < sources.size() ? sources.get(index) : null;
        }
    }
}
