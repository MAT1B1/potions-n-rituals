package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Blocs qu'une pierre des Mains liées empêche tout le monde d'ouvrir ou d'actionner. Rien n'est sauvegardé. */
public final class SealedBlocks {
    private record Seal(ServerLevel level, Set<BlockPos> blocks, long end) {}

    private static final int PARTICLE_INTERVAL = 10;
    private static final DustParticleOptions CHAINS = new DustParticleOptions(0x9F00FF, 0.8F);
    private static final List<Seal> SEALS = new ArrayList<>();

    private SealedBlocks() {}

    public static void register() {
        UseBlockCallback.EVENT.register((player, level, _, hit) -> {
            if (!(level instanceof ServerLevel server) || player.isSpectator()
                    || !isSealed(server, hit.getBlockPos()) || !isUsable(server, hit.getBlockPos())) return InteractionResult.PASS;
            player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.no_interaction.sealed"));
            server.playSound(null, hit.getBlockPos(), SoundEvents.CHEST_LOCKED, SoundSource.BLOCKS, 1.0F, 0.8F);
            return InteractionResult.FAIL;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (SEALS.isEmpty() || server.getTickCount() % PARTICLE_INTERVAL != 0) return;
            SEALS.removeIf(seal -> seal.level.getGameTime() >= seal.end);
            SEALS.forEach(SealedBlocks::show);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(_ -> SEALS.clear());
    }

    public static void seal(ServerLevel level, BlockPos block, int radius, int ticks) {
        Set<BlockPos> sealed = new HashSet<>();
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            if (!isUsable(level, pos)) continue;
            sealed.add(pos);
            sealed.add(otherHalf(level, pos));
        }
        SEALS.add(new Seal(level, sealed, level.getGameTime() + ticks));
    }

    /** Une porte ou un double coffre ne font qu'un : fermer une moitié ferme l'autre. */
    private static BlockPos otherHalf(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof DoorBlock)
            return state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
        boolean pair = state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE) != ChestType.SINGLE;
        return pair ? ChestBlock.getConnectedBlockPos(pos, state) : pos;
    }

    public static boolean isSealed(ServerLevel level, BlockPos pos) {
        for (Seal seal : SEALS)
            if (seal.level == level && level.getGameTime() < seal.end && seal.blocks.contains(pos)) return true;
        return false;
    }

    /** Ce qui s'ouvre ou s'actionne. Poser un bloc ou se coucher reste possible. */
    public static boolean isUsable(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.hasProperty(BlockStateProperties.OPEN) || state.getBlock() instanceof LeverBlock
                || state.getBlock() instanceof ButtonBlock || state.getMenuProvider(level, pos) != null;
    }

    private static void show(Seal seal) {
        for (BlockPos pos : seal.blocks)
            if (seal.level.isLoaded(pos) && isUsable(seal.level, pos))
                seal.level.sendParticles(CHAINS, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 3, 0.4, 0.4, 0.4, 0.0);
    }
}
