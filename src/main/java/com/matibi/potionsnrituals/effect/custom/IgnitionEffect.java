package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.Map;

public class IgnitionEffect extends MobEffect implements TerrainEffect, ActiveEffect {
    private static final Map<Block, Block> SMELTABLE = new HashMap<>();

    static {
        SMELTABLE.put(Blocks.SAND, Blocks.GLASS);
        SMELTABLE.put(Blocks.RED_SAND, Blocks.GLASS);
        SMELTABLE.put(Blocks.COBBLESTONE, Blocks.STONE);
        SMELTABLE.put(Blocks.STONE, Blocks.SMOOTH_STONE);
        SMELTABLE.put(Blocks.NETHERRACK, Blocks.NETHER_BRICKS);
        SMELTABLE.put(Blocks.CLAY, Blocks.BRICKS);
        SMELTABLE.put(Blocks.WET_SPONGE, Blocks.SPONGE);
        SMELTABLE.put(Blocks.RAW_IRON_BLOCK, Blocks.IRON_BLOCK);
        SMELTABLE.put(Blocks.RAW_COPPER_BLOCK, Blocks.COPPER_BLOCK.weathering().unaffected());
        SMELTABLE.put(Blocks.RAW_GOLD_BLOCK, Blocks.GOLD_BLOCK);
    }

    public IgnitionEffect() {
        super(MobEffectCategory.HARMFUL, 0xFF4500);
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, LivingEntity entity, int amplifier) {
        // Ignition protège du gel (voir FreezeProtectionMixin) et les deux effets se neutralisent.
        if (entity.getTicksFrozen() > 0)
            entity.setTicksFrozen(0);
        if (!entity.isOnFire() && !entity.isInLiquid() && !entity.hasEffect(MobEffects.FREEZING))
            entity.setRemainingFireTicks(4 * 20);
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean useOnKeybind(ServerLevel world, Player player, int duration, int amplifier) {
        Vec3 look = player.getLookAngle();
        Vec3 pos = player.getEyePosition().add(look.scale(1.5));

        LargeFireball fireball = new LargeFireball(world, player, look.scale(ModConfig.get().fireball_speed), 1);
        fireball.setPos(pos.x, pos.y, pos.z);
        return world.addFreshEntity(fireball);
    }

    @Override
    public int[] getCooldowns(int amplifier) {
        return new int[]{
                ModConfig.get().fireball_short_cooldown,
                ModConfig.get().fireball_cooldown,
                ModConfig.get().fireball_long_cooldown
        };
    }

    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().ignition_stone_reach + amplifier * ModConfig.get().ignition_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius))
            if (!isBlockNonApplicable(world, pos)) smelt(world, pos);
        world.playSound(null, block, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.8F, 0.9F);
    }

    private static void smelt(ServerLevel world, BlockPos blockPos) {
        BlockState state = world.getBlockState(blockPos);
        Block block = state.getBlock();

        world.setBlock(blockPos, SMELTABLE.getOrDefault(block, Blocks.COAL_BLOCK).defaultBlockState(), 3);

        world.sendParticles(
                ParticleTypes.FLAME,
                blockPos.getX() + 0.5,
                blockPos.getY() + 0.5,
                blockPos.getZ() + 0.5,
                5, 0.4, 0.4, 0.4, 0.01
        );
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos blockPos) {
        BlockState state = world.getBlockState(blockPos);
        Block block = state.getBlock();
        return !SMELTABLE.containsKey(block) && !state.is(BlockTags.LOGS);
    }
}