package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.config.ModConfig;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Blocs aimantés un moment par une pierre de Magnétisme. Rien n'est sauvegardé : un redémarrage les libère. */
public final class MagnetBlocks {
    private static final int PARTICLE_INTERVAL = 4;
    private static final int COLOR = 0xCC4444;
    /** Part de sa vitesse que l'objet garde à chaque tick : sans ce frein, il dépasserait le bloc et tournerait autour. */
    private static final double KEPT_SPEED = 0.8;

    /** Distance au centre du bloc où un objet peut monter sans le toucher. */
    private static final double BESIDE = 0.8;

    private record Magnet(int ticksLeft, double range) {}

    private static final Map<ServerLevel, Long2ObjectOpenHashMap<Magnet>> MAGNETS = new HashMap<>();

    private MagnetBlocks() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(_ -> List.copyOf(MAGNETS.keySet()).forEach(MagnetBlocks::tick));
        ServerLifecycleEvents.SERVER_STOPPED.register(_ -> MAGNETS.clear());
    }

    /** Une nouvelle pierre sur le même bloc remplace l'ancienne : sa portée, et tout son temps. */
    public static void magnetize(ServerLevel level, BlockPos pos, double range, int ticks) {
        MAGNETS.computeIfAbsent(level, _ -> new Long2ObjectOpenHashMap<>()).put(pos.asLong(), new Magnet(ticks, range));
        for (int i = 0; i < 12; i++) showPull(level, pos);
    }

    public static boolean isMagnet(ServerLevel level, BlockPos pos) {
        return MAGNETS.containsKey(level) && MAGNETS.get(level).containsKey(pos.asLong());
    }

    public static void tick(ServerLevel level) {
        Long2ObjectOpenHashMap<Magnet> magnets = MAGNETS.get(level);
        if (magnets == null) return;
        for (Long2ObjectMap.Entry<Magnet> entry : List.copyOf(magnets.long2ObjectEntrySet())) {
            BlockPos pos = BlockPos.of(entry.getLongKey());
            Magnet magnet = entry.getValue();
            boolean loaded = level.isLoaded(pos);
            if (magnet.ticksLeft() <= 0 || loaded && level.getBlockState(pos).isAir()) {
                magnets.remove(pos.asLong());
                continue;
            }
            magnets.put(pos.asLong(), new Magnet(magnet.ticksLeft() - 1, magnet.range()));
            if (!loaded) continue;
            boolean open = level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty();
            for (ItemEntity item : level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(magnet.range())))
                pull(item, aim(item.position().subtract(Vec3.atBottomCenterOf(pos)), open));
            if (magnet.ticksLeft() % PARTICLE_INTERVAL == 0) showPull(level, pos);
        }
        if (magnets.isEmpty()) MAGNETS.remove(level);
    }

    /**
     * Le chemin qui reste à un objet, dont la place est donnée depuis le bas du bloc. Il va juste au-dessus : il s'y pose, et un entonnoir
     * aimanté le ramasse. Arrivé contre le bloc, il s'en écarte d'abord pour monter, sinon il se coincerait sous le rebord de l'entonnoir.
     * Un bloc couvert le colle simplement à lui.
     */
    private static Vec3 aim(Vec3 item, boolean open) {
        if (!open) return new Vec3(0.0, 0.5, 0.0).subtract(item);
        if (item.y >= 1.0 || Math.max(Math.abs(item.x), Math.abs(item.z)) > 1.0) return new Vec3(0.0, 1.25, 0.0).subtract(item);
        boolean alongX = Math.abs(item.x) >= Math.abs(item.z);
        return new Vec3(alongX ? Math.copySign(BESIDE, item.x) - item.x : 0.0, 1.5 - item.y, alongX ? 0.0 : Math.copySign(BESIDE, item.z) - item.z);
    }

    private static void pull(ItemEntity item, Vec3 gap) {
        if (gap.horizontalDistanceSqr() < 0.1 && Math.abs(gap.y) < 0.75) {
            item.setDeltaMovement(item.getDeltaMovement().multiply(0.5, 1.0, 0.5));
            return;
        }
        Vec3 speed = item.getDeltaMovement().scale(KEPT_SPEED).add(gap.normalize().scale(ModConfig.get().magnetism_pull_strength));
        // Jamais plus vite que la distance qui reste, même avec une grande force réglée.
        double excess = speed.length() / gap.length();
        item.setDeltaMovement(excess > 1.0 ? speed.scale(1.0 / excess) : speed);
        item.needsSync = true;
    }

    /** Un trait de limaille, d'un point au hasard autour du bloc jusqu'à lui. */
    private static void showPull(ServerLevel level, BlockPos pos) {
        Vec3 center = Vec3.atCenterOf(pos);
        Vec3 from = center.add(new Vec3(level.getRandom().nextGaussian(), level.getRandom().nextGaussian(), level.getRandom().nextGaussian())
                .normalize().scale(1.5 + level.getRandom().nextDouble()));
        level.sendParticles(new TrailParticleOption(center.offsetRandom(level.getRandom(), 0.8F), COLOR, 15), from.x, from.y, from.z, 1, 0.0, 0.0, 0.0, 0.0);
    }
}
