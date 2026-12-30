package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.effect.TerrainEffect;
import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Machines accélérées ou figées un moment par une pierre de recharge. Rien n'est sauvegardé : un redémarrage les libère. */
public final class MachinePace {
    private static final int PARTICLE_INTERVAL = 10;
    private static final DustParticleOptions FAST_DUST = new DustParticleOptions(0x1FB0FF, 0.8F);
    private static final DustParticleOptions FROZEN_DUST = new DustParticleOptions(0x7000A3, 0.8F);

    /** Moment où chaque machine reprend son rythme. */
    private static final Map<ServerLevel, Long2LongOpenHashMap> FAST = new HashMap<>();
    private static final Map<ServerLevel, Long2LongOpenHashMap> FROZEN = new HashMap<>();

    private MachinePace() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % PARTICLE_INTERVAL != 0) return;
            refresh(FAST, FAST_DUST);
            refresh(FROZEN, FROZEN_DUST);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(_ -> {
            FAST.clear();
            FROZEN.clear();
        });
    }

    /** La dernière pierre l'emporte : accélérer une machine figée la libère. */
    public static void apply(ServerLevel level, BlockPos block, int radius, int ticks, boolean fast) {
        Map<ServerLevel, Long2LongOpenHashMap> chosen = fast ? FAST : FROZEN, other = fast ? FROZEN : FAST;
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            if (!isMachine(level.getBlockEntity(pos), fast)) continue;
            chosen.computeIfAbsent(level, _ -> new Long2LongOpenHashMap()).put(pos.asLong(), level.getGameTime() + ticks);
            if (other.containsKey(level)) other.get(level).remove(pos.asLong());
        }
    }

    public static boolean isMachine(ServerLevel level, BlockPos pos, boolean fast) {
        return isMachine(level.getBlockEntity(pos), fast);
    }

    /** Combien de fois cette machine doit travailler pendant ce tick : 0, 1 ou 2. Dans une bulle de Chronos, rien ne travaille. */
    public static int runs(Level level, BlockEntity machine) {
        if (TimeBubbles.holds(level, machine.getBlockPos())) return 0;
        if (FAST.isEmpty() && FROZEN.isEmpty() || !(level instanceof ServerLevel server)) return 1;
        if (isActive(FROZEN, server, machine) && isMachine(machine, false)) return 0;
        return isActive(FAST, server, machine) && isMachine(machine, true) ? 2 : 1;
    }

    private static boolean isActive(Map<ServerLevel, Long2LongOpenHashMap> machines, ServerLevel level, BlockEntity machine) {
        Long2LongOpenHashMap ends = machines.get(level);
        return ends != null && ends.get(machine.getBlockPos().asLong()) > level.getGameTime();
    }

    /** Un entonnoir se fige, mais ne s'accélère pas : seules les cuissons et les infusions vont plus vite. */
    private static boolean isMachine(@Nullable BlockEntity entity, boolean fast) {
        return entity instanceof AbstractFurnaceBlockEntity || entity instanceof BrewingStandBlockEntity
                || entity instanceof CampfireBlockEntity || !fast && entity instanceof HopperBlockEntity;
    }

    private static void refresh(Map<ServerLevel, Long2LongOpenHashMap> machines, DustParticleOptions dust) {
        machines.forEach((level, ends) -> {
            ends.long2LongEntrySet().removeIf(end -> end.getLongValue() <= level.getGameTime());
            for (Long2LongMap.Entry end : ends.long2LongEntrySet()) {
                BlockPos pos = BlockPos.of(end.getLongKey());
                if (level.isLoaded(pos))
                    level.sendParticles(dust, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 3, 0.35, 0.15, 0.35, 0.0);
            }
        });
        machines.values().removeIf(Long2LongOpenHashMap::isEmpty);
    }
}
