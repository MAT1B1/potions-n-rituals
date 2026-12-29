package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.BlockColors;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class OblivionEffect extends MobEffect implements TerrainEffect {
    public OblivionEffect() {
        super(MobEffectCategory.HARMFUL, 0x383838);
    }

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        applyEffect(world, null, null, entity, amplifier);
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) { return true; }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, @NonNull LivingEntity target, int amplifier, double proximity) {
        applyEffect(world, effectEntity, attacker, target, amplifier);
        // Pas d'appel à super : il rejouerait applyEffectTick, donc l'effet une seconde fois.
    }

    private static void applyEffect(ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, LivingEntity target, int amplifier) {
        if (!(target instanceof Player player)) return;

        var inventory = player.getInventory();
        var random = world.getRandom();
        int count = (int) (inventory.getContainerSize() * ModConfig.get().inventory_forgotten);

        for (int i = 0; i < count; i++) {
            int slot = random.nextInt(inventory.getContainerSize());
            ItemStack removed = inventory.removeItemNoUpdate(slot);
            if (!removed.isEmpty())
                player.drop(removed, true, Prediction.SERVER_ONLY);
        }
    }

    /** Le bloc oublie sa couleur. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().oblivion_stone_reach + amplifier * ModConfig.get().oblivion_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            if (!BlockColors.isDyed(world.getBlockState(pos)) || HorcruxManager.isHorcruxBlock(world, pos)) continue;
            BlockColors.forget(world, pos);
            world.sendParticles(ParticleTypes.WHITE_ASH, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 12, 0.5, 0.5, 0.5, 0.0);
        }
        world.playSound(null, block, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.4F, 1.6F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !BlockColors.isDyed(world.getBlockState(block)) || HorcruxManager.isHorcruxBlock(world, block);
    }
}
