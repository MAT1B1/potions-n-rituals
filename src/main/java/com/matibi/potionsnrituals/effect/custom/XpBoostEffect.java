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

public class XpBoostEffect extends MobEffect implements TerrainEffect {
    public XpBoostEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x05B314);
    }

    /** Le minerai donnera bien plus d'XP, mais aucun objet. Voir ChargedOreBlock. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().xp_boost_stone_reach + amplifier * ModConfig.get().xp_boost_stone_reach_per_level;
        ModBlocks.XP_ORE.charge(world, block, radius);
        world.playSound(null, block, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, 1.4F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !ChargedOreBlock.canCharge(world, block);
    }
}
