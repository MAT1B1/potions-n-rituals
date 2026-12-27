package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.FreezingMobEffect;
import net.minecraft.world.level.block.Blocks;
import org.spongepowered.asm.mixin.Mixin;

/** Donne à l'effet Freezing vanilla son action de pierre alchimique : changer l'eau en glace. */
@Mixin(FreezingMobEffect.class)
public abstract class FreezingEffectMixin implements TerrainEffect {

    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().frost_radius + amplifier * ModConfig.get().frost_radius_per_level;
        BlockPos.betweenClosed(block.offset(-radius, -1, -radius), block.offset(radius, 1, radius))
                .forEach(pos -> {
                    if (world.getBlockState(pos).getFluidState().is(FluidTags.WATER))
                        world.setBlock(pos, Blocks.ICE.defaultBlockState(), 3);
                });
    }
}
