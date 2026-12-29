package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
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
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.WeatheringCopper;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.Optional;

public class SenescenceEffect extends MobEffect implements TerrainEffect {

    /** Un adulte « vieilli » ne peut plus se reproduire avant ce délai (ticks). */
    private static final int STERILITY_TICKS = 20 * 60 * 5;

    /** Chaîne d'érosion de la pierre : chaque application fait avancer le bloc d'un cran. */
    private static final Map<Block, Block> CRUMBLE = Map.ofEntries(
            Map.entry(Blocks.STONE, Blocks.COBBLESTONE),
            Map.entry(Blocks.COBBLESTONE, Blocks.GRAVEL),
            Map.entry(Blocks.GRAVEL, Blocks.SAND),
            Map.entry(Blocks.DEEPSLATE, Blocks.COBBLED_DEEPSLATE),
            Map.entry(Blocks.COBBLED_DEEPSLATE, Blocks.GRAVEL),
            Map.entry(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS),
            Map.entry(Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS),
            Map.entry(Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES),
            Map.entry(Blocks.NETHER_BRICKS, Blocks.CRACKED_NETHER_BRICKS),
            Map.entry(Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS),
            Map.entry(Blocks.SANDSTONE, Blocks.SAND),
            Map.entry(Blocks.RED_SANDSTONE, Blocks.RED_SAND)
    );

    public SenescenceEffect() {
        super(MobEffectCategory.HARMFUL, 0x8C8466);
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        switch (entity) {
            case ServerPlayer player -> {
                ModConfig cfg = ModConfig.get();
                AgingManager.addAge(player, cfg.senescence_age_per_second + (long) amplifier * cfg.senescence_age_per_level);
            }
            case AgeableMob mob -> {
                if (mob.isBaby())
                    mob.ageUp(60 * (amplifier + 1));
                else if (mob.getAge() >= 0 && mob.getAge() < STERILITY_TICKS)
                    mob.setAge(STERILITY_TICKS);
            }
            case Mob mob when mob.isBaby() -> mob.setBaby(false);
            default -> entity.hurtServer(world, entity.damageSources().magic(), 1.0F + amplifier);
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().senescence_stone_reach + amplifier * ModConfig.get().senescence_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            BlockState aged = age(world.getBlockState(pos));
            if (aged == null) continue;
            world.setBlock(pos, aged, 3);
            world.sendParticles(ParticleTypes.ASH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.01);
        }
        world.playSound(null, block, SoundEvents.BRUSH_GRAVEL_COMPLETED, SoundSource.BLOCKS, 1.0F, 0.6F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return age(world.getBlockState(block)) == null;
    }

    private static @Nullable BlockState age(BlockState state) {
        Optional<Block> oxidized = WeatheringCopper.getNext(state.getBlock());
        if (oxidized.isPresent())
            return oxidized.get().withPropertiesOf(state);

        Block crumbled = CRUMBLE.get(state.getBlock());
        return crumbled == null ? null : crumbled.defaultBlockState();
    }
}
