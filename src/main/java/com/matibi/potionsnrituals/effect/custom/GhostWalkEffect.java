package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.block.custom.spectral.SpectralBlock;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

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

    /** Ouvre un passage qui s'enfonce dans le mur depuis la face touchée. Le mur revient de lui-même : voir SpectralBlock. */
    @Override
    public void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        int radius = ModConfig.get().ghost_passage_radius;
        int depth = ModConfig.get().ghost_passage_depth;
        Direction inward = face.getOpposite();

        // Mur touché près du sol : le passage part des pieds du joueur, sans creuser sous lui.
        int lift = 0;
        if (player != null && face.getAxis().isHorizontal() && block.getY() >= player.getBlockY())
            lift = Math.max(0, player.getBlockY() - (block.getY() - radius));

        BlockPos center = block.above(lift);
        BlockPos from = center, to = center;
        for (Direction.Axis axis : Direction.Axis.values())
            if (axis != face.getAxis()) {
                from = from.relative(axis, -radius);
                to = to.relative(axis, radius);
            }
        for (BlockPos pos : BlockPos.betweenClosed(from, to.relative(inward, depth - 1)))
            if (SpectralBlock.canFade(world, pos)) ModBlocks.SPECTRAL.fade(world, pos.immutable());
        world.playSound(null, block, SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 3.0F, 0.8F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !SpectralBlock.canFade(world, block);
    }
}
