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

public class LongCooldownEffect extends MobEffect implements TerrainEffect {
    public LongCooldownEffect() {super(MobEffectCategory.HARMFUL, 0x7000a3);}

    /** Les fours, feux de camp, alambics et entonnoirs s'arrêtent, un moment. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().long_cooldown_stone_reach + amplifier * ModConfig.get().long_cooldown_stone_reach_per_level;
        MachinePace.apply(world, block, radius, durationOnBlock(), false);
        world.playSound(null, block, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 0.8F, 0.6F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !MachinePace.isMachine(world, block, false);
    }

    @Override
    public int durationOnBlock() {
        return Math.max(1, ModConfig.get().long_cooldown_stone_duration);
    }
}
