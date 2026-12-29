package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.mixin.PrimedTntAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level.ExplosionInteraction;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class UnstableEffect extends MobEffect implements TerrainEffect {
    public UnstableEffect() {
        super(MobEffectCategory.HARMFUL, 0x000000);
    }

    @Override
    public boolean  isInstantaneous() {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        applyEffect(world, null, null, entity, amplifier, 1.0D);
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, @NonNull LivingEntity target, int amplifier, double proximity) {
        applyEffect(world, effectEntity, attacker, target, amplifier, proximity);
        // Pas d'appel à super : il rejouerait applyEffectTick, donc l'effet une seconde fois.
    }

    private static void applyEffect(ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, LivingEntity target, int amplifier, double proximity) {
        RandomSource r = world.getRandom();

        float explodeChance = ModConfig.get().unstable_explosion_chance + amplifier * ModConfig.get().unstable_explosion_chance_per_level;

        if (r.nextFloat() < explodeChance) {
            float power = ModConfig.get().unstable_explosion_power + amplifier * ModConfig.get().unstable_explosion_power_per_level;
            world.explode(
                    target,
                    target.getX(), target.getY(), target.getZ(),
                    power,
                    false,
                    ExplosionInteraction.MOB
            );

            world.playSound(null, target.blockPosition(), SoundEvents.CREEPER_PRIMED,
                    SoundSource.HOSTILE, 0.9f, 0.7f + r.nextFloat() * 0.4f);
            world.sendParticles(ParticleTypes.EXPLOSION, target.getX(), target.getY(0.5), target.getZ(),
                    1, 0.0, 0.0, 0.0, 0.0);
        } else {
            Holder<MobEffect> pick = ModConfig.get().unstable_pool.get(r.nextInt(ModConfig.get().unstable_pool.size()));

            int seconds = ModConfig.get().unstable_effect_seconds + amplifier * ModConfig.get().unstable_effect_seconds_per_level;
            int level = pick == MobEffects.WITHER ? Math.max(0, amplifier - 1) : amplifier;

            target.addEffect(new MobEffectInstance(pick, seconds * 20, level, false, true, true));

            world.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY(0.6), target.getZ(),
                    8 + amplifier * 4, 0.4, 0.2, 0.4, 0.01);
            world.playSound(null, target.blockPosition(), SoundEvents.BREWING_STAND_BREW,
                    SoundSource.PLAYERS, 0.7f, 0.9f + r.nextFloat() * 0.2f);
        }
    }

    /** Le bloc devient une TNT allumée qui garde son apparence. */
    @Override
    public void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        int radius = ModConfig.get().unstable_stone_reach + amplifier * ModConfig.get().unstable_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius))
            if (!isBlockNonApplicable(world, pos)) ignite(world, player, pos, amplifier);
        world.playSound(null, block, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
    }

    private static void ignite(ServerLevel world, @Nullable Player player, BlockPos pos, int amplifier) {
        ModConfig cfg = ModConfig.get();
        PrimedTnt tnt = new PrimedTnt(world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player);
        tnt.setBlockState(world.getBlockState(pos));
        tnt.setFuse(Math.max(1, cfg.unstable_stone_fuse));
        ((PrimedTntAccessor) tnt).pnr$setExplosionPower(cfg.unstable_stone_power + amplifier * cfg.unstable_stone_power_per_level);
        world.removeBlock(pos, false);
        world.addFreshEntity(tnt);
    }

    /** Ni coffre, ni bloc très dur (obsidienne, bedrock...), ni Horcruxe, qui serait détruit d'un clic. */
    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        BlockState state = world.getBlockState(block);
        float hardness = state.getDestroySpeed(world, block);
        return state.isAir() || state.getBlock() instanceof LiquidBlock || state.hasBlockEntity() || hardness < 0 || hardness >= 50 || HorcruxManager.isHorcruxBlock(world, block);
    }
}
