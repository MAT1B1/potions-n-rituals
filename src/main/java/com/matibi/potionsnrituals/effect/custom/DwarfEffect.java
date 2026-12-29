package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import com.matibi.potionsnrituals.effect.helper.BlockShapes;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import org.jspecify.annotations.Nullable;

public class DwarfEffect extends AttributeEffect implements TerrainEffect {
    public DwarfEffect() {
        super(MobEffectCategory.NEUTRAL, 0xCC7722);

        scale(Attributes.SCALE, "dwarf_scale", config -> -config.dwarf_size_loss);
        scale(Attributes.JUMP_STRENGTH, "dwarf_jump", config -> -config.dwarf_jump_loss);
        scale(Attributes.ATTACK_DAMAGE, "dwarf_dmg", config -> -config.dwarf_damage_loss);
        scale(Attributes.ATTACK_SPEED, "dwarf_atk_speed", config -> config.dwarf_attack_speed);
        scale(Attributes.BLOCK_INTERACTION_RANGE, "dwarf_block_range", config -> -config.dwarf_reach_loss);
        scale(Attributes.ENTITY_INTERACTION_RANGE, "dwarf_entity_range", config -> -config.dwarf_reach_loss);
        scale(Attributes.STEP_HEIGHT, "dwarf_step_height", config -> -config.dwarf_step_loss);
        scale(Attributes.MOVEMENT_SPEED, "dwarf_mvt_speed", config -> -config.dwarf_speed_loss);
    }

    /** Réduit les blocs à leur dalle : celle du haut si on les touche par en dessous. */
    @Override
    public void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        SlabType half = face == Direction.DOWN ? SlabType.TOP : SlabType.BOTTOM;
        int radius = ModConfig.get().dwarf_stone_reach + amplifier * ModConfig.get().dwarf_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            BlockState slab = BlockShapes.shrunk(world, pos, half);
            if (slab == null) continue;
            world.setBlockAndUpdate(pos, slab);
            world.sendParticles(ParticleTypes.POOF, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.01);
        }
        world.playSound(null, block, SoundEvents.PUFFER_FISH_BLOW_OUT, SoundSource.BLOCKS, 1.0F, 1.4F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return BlockShapes.shrunk(world, block, SlabType.BOTTOM) == null;
    }
}
