package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.StoneParticles;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

import java.util.List;

public class GhostWalkEffect extends MobEffect implements TerrainEffect {

    public GhostWalkEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xA9E5FF);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 20 * 60, 0, false, false, false));
        return true;
    }

    @Override
    public void onEffectAdded(@NonNull LivingEntity entity, int amplifier) {
        // Désactive la gravité et les collisions via le flag noPhysics
        // (géré par MixinEntity qui lit cet effet)
    }

    @Override
    public void onEffectRemoved(@NonNull MobEffectInstance effectInstance, @NonNull LivingEntity entity) {
        // MixinEntity relit l'effet à chaque tick, rien à faire ici
        // La gravité et les collisions reprennent automatiquement
        // Retrait différé : retirer un effet pendant que le jeu parcourt la liste (lait, totem) la fait planter.
        if (!entity.level().isClientSide())
            TickManager.runLater(1, _ -> {
                if (!entity.hasEffect(ModEffects.GHOST_WALK)) entity.removeEffect(MobEffects.DARKNESS);
            });

        // Évite de retrouver ses collisions au milieu de la roche : on remonte jusqu'au premier espace libre.
        if (entity.isAlive() && entity.level() instanceof net.minecraft.server.level.ServerLevel level
                && !level.noCollision(entity, entity.getBoundingBox())) {
            for (int dy = 1; dy <= 128; dy++) {
                if (level.noCollision(entity, entity.getBoundingBox().move(0, dy, 0))) {
                    if (entity instanceof net.minecraft.server.level.ServerPlayer player)
                        player.teleportTo(level, player.getX(), player.getY() + dy, player.getZ(), java.util.Set.of(),
                                player.getYRot(), player.getXRot(), false);
                    else
                        entity.absSnapTo(entity.getX(), entity.getY() + dy, entity.getZ(), entity.getYRot(), entity.getXRot());
                    break;
                }
            }
        }
    }

    /** Le bloc garde son apparence, mais on passe au travers : une porte que personne ne voit. Voir DisguiseBlock. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().ghost_walk_stone_reach + amplifier * ModConfig.get().ghost_walk_stone_reach_per_level;
        List<BlockPos> zone = TerrainEffect.cube(block, radius);
        for (BlockPos pos : zone) {
            if (isBlockNonApplicable(world, pos)) continue;
            ModBlocks.VEILED.disguise(world, pos, 0);
            StoneParticles.around(world, ParticleTypes.SOUL, pos, 20, 0.03, zone.size());
        }
        world.playSound(null, block, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 3.0F, 0.8F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !DisguiseBlock.canDisguise(world, block);
    }
}
