package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.effect.helper.MagnetBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class MagnetismEffect extends MobEffect implements TerrainEffect {
    public MagnetismEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xCC4444);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player)) return true;

        float range = ModConfig.get().magnetism_range + amplifier * ModConfig.get().magnetism_range_per_level;

        List<ItemEntity> items = world.getEntitiesOfClass(
                ItemEntity.class,
                player.getBoundingBox().inflate(range)
        );

        Vec3 playerPos = player.position().add(0, player.getEyeHeight() * 0.5, 0);

        for (ItemEntity item : items) {
            double dist = item.distanceToSqr(player);
            if (dist < 0.8) continue;
            Vec3 dir = playerPos.subtract(item.position()).normalize();

            item.addDeltaMovement(dir.scale(ModConfig.get().magnetism_pull_strength));
            item.needsSync = true;
        }

        return true;
    }

    /** Le bloc touché attire à son tour les objets, pendant un moment. */
    @Override
    public void useOnBlock(ServerLevel level, BlockPos block, int duration, int amplifier) {
        ModConfig cfg = ModConfig.get();
        MagnetBlocks.magnetize(level, block, cfg.magnetism_stone_range + amplifier * cfg.magnetism_stone_range_per_level, durationOnBlock());
        level.playSound(null, block, SoundEvents.LODESTONE_COMPASS_LOCK, SoundSource.BLOCKS, 1.0F, 0.8F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel level, BlockPos block) {
        return level.getBlockState(block).isAir();
    }

    @Override
    public int durationOnBlock() {
        return Math.max(1, ModConfig.get().magnetism_stone_duration);
    }
}
