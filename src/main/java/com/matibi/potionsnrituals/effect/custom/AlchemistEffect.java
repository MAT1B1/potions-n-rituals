package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Prediction;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class AlchemistEffect extends MobEffect implements TerrainEffect {
    private static final DustParticleOptions GOLD = new DustParticleOptions(0xFFC926, 1.0F);

    public AlchemistEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xd1c70d);
    }

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        applyEffect(world, null, null, entity, amplifier, 1.0D);
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, @NonNull LivingEntity target, int amplifier, double proximity) {
        applyEffect(world, effectEntity, attacker, target, amplifier, proximity);
        // Pas d'appel à super : il rejouerait applyEffectTick, donc l'effet une seconde fois.
    }

    private static void applyEffect(ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, LivingEntity target, int amplifier, double proximity) {
        if (!(target instanceof Player player)) return;

        ItemStack offhand = player.getOffhandItem();
        Item gold;
        if (offhand.is(Items.COAL) || offhand.is(Items.CHARCOAL)) gold = Items.GOLD_INGOT;
        else if (offhand.is(Items.COAL_BLOCK)) gold = Items.GOLD_BLOCK;
        else if (offhand.is(Items.COAL_ORE)) gold = Items.GOLD_ORE;
        else if (offhand.is(Items.DEEPSLATE_COAL_ORE)) gold = Items.DEEPSLATE_GOLD_ORE;
        else return;

        ItemStack result = new ItemStack(gold, Math.min(offhand.getCount(), ModConfig.get().alchemist_max_items));
        offhand.shrink(result.getCount());
        if (offhand.isEmpty())
            player.setItemInHand(InteractionHand.OFF_HAND, result);
        else if (!player.getInventory().add(result))
            player.drop(result, false, Prediction.SERVER_ONLY);
    }

    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().alchemist_stone_reach + amplifier * ModConfig.get().alchemist_stone_reach_per_level;
        List<BlockPos> zone = TerrainEffect.cube(block, radius);
        for (BlockPos pos : zone) {
            if (isBlockNonApplicable(world, pos)) continue;
            transmute(world, pos);
            StoneParticles.around(world, GOLD, pos, 14, 0.0, zone.size());
            StoneParticles.around(world, ParticleTypes.WAX_ON, pos, 6, 0.0, zone.size());
        }
        world.playSound(null, block, SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 1.0F, 1.6F);
    }

    private static void transmute(ServerLevel world, BlockPos block) {
        var blockType = world.getBlockState(block).getBlock();

        if (blockType == Blocks.COAL_BLOCK)
            world.setBlock(block, Blocks.GOLD_BLOCK.defaultBlockState(), 3);
        else if (blockType == Blocks.COAL_ORE)
            world.setBlock(block, Blocks.GOLD_ORE.defaultBlockState(), 3);
        else if (blockType == Blocks.DEEPSLATE_COAL_ORE)
            world.setBlock(block, Blocks.DEEPSLATE_GOLD_ORE.defaultBlockState(), 3);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        BlockState state = world.getBlockState(block);
        return state.getBlock() != Blocks.COAL_BLOCK
                && state.getBlock() != Blocks.COAL_ORE
                && state.getBlock() != Blocks.DEEPSLATE_COAL_ORE;
    }
}