package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.MachinePace;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class ShortCooldownEffect extends MobEffect implements TerrainEffect {
    public ShortCooldownEffect() {super(MobEffectCategory.BENEFICIAL, 0x1fb0ff);}

    /** Les fours, feux de camp et alambics vont deux fois plus vite, un moment. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().short_cooldown_stone_reach + amplifier * ModConfig.get().short_cooldown_stone_reach_per_level;
        MachinePace.apply(world, block, radius, durationOnBlock(), true);
        world.playSound(null, block, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.8F, 1.8F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !MachinePace.isMachine(world, block, true);
    }

    @Override
    public int durationOnBlock() {
        return Math.max(1, ModConfig.get().short_cooldown_stone_duration);
    }
}
