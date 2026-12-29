package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.ActiveEffectUtils;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jspecify.annotations.Nullable;

public class ZeusBenedictionEffect extends MobEffect implements ActiveEffect, TerrainEffect {
    public ZeusBenedictionEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF5E96B);
    }

    @Override
    public boolean useOnKeybind(ServerLevel world, Player player, int duration, int amplifier) {
        if (!(player instanceof ServerPlayer serverPlayer)) return false;

        double range = ModConfig.get().zeus_range + ModConfig.get().zeus_range_per_level * amplifier;
        BlockHitResult hit = ActiveEffectUtils.getLookedAtBlock(serverPlayer, range);
        if (hit.getType() == HitResult.Type.MISS) return false;

        LightningBolt lightning = EntityTypes.LIGHTNING_BOLT
                .create(world, EntitySpawnReason.TRIGGERED);
        if (lightning != null) {
            lightning.setPos(hit.getBlockPos().getX(), hit.getBlockPos().getY(), hit.getBlockPos().getZ());
            world.addFreshEntity(lightning);
        }
        return true;
    }

    @Override
    public int[] getCooldowns(int amplifier) {
        return new int[]{
                ModConfig.get().zeus_short_cooldown,
                ModConfig.get().zeus_cooldown,
                ModConfig.get().zeus_long_cooldown
        };
    }

    /** La foudre se fait attendre : elle blesse tout ce qui est à moins de 3 blocs, il faut le temps de reculer. */
    @Override
    public void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        int radius = ModConfig.get().zeus_stone_reach + amplifier * ModConfig.get().zeus_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius))
            if (pos.equals(block) || pos.getY() == block.getY() && !world.getBlockState(pos).isAir()) call(world, player, pos);
        world.playSound(null, block, SoundEvents.TRIDENT_RETURN, SoundSource.BLOCKS, 1.0F, 0.5F);
    }

    /** Un éclair par colonne : au même niveau que le bloc touché. */
    private static void call(ServerLevel world, @Nullable Player player, BlockPos block) {
        int delay = Math.max(1, ModConfig.get().zeus_stone_delay);
        for (int tick = 1; tick < delay; tick += 5)
            TickManager.runLater(tick, _ -> world.sendParticles(ParticleTypes.ELECTRIC_SPARK,
                    block.getX() + 0.5, block.getY() + 1.1, block.getZ() + 0.5, 8, 0.4, 0.3, 0.4, 0.05));
        TickManager.runLater(delay, _ -> {
            if (world.isLoaded(block)) strike(world, player, block);
        });
    }

    /** Pile sur le dessus du bloc : un paratonnerre ne se charge que si l'éclair le touche lui. */
    private static void strike(ServerLevel world, @Nullable Player player, BlockPos block) {
        LightningBolt lightning = EntityTypes.LIGHTNING_BOLT.create(world, EntitySpawnReason.TRIGGERED);
        if (lightning == null) return;
        lightning.setPos(block.getX() + 0.5, block.getY() + 1.0, block.getZ() + 0.5);
        if (player instanceof ServerPlayer caster) lightning.setCause(caster);
        world.addFreshEntity(lightning);
    }
}
