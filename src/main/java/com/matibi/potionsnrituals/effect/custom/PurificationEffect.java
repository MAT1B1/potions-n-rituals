package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class PurificationEffect extends MobEffect implements TerrainEffect {

    public PurificationEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFFFFFF);
    }

    /** Appelé à chaque nouvelle dose, pas à chaque tick : chaque potion ne nettoie le Miasme qu'une fois. */
    @Override
    public void onEffectStarted(@NonNull LivingEntity entity, int amplifier) {
        super.onEffectStarted(entity, amplifier);
        if (entity instanceof ServerPlayer player)
            MiasmaManager.onPurified(player);
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, LivingEntity entity, int amplifier) {
        List<MobEffectInstance> toRemove = entity.getActiveEffects().stream()
                .filter(e -> e.getEffect().value().getCategory() == MobEffectCategory.HARMFUL)
                .toList();

        toRemove.forEach(e -> entity.removeEffect(e.getEffect()));

        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    /** Efface les dépôts de Miasme sans libérer leur nuage, et rend son herbe à la terre stérile. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        for (BlockPos pos : area(block)) {
            BlockState clean = clean(world, pos);
            if (clean == null) continue;
            world.setBlock(pos, clean, 3);
            world.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 3, 0.3, 0.3, 0.3, 0.01);
        }
        world.playSound(null, block, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 0.8F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        for (BlockPos pos : area(block))
            if (clean(world, pos) != null) return false;
        return true;
    }

    /** De haut en bas : un dépôt doit avoir disparu avant que la terre qu'il couvrait ne reverdisse. */
    private static Iterable<BlockPos> area(BlockPos center) {
        int radius = ModConfig.get().purification_radius;
        return BlockPos.betweenClosedStream(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))
                .map(BlockPos::immutable)
                .sorted((a, b) -> b.getY() - a.getY())
                .toList();
    }

    /** Le bloc purifié, ou null s'il n'y a rien à purifier ici. */
    private static @Nullable BlockState clean(ServerLevel world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        if (state.is(ModBlocks.MIASMATIC_RESIDUE)) return Blocks.AIR.defaultBlockState();
        BlockState above = world.getBlockState(pos.above());
        boolean barren = state.is(Blocks.COARSE_DIRT) && !above.isSolidRender() && above.getFluidState().isEmpty();
        return barren ? Blocks.GRASS_BLOCK.defaultBlockState() : null;
    }
}
