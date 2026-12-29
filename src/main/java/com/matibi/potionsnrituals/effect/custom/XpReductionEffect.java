package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.custom.disguise.ChargedOreBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class XpReductionEffect extends MobEffect implements TerrainEffect {
    public XpReductionEffect() {
        super(MobEffectCategory.HARMFUL, 0x125C19);
    }

    /** L'inverse du Boost : le minerai donnera un objet de plus, mais aucune XP. Voir ChargedOreBlock. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().xp_reduction_stone_reach + amplifier * ModConfig.get().xp_reduction_stone_reach_per_level;
        ModBlocks.LOOT_ORE.charge(world, block, radius);
        world.playSound(null, block, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 0.7F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !ChargedOreBlock.canCharge(world, block);
    }
}
