package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.custom.StalagmiteBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ThornsEffect extends MobEffect implements TerrainEffect {
    /** Écart de relief suivi autour du bloc touché. */
    private static final int MAX_STEP = 2;

    public ThornsEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x55FF55);
    }

    @Override
    public void onMobHurt(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier, DamageSource source, float amount) {
        if (source.getEntity() instanceof LivingEntity attacker) {
            float reflected = amount * (ModConfig.get().base_thorns + amplifier * ModConfig.get().thorns_per_level);
            if (attacker != entity)
                attacker.hurtServer(world, world.damageSources().thorns(entity), reflected);
        }
    }

    /** Fait sortir du sol des stalagmites d'un ou deux blocs, la plus haute au centre. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        BlockState spike = ModBlocks.STALAGMITE.defaultBlockState().setValue(StalagmiteBlock.STRONG, amplifier > 0);
        List<BlockPos> feet = feet(world, block, amplifier);
        for (BlockPos foot : feet) {
            StoneParticles.around(world, StoneParticles.shards(world.getBlockState(foot.below())), foot, 20, 0.15, feet.size());
            boolean center = foot.getX() == block.getX() && foot.getZ() == block.getZ();
            boolean tall = (center || world.getRandom().nextInt(3) == 0) && canGrowIn(world, foot.above());
            grow(world, foot, spike.setValue(StalagmiteBlock.TIP, !tall));
            if (tall) grow(world, foot.above(), spike);
        }
        world.playSound(null, block, SoundEvents.POINTED_DRIPSTONE_LAND, SoundSource.BLOCKS, 1.5F, 0.6F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return feet(world, block, 0).isEmpty();
    }

    /** Une place par colonne, posée sur sa propre surface. */
    private static List<BlockPos> feet(ServerLevel world, BlockPos block, int amplifier) {
        List<BlockPos> feet = new ArrayList<>();
        int radius = ModConfig.get().thorns_stone_reach + amplifier * ModConfig.get().thorns_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            if (pos.getY() != block.getY()) continue;
            BlockPos foot = foot(world, pos.above());
            if (foot != null) feet.add(foot);
        }
        return feet;
    }

    /** La place libre au-dessus du sol la plus proche de cette hauteur, ou null. */
    private static @Nullable BlockPos foot(ServerLevel world, BlockPos start) {
        for (int step = 0; step <= MAX_STEP; step++)
            for (BlockPos pos : List.of(start.below(step), start.above(step))) {
                BlockPos ground = pos.below();
                if (canGrowIn(world, pos) && world.getBlockState(ground).isFaceSturdy(world, ground, Direction.UP)) return pos;
            }
        return null;
    }

    /** Vide, ou herbe qu'on peut écraser. Pas une lumière invisible, qui serait perdue pour toujours. */
    private static boolean canGrowIn(ServerLevel world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return !world.isOutsideBuildHeight(pos) && state.canBeReplaced() && state.getFluidState().isEmpty()
                && !(state.getBlock() instanceof LightBlock);
    }

    private static void grow(ServerLevel world, BlockPos pos, BlockState spike) {
        if (!world.getBlockState(pos).isAir()) world.destroyBlock(pos, false);
        world.setBlock(pos, spike, Block.UPDATE_ALL);
    }

    @Override
    public int durationOnBlock() {
        return Math.max(1, ModConfig.get().thorns_stone_duration);
    }
}
