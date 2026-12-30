package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.network.TimeBubblePayload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalEntityTypeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Bulles où Chronos arrête le temps : rien n'y bouge et rien n'y change, sauf celui qui l'a arrêté.
 * Seule la bulle est retenue, jamais ce qu'elle contient : rien ne peut rester figé après elle.
 * Le serveur et chaque client ont les leurs.
 */
public final class TimeBubbles {
    /** Renvoi des bulles en cours, pour qui arrive dans la dimension. */
    private static final int RENEWAL = 20;
    public static final SoundEvent OPENING = SoundEvents.BEACON_DEACTIVATE;
    private static final SoundEvent CLOSING = SoundEvents.BEACON_ACTIVATE;

    /** @param end moment du monde où le temps reprend */
    private record Bubble(UUID caster, Vec3 center, double radius, int ticks, long end) {

        boolean isOver(Level level) {
            return level.getGameTime() >= end;
        }

        boolean contains(Vec3 pos) {
            return pos.distanceToSqr(center) <= radius * radius;
        }

        /** Restent libres : celui qui a arrêté le temps, sa monture et ses projectiles, les boss et les spectateurs. */
        boolean spares(Entity entity) {
            if (entity.getUUID().equals(caster) || entity.isSpectator() || entity.is(ConventionalEntityTypeTags.BOSSES)) return true;
            return entity instanceof Projectile projectile && projectile.getOwner() != null && projectile.getOwner().getUUID().equals(caster);
        }

        TimeBubblePayload payload(Level level) {
            return new TimeBubblePayload(caster, center, (float) radius, (int) (end - level.getGameTime()));
        }
    }

    /** Changements venus de dehors (redstone, support cassé...) que les blocs n'apprendront qu'à la reprise. */
    private record Missed(Set<BlockPos> neighbors, Set<BlockPos> shapes) {}

    /** Lu par le fil du serveur et celui du client : les listes sont remplacées, jamais modifiées. */
    private static final Map<Level, List<Bubble>> BUBBLES = new ConcurrentHashMap<>();
    private static final Map<ServerLevel, Missed> MISSED = new HashMap<>();

    private TimeBubbles() {}

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> server.getAllLevels().forEach(TimeBubbles::tick));
        // Avant la sauvegarde : une torche sans support ne doit pas survivre au rechargement.
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            BUBBLES.keySet().removeIf(level -> !level.isClientSide());
            server.getAllLevels().forEach(TimeBubbles::catchUp);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(_ -> MISSED.clear());
    }

    /** Une seule bulle par lanceur : la nouvelle remplace l'ancienne. */
    public static void open(ServerLevel level, UUID caster, Vec3 center, double radius, int ticks) {
        Bubble bubble = new Bubble(caster, center, radius, ticks, level.getGameTime() + ticks);
        put(level, bubble);
        send(level, bubble);
    }

    /** Côté client : la même bulle, comptée à partir de l'heure de ce client. */
    public static void receive(Level level, TimeBubblePayload payload) {
        BUBBLES.keySet().removeIf(old -> old.isClientSide() && old != level);
        put(level, new Bubble(payload.caster(), payload.center(), payload.radius(), payload.ticks(), level.getGameTime() + payload.ticks()));
    }

    public static void forgetRemote() {
        BUBBLES.keySet().removeIf(Level::isClientSide);
    }

    /** Une monture et ses passagers partagent le même sort. */
    public static boolean freezes(Entity entity) {
        if (BUBBLES.isEmpty()) return false;
        List<Bubble> bubbles = BUBBLES.get(entity.level());
        if (bubbles == null) return false;
        Entity root = entity.getRootVehicle();
        for (Bubble bubble : bubbles)
            if (!bubble.isOver(entity.level()) && bubble.contains(root.getBoundingBox().getCenter())
                    && !bubble.spares(root) && root.getPassengers().stream().noneMatch(bubble::spares)) return true;
        return false;
    }

    /** Vrai pour tout ce qui est dans une bulle, même celui qui a arrêté le temps. */
    public static boolean surrounds(Entity entity) {
        if (BUBBLES.isEmpty()) return false;
        List<Bubble> bubbles = BUBBLES.get(entity.level());
        if (bubbles == null) return false;
        Vec3 center = entity.getBoundingBox().getCenter();
        return bubbles.stream().anyMatch(bubble -> !bubble.isOver(entity.level()) && bubble.contains(center));
    }

    /** Le début et la fin de l'arrêt. Une vraie balise joue les mêmes sons, mais dans la catégorie des blocs. */
    public static boolean isOwnSound(Identifier sound, SoundSource source) {
        return source == SoundSource.PLAYERS && (sound.equals(OPENING.location()) || sound.equals(CLOSING.location()));
    }

    /** Vrai si ce bloc est dans une bulle : personne ne peut le changer, pas même celui qui a arrêté le temps. */
    public static boolean holds(Level level, BlockPos pos) {
        return pause(level, pos) > 0;
    }

    /** De combien de ticks retarder ce que ce bloc devait faire maintenant ; 0 s'il est libre. */
    public static int pause(Level level, BlockPos pos) {
        if (BUBBLES.isEmpty()) return 0;
        List<Bubble> bubbles = BUBBLES.get(level);
        if (bubbles == null) return 0;
        Vec3 center = Vec3.atCenterOf(pos);
        for (Bubble bubble : bubbles)
            if (!bubble.isOver(level) && bubble.contains(center)) return bubble.ticks;
        return 0;
    }

    public static void missNeighbor(ServerLevel level, BlockPos pos) {
        missed(level).neighbors.add(pos.immutable());
    }

    public static void missShape(ServerLevel level, BlockPos pos) {
        missed(level).shapes.add(pos.immutable());
    }

    private static Missed missed(ServerLevel level) {
        return MISSED.computeIfAbsent(level, _ -> new Missed(new LinkedHashSet<>(), new LinkedHashSet<>()));
    }

    private static void put(Level level, Bubble added) {
        BUBBLES.merge(level, List.of(added), (old, _) -> {
            List<Bubble> bubbles = new ArrayList<>(old);
            bubbles.removeIf(bubble -> bubble.caster.equals(added.caster) || bubble.isOver(level));
            bubbles.add(added);
            return List.copyOf(bubbles);
        });
    }

    private static void tick(ServerLevel level) {
        List<Bubble> bubbles = BUBBLES.get(level);
        if (bubbles != null) {
            for (Bubble bubble : bubbles) {
                if (bubble.isOver(level))
                    level.playSound(null, bubble.center.x, bubble.center.y, bubble.center.z, CLOSING, SoundSource.PLAYERS, 1.0F, 1.6F);
                else if (level.getGameTime() % RENEWAL == 0) send(level, bubble);
            }
            List<Bubble> left = bubbles.stream().filter(bubble -> !bubble.isOver(level)).toList();
            if (left.isEmpty()) BUBBLES.remove(level);
            else BUBBLES.put(level, left);
        }
        catchUp(level);
    }

    /** Les blocs libérés découvrent ce qui a changé autour d'eux pendant l'arrêt. */
    private static void catchUp(ServerLevel level) {
        Missed missed = MISSED.get(level);
        if (missed == null) return;
        for (BlockPos pos : freed(level, missed.shapes)) {
            BlockState state = level.getBlockState(pos);
            Block.updateOrDestroy(state, Block.updateFromNeighbourShapes(state, level, pos), level, pos, Block.UPDATE_ALL);
        }
        for (BlockPos pos : freed(level, missed.neighbors))
            level.neighborChanged(pos, level.getBlockState(pos).getBlock(), null);
        if (missed.shapes.isEmpty() && missed.neighbors.isEmpty()) MISSED.remove(level);
    }

    private static List<BlockPos> freed(ServerLevel level, Set<BlockPos> waiting) {
        List<BlockPos> freed = waiting.stream().filter(pos -> !holds(level, pos)).toList();
        freed.forEach(waiting::remove);
        return freed.stream().filter(level::isLoaded).toList();
    }

    private static void send(ServerLevel level, Bubble bubble) {
        for (ServerPlayer player : level.players()) ServerPlayNetworking.send(player, bubble.payload(level));
    }
}
