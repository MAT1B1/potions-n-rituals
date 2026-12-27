package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.effect.ModEffects;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Positions alimentées par les porteurs de l'effet Activation. SignalGetterMixin y répond comme s'il s'y trouvait un bloc de
 * redstone ; ici, on suit les déplacements et on prévient les blocs voisins, comme le jeu quand on pose ou casse ce bloc.
 */
public class RedstoneAura {
    private record Source(ServerLevel level, LongSet positions) {}

    private static final Map<LivingEntity, Source> SOURCES = new IdentityHashMap<>();
    /** Nombre de porteurs par position : deux joueurs peuvent se tenir au même endroit. */
    private static final Map<ServerLevel, Long2IntOpenHashMap> POWERED = new HashMap<>();

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(_ -> List.copyOf(SOURCES.keySet()).forEach(RedstoneAura::update));
        // Avant la sauvegarde, pour ne pas laisser de lampes allumées dans le monde.
        ServerLifecycleEvents.SERVER_STOPPING.register(_ -> {
            List.copyOf(SOURCES.keySet()).forEach(RedstoneAura::release);
            SOURCES.clear();
            POWERED.clear();
        });
    }

    public static void track(LivingEntity entity) {
        if (entity.level() instanceof ServerLevel level)
            SOURCES.putIfAbsent(entity, new Source(level, LongSet.of()));
    }

    public static boolean isPowered(ServerLevel level, BlockPos pos) {
        if (POWERED.isEmpty()) return false;
        Long2IntOpenHashMap positions = POWERED.get(level);
        return positions != null && positions.containsKey(pos.asLong());
    }

    private static void update(LivingEntity entity) {
        if (entity.isRemoved() || entity.isSpectator() || !entity.hasEffect(ModEffects.ACTIVATION)
                || !(entity.level() instanceof ServerLevel level)) {
            release(entity);
            return;
        }
        Source old = SOURCES.get(entity);
        LongSet positions = occupied(entity);
        if (old.level() == level && old.positions().equals(positions)) return;

        SOURCES.put(entity, new Source(level, positions));
        // Les nouvelles positions d'abord : une lampe voisine des deux ne doit pas s'éteindre entre-temps.
        positions.forEach(pos -> add(level, pos));
        old.positions().forEach(pos -> remove(old.level(), pos));

        old.positions().forEach(pos -> {
            if (old.level() != level || !positions.contains(pos)) notifyAround(old.level(), BlockPos.of(pos));
        });
        positions.forEach(pos -> {
            if (old.level() != level || !old.positions().contains(pos)) notifyAround(level, BlockPos.of(pos));
        });
    }

    private static void release(LivingEntity entity) {
        Source old = SOURCES.remove(entity);
        if (old == null) return;
        old.positions().forEach(pos -> remove(old.level(), pos));
        old.positions().forEach(pos -> notifyAround(old.level(), BlockPos.of(pos)));
    }

    /** La colonne de blocs occupée par le corps, des pieds à la tête. */
    private static LongSet occupied(LivingEntity entity) {
        LongSet positions = new LongOpenHashSet();
        BlockPos feet = entity.blockPosition();
        int top = Math.max(feet.getY(), Mth.ceil(entity.getY() + entity.getBbHeight()) - 1);
        for (int y = feet.getY(); y <= top; y++)
            positions.add(BlockPos.asLong(feet.getX(), y, feet.getZ()));
        return positions;
    }

    private static void add(ServerLevel level, long pos) {
        POWERED.computeIfAbsent(level, _ -> new Long2IntOpenHashMap()).addTo(pos, 1);
    }

    private static void remove(ServerLevel level, long pos) {
        Long2IntOpenHashMap positions = POWERED.get(level);
        if (positions == null) return;
        if (positions.addTo(pos, -1) <= 1) positions.remove(pos);
        if (positions.isEmpty()) POWERED.remove(level);
    }

    private static void notifyAround(ServerLevel level, BlockPos pos) {
        notify(level, pos);
        for (Direction direction : Direction.values())
            notify(level, pos.relative(direction));
    }

    private static void notify(ServerLevel level, BlockPos pos) {
        // Ne jamais charger un chunk pour ça.
        if (level.isLoaded(pos))
            level.neighborChanged(pos, Blocks.REDSTONE_BLOCK, null);
    }
}
