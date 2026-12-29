package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class PetrificationEffect extends MobEffect implements TerrainEffect {
    public PetrificationEffect() {
        super(MobEffectCategory.HARMFUL, 0xA8A8A8);

        this.addAttributeModifier(
                Attributes.MOVEMENT_SPEED,
                ModUtils.id("petrification_movement"),
                -1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.KNOCKBACK_RESISTANCE,
                ModUtils.id("petrification_knockback"),
                1.0D,
                AttributeModifier.Operation.ADD_VALUE
        );
        this.addAttributeModifier(
                Attributes.ATTACK_DAMAGE,
                ModUtils.id("petrification_attack_damage"),
                -1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.JUMP_STRENGTH,
                ModUtils.id("petrification_jump"),
                -1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.BLOCK_BREAK_SPEED,
                ModUtils.id("petrification_break_block"),
                -1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.BLOCK_INTERACTION_RANGE,
                ModUtils.id("petrification_interaction"),
                -1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.ENTITY_INTERACTION_RANGE,
                ModUtils.id("petrification_entity_interaction"),
                -1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.GRAVITY,
                ModUtils.id("petrification_gravity"),
                1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
        this.addAttributeModifier(
                Attributes.MOVEMENT_EFFICIENCY,
                ModUtils.id("petrification_movement_efficiency"),
                -1.0D,
                AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );
    }

    /** La pierre ne sent rien : seuls le vide et /kill passent, comme pour l'invulnérabilité vanilla. */
    public static void registerImmunity() {
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, _) ->
                !entity.hasEffect(ModEffects.PETRIFICATION) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY));
    }

    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().petrification_stone_reach + amplifier * ModConfig.get().petrification_stone_reach_per_level;
        List<BlockPos> zone = TerrainEffect.cube(block, radius);
        for (BlockPos pos : zone) {
            if (!petrifies(world, pos, amplifier)) continue;
            BlockState stone = petrified(world.getBlockState(pos), amplifier);
            world.setBlock(pos, stone, 3);
            StoneParticles.around(world, StoneParticles.shards(stone), pos, 25, 0.1, zone.size());
            StoneParticles.around(world, ParticleTypes.DUST_PLUME, pos, 8, 0.02, zone.size());
        }
        world.playSound(null, block, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 1.0F, 0.6F);
    }

    @Override
    public boolean refuses(ServerLevel world, @Nullable Player player, BlockPos block, int amplifier) {
        return !petrifies(world, block, amplifier);
    }

    /** Jamais l'incassable, un Horcruxe ni un bloc à contenu (coffre, spawner...) : son contenu serait détruit. */
    private static boolean petrifies(ServerLevel world, BlockPos pos, int amplifier) {
        BlockState state = world.getBlockState(pos);
        return !state.isAir() && !(state.getBlock() instanceof LiquidBlock) && state.getDestroySpeed(world, pos) >= 0.0F
                && world.getBlockEntity(pos) == null && !HorcruxManager.isHorcruxBlock(world, pos)
                && !state.is(petrified(state, amplifier).getBlock());
    }

    private static BlockState petrified(BlockState state, int amplifier) {
        if (amplifier > 0) return Blocks.BEDROCK.defaultBlockState();
        boolean sand = state.is(Blocks.SAND) || state.is(Blocks.RED_SAND);
        return (sand ? Blocks.SANDSTONE : Blocks.COBBLESTONE).defaultBlockState();
    }
}
