package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.mixin.ZombieVillagerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public class RejuvenationEffect extends MobEffect implements TerrainEffect {

    /** Ce que la pierre répare : l'inverse de l'usure de la Sénescence, sauf le sable, qui n'a pas gardé trace de sa roche. */
    private static final Map<Block, Block> RESTORE = Map.of(
            Blocks.COBBLESTONE, Blocks.STONE,
            Blocks.GRAVEL, Blocks.COBBLESTONE,
            Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE,
            Blocks.CRACKED_STONE_BRICKS, Blocks.STONE_BRICKS,
            Blocks.CRACKED_DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS,
            Blocks.CRACKED_DEEPSLATE_TILES, Blocks.DEEPSLATE_TILES,
            Blocks.CRACKED_NETHER_BRICKS, Blocks.NETHER_BRICKS,
            Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE_BRICKS
    );

    public RejuvenationEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF5E6A8);
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        switch (entity) {
            case ServerPlayer player -> {
                ModConfig cfg = ModConfig.get();
                AgingManager.addAge(player, -(long) (cfg.rejuvenation_age_per_second + (long) amplifier * cfg.rejuvenation_age_per_level));
            }
            case ZombieVillager zombie -> {
                if (!zombie.isConverting())
                    ((ZombieVillagerAccessor) zombie).pnr$startConverting(null, Math.max(1, ModConfig.get().rejuvenation_cure_duration));
            }
            case AgeableMob mob -> {
                if (!mob.isBaby())
                    mob.setBaby(true);
            }
            case Mob mob when !mob.isBaby() -> mob.setBaby(true);
            default -> {
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        for (BlockPos pos : area(block)) {
            BlockState restored = restore(world.getBlockState(pos));
            if (restored == null) continue;
            world.setBlock(pos, restored, 3);
            world.sendParticles(ParticleTypes.WAX_OFF, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.4, 0.4, 0.4, 0.0);
        }
        world.playSound(null, block, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 0.7F, 1.6F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        for (BlockPos pos : area(block))
            if (restore(world.getBlockState(pos)) != null) return false;
        return true;
    }

    private static Iterable<BlockPos> area(BlockPos center) {
        int radius = ModConfig.get().rejuvenation_radius;
        return BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius));
    }

    /** Le bloc rajeuni d'un cran, ou null s'il est déjà comme neuf. */
    private static @Nullable BlockState restore(BlockState state) {
        return WeatheringCopper.getPrevious(state).orElseGet(() -> {
            Block restored = RESTORE.get(state.getBlock());
            return restored == null ? null : restored.defaultBlockState();
        });
    }
}
