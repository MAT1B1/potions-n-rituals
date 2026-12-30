package com.matibi.potionsnrituals.effect;

import net.minecraft.server.level.ServerLevel;
import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public interface TerrainEffect {

    /** Les effets vanilla n'ont pas de classe à eux où écrire leur action. */
    Map<Holder<MobEffect>, TerrainEffect> VANILLA = Map.of(
            MobEffects.LEVITATION, new LevitationTerrain(),
            MobEffects.GLOWING, new GlowingTerrain()
    );

    /** Ce que l'effet fait au terrain quand une pierre alchimique le porte, ou null s'il n'y fait rien. */
    static @Nullable TerrainEffect of(Holder<MobEffect> effect) {
        return effect.value() instanceof TerrainEffect terrain ? terrain : VANILLA.get(effect);
    }

    /** Les blocs que change une pierre, de haut en bas : un rayon de 0 ne garde que celui qu'elle touche, 1 donne un cube de 3×3×3. */
    static List<BlockPos> cube(BlockPos block, int radius) {
        if (radius <= 0) return List.of(block.immutable());
        return BlockPos.betweenClosedStream(block.offset(-radius, -radius, -radius), block.offset(radius, radius, radius))
                .map(BlockPos::immutable)
                .sorted(Comparator.comparingInt(pos -> -pos.getY()))
                .toList();
    }

    default void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {}

    /** À redéfinir quand l'action dépend du joueur ou de la face touchée. */
    default void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        useOnBlock(world, block, duration, amplifier);
    }

    /** Ticks pendant lesquels le bloc reste changé, affichés à côté de l'effet comme sur une potion. 0 : l'action est immédiate ou définitive. */
    default int durationOnBlock() {
        return 0;
    }

    /** Vrai si l'action vise le joueur lui-même : un distributeur ne peut alors rien en faire. */
    default boolean needsPlayer() {
        return false;
    }

    /** Vrai si la pierre vise l'eau elle-même, comme un seau, plutôt que le bloc derrière. */
    default boolean targetWater() {
        return false;
    }

    default boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return false;
    }

    /** Le même refus, quand il dépend aussi du joueur ou de la force : la pierre n'est alors pas dépensée. */
    default boolean refuses(ServerLevel world, @Nullable Player player, BlockPos block, int amplifier) {
        return isBlockNonApplicable(world, block);
    }

    /** L'eau que le joueur regarde, ou null. La tête sous l'eau, tout le regard en est plein : on ne vise alors que les blocs. */
    static @Nullable BlockHitResult waterInSight(Player player) {
        if (player.isEyeInFluid(FluidTags.WATER)) return null;
        Vec3 eyes = player.getEyePosition();
        Vec3 reach = eyes.add(player.getViewVector(1.0F).scale(player.blockInteractionRange()));
        BlockHitResult hit = player.level().clip(new ClipContext(eyes, reach, ClipContext.Block.OUTLINE, ClipContext.Fluid.WATER, player));
        boolean water = hit.getType() == HitResult.Type.BLOCK && isWater(player.level(), hit.getBlockPos());
        return water ? hit : null;
    }

    /** La même utilisation, mais sur l'eau que le joueur regarde. Sous l'eau, c'est celle devant la face touchée. */
    static UseOnContext aimAtWater(UseOnContext context) {
        if (context.getPlayer() == null) return context;
        BlockHitResult water = waterInSight(context.getPlayer());
        BlockPos front = context.getClickedPos().relative(context.getClickedFace());
        if (water == null && !isWater(context.getLevel(), context.getClickedPos()) && isWater(context.getLevel(), front))
            water = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), front, false);
        return water == null ? context : new UseOnContext(context.getPlayer(), context.getHand(), water);
    }

    private static boolean isWater(Level level, BlockPos pos) {
        return level.getFluidState(pos).is(FluidTags.WATER);
    }
}
