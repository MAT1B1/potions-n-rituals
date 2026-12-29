package com.matibi.potionsnrituals.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Action de la pierre de Lévitation : le bloc touché monte, avec ce qui se trouve dessus. L'effet vanilla n'a pas de classe à lui. */
final class LevitationTerrain implements TerrainEffect {

    /** Un morceau de colonne à soulever : son bloc du haut, et combien de blocs partent. */
    private record Slab(BlockPos top, int thickness) {}

    @Override
    public void useOnBlock(ServerLevel level, BlockPos center, int duration, int amplifier) {
        int height = ModConfig.get().levitation_lift_height;
        List<Slab> slabs = slabs(level, center, amplifier);

        Set<Entity> riders = new LinkedHashSet<>();
        for (Slab slab : slabs) riders.addAll(riders(level, slab.top(), height));

        for (Slab slab : slabs) {
            for (int y = 1; y <= height; y++) {
                BlockPos above = slab.top().above(y);
                if (level.getBlockState(above).getPistonPushReaction() == PushReaction.POPPED)
                    level.destroyBlock(above, true);
            }
            // De bas en haut, et les blocs d'origine en dernier : un rail ou une plaque ne perd jamais son support.
            for (int i = slab.thickness() - 1; i >= 0; i--) {
                BlockPos from = slab.top().below(i);
                level.setBlock(from.above(height), level.getBlockState(from), 3);
            }
            for (int i = 0; i < slab.thickness(); i++)
                level.setBlock(slab.top().below(i), Blocks.AIR.defaultBlockState(), 3);

            level.sendParticles(ParticleTypes.CLOUD, slab.top().getX() + 0.5, slab.top().getY() + 0.5, slab.top().getZ() + 0.5,
                    6, 0.4, 0.4, 0.4, 0.02);
        }

        for (Entity rider : riders) {
            rider.teleportRelative(0, height, 0);
            rider.resetFallDistance();
        }
        level.playSound(null, center, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 1.0F, 0.5F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel level, BlockPos center) {
        return slabs(level, center, 0).isEmpty();
    }

    /** Une pierre forte soulève un cube : ses blocs forment trois étages par colonne. */
    private static List<Slab> slabs(ServerLevel level, BlockPos center, int amplifier) {
        List<BlockPos> cube = TerrainEffect.cube(center, ModConfig.get().levitation_stone_reach + amplifier * ModConfig.get().levitation_stone_reach_per_level);
        Map<Long, Slab> columns = new LinkedHashMap<>();
        for (BlockPos pos : cube) {
            long column = BlockPos.asLong(pos.getX(), 0, pos.getZ());
            if (columns.containsKey(column) || isClear(level, pos)) continue;
            Slab slab = slab(level, pos, pos.getY() - cube.getLast().getY() + 1);
            if (slab != null) columns.put(column, slab);
        }
        return List.copyOf(columns.values());
    }

    /** Null si rien ne peut monter : bloc fixe, plafond, créature sans place au-dessus. */
    private static @Nullable Slab slab(ServerLevel level, BlockPos top, int most) {
        int height = ModConfig.get().levitation_lift_height;
        int thickness = 0;
        while (thickness < Math.min(height, most) && canLift(level, top.below(thickness))) thickness++;
        if (thickness == 0) return null;

        for (int y = 1; y <= height; y++)
            if (level.isOutsideBuildHeight(top.above(y)) || !isClear(level, top.above(y))) return null;
        for (Entity rider : riders(level, top, height))
            if (!level.noCollision(rider, rider.getBoundingBox().move(0, height, 0))) return null;
        return new Slab(top, thickness);
    }

    /** Mêmes règles qu'un piston : ni coffre ni bloc incassable. Un Horcruxe déplacé serait détruit, il reste donc en place. */
    private static boolean canLift(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !isClear(level, pos)
                && PistonBaseBlock.isPushable(state, level, pos, Direction.UP, false, Direction.UP)
                && !HorcruxManager.isHorcruxBlock(level, pos);
    }

    /** Vrai si le sol peut prendre cette place : vide, liquide, herbe, ou petit bloc qu'un piston casserait. */
    private static boolean isClear(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.getBlock() instanceof LiquidBlock || state.canBeReplaced()
                || state.getPistonPushReaction() == PushReaction.POPPED && !state.hasBlockEntity();
    }

    private static List<Entity> riders(ServerLevel level, BlockPos top, int height) {
        return level.getEntities((Entity) null, new AABB(top.above()).expandTowards(0, height - 1, 0),
                entity -> !entity.isPassenger() && !entity.isSpectator() && !(entity instanceof HangingEntity));
    }
}
