package com.matibi.potionsnrituals.ritual.staging;

import com.matibi.potionsnrituals.block.custom.flame.Flames;
import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;

/**
 * Les torches et les lanternes autour d'un rituel, telles que ce client les voit. Le serveur garde les vrais blocs
 * jusqu'au bout : un rituel accompli leur donne leur état final ({@link #settle}), un rituel manqué les laisse intacts.
 */
public final class StageFlames {
    private static final int SOUNDS_PER_TICK = 3;
    /** Affiche le bloc et sa lumière, sans réveiller les voisins. */
    private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /** Partagé entre les rituels : deux cercles voisins doivent retrouver le même vrai bloc. */
    private static final Map<Level, Map<BlockPos, Disguise>> DISGUISES = Collections.synchronizedMap(new WeakHashMap<>());

    private record Disguise(BlockState real, BlockState shown) {}

    /** Un effet qui change les flammes des alentours. */
    interface Effect extends StageEffect {
        /** Distance au cercle demandée par la mise en scène ; sinon, celle de la config. */
        Optional<Float> reach();

        default float range() {
            return this.reach().orElseGet(() -> (float) ModConfig.get().ritual_flame_reach);
        }

        /**
         * L'état de cette flamme après l'effet, ou null s'il ne la concerne pas.
         *
         * @param real le bloc d'avant le rituel
         */
        @Nullable BlockState next(BlockState real, BlockState current);
    }

    private final Stage stage;
    private final Map<Float, List<BlockPos>> found = new HashMap<>();
    private final Set<BlockPos> touched = new HashSet<>();
    private int soundsLeft;

    StageFlames(Stage stage) {
        this.stage = stage;
    }

    void nextTick() {
        this.soundsLeft = SOUNDS_PER_TICK;
    }

    /**
     * Passe chaque flamme à son tour, de proche en proche.
     *
     * @param extra  ticks que met la vague au-delà de son moment
     * @param inward du bord vers le centre plutôt que l'inverse
     */
    void sweep(Effect effect, int extra, boolean inward, Consumer<BlockPos> action) {
        Timing timing = effect.timing();
        float reach = effect.range();
        int start = Math.max(1, timing.start(this.stage.duration));
        int length = timing.end(this.stage.duration) + extra - start;
        if (this.stage.tick() < start || this.stage.previousTick() > start + length) return;

        if (this.stage.isStarting(timing)) this.found.remove(reach);
        double range = this.stage.radius + reach;
        for (BlockPos pos : this.found.computeIfAbsent(reach, _ -> around(this.stage.level, this.stage.center, range))) {
            double share = Math.min(1, this.stage.distance(Vec3.atCenterOf(pos)) / range);
            int moment = start + (int) Math.round(Math.max(0, length) * (inward ? 1 - share : share));
            if (this.stage.previousTick() < moment && this.stage.tick() >= moment) action.accept(pos);
        }
    }

    private static List<BlockPos> around(Level level, Vec3 middle, double range) {
        BlockPos center = BlockPos.containing(middle);
        int side = (int) Math.ceil(range);
        List<BlockPos> flames = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-side, -ModConfig.get().ritual_flame_below, -side), center.offset(side, ModConfig.get().ritual_flame_above, side)))
            if (Flames.canBurn(level.getBlockState(pos)) && Math.hypot(pos.getX() + 0.5 - middle.x, pos.getZ() + 0.5 - middle.z) <= range)
                flames.add(pos.immutable());
        return flames;
    }

    /** Les effets sur les flammes, dans l'ordre où ils s'achèvent. */
    private static List<Effect> effects(Staging staging) {
        return staging.effects().stream().filter(Effect.class::isInstance).map(Effect.class::cast)
                .sorted(Comparator.comparingDouble(effect -> effect.timing().to())).toList();
    }

    /** Ce que devient une flamme une fois le rituel accompli. */
    private static BlockState outcome(Staging staging, BlockState real, double beyondCircle) {
        BlockState state = real;
        for (Effect effect : effects(staging)) {
            BlockState next = beyondCircle <= effect.range() ? effect.next(real, state) : null;
            if (next != null) state = next;
        }
        return state;
    }

    /** Côté serveur, quand un rituel accompli se termine : l'état final des flammes devient le vrai. */
    public static void settle(ServerLevel level, Staging staging, BlockPos centerPos, double radius) {
        Vec3 center = Vec3.atBottomCenterOf(centerPos);
        double reach = effects(staging).stream().mapToDouble(Effect::range).max().orElse(-1);
        if (reach < 0) return;
        for (BlockPos pos : around(level, center, radius + reach)) {
            BlockState real = level.getBlockState(pos);
            BlockState settled = outcome(staging, real, Math.hypot(pos.getX() + 0.5 - center.x, pos.getZ() + 0.5 - center.z) - radius);
            if (settled != real) level.setBlockAndUpdate(pos, settled);
        }
    }

    /** Éteint cette flamme dans une bouffée de fumée. */
    void douse(Effect effect, BlockPos pos) {
        BlockState state = this.stage.level.getBlockState(pos);
        if (this.show(effect, pos, state) == null) return;
        Vec3 wick = Flames.wick(state, pos);
        for (int i = 0; i < 5; i++)
            this.stage.particle(ParticleTypes.SMOKE, this.stage.scatter(wick, 0.04), new Vec3(0, 0.02 + 0.01 * i, 0));
        this.stage.particle(ParticleTypes.LARGE_SMOKE, wick, new Vec3(0, 0.04, 0));
        this.sound(wick, SoundEvents.FIRE_EXTINGUISH, 0.2F, 1.6F);
    }

    /** Allume cette flamme dans une gerbe de flammèches. */
    void light(Effect effect, BlockPos pos) {
        BlockState lit = this.show(effect, pos, this.stage.level.getBlockState(pos));
        if (lit == null) return;
        this.flare(pos, lit, 8, 0.03);
        this.sound(Flames.wick(lit, pos), SoundEvents.FIRECHARGE_USE, 0.25F, 1.3F);
    }

    /** Change la couleur de cette flamme. */
    void change(Effect effect, BlockPos pos, boolean soul) {
        BlockState changed = this.show(effect, pos, this.stage.level.getBlockState(pos));
        if (changed == null) return;
        this.flare(pos, changed, 12, 0.02);
        if (soul) this.stage.particle(ParticleTypes.SOUL, Flames.wick(changed, pos), new Vec3(0, 0.05, 0));
        this.sound(Flames.wick(changed, pos), soul ? SoundEvents.SOUL_ESCAPE.value() : SoundEvents.FIRECHARGE_USE, soul ? 0.7F : 0.25F, 1.1F);
    }

    /** Une couronne de flammèches, de la couleur de la nouvelle flamme. */
    private void flare(BlockPos pos, BlockState state, int count, double speed) {
        Vec3 wick = Flames.wick(state, pos);
        ParticleOptions flame = Flames.particle(state);
        for (int i = 0; i < count; i++) {
            double angle = Math.PI * 2 * i / count;
            Vec3 out = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            this.stage.particle(flame, wick.add(out.scale(0.22)), out.scale(speed).add(0, 0.015, 0));
        }
    }

    private void sound(Vec3 pos, SoundEvent sound, float volume, float pitch) {
        if (this.soundsLeft-- <= 0) return;
        this.stage.level.playLocalSound(pos.x, pos.y, pos.z, sound, SoundSource.BLOCKS, volume,
                pitch + this.stage.random().nextFloat() * 0.3F, false);
    }

    private Map<BlockPos, Disguise> disguises() {
        return DISGUISES.computeIfAbsent(this.stage.level, _ -> new HashMap<>());
    }

    /** Le bloc que connaît le serveur. S'il a changé entre-temps, celui qu'on voit est le bon. */
    private BlockState real(BlockPos pos, BlockState current) {
        Disguise disguise = this.disguises().get(pos);
        return disguise != null && disguise.shown == current ? disguise.real : current;
    }

    /** Affiche le résultat de cet effet, ou rend null s'il n'y change rien. */
    private @Nullable BlockState show(Effect effect, BlockPos pos, BlockState current) {
        BlockState real = this.real(pos, current);
        BlockState shown = effect.next(real, current);
        if (shown == null || shown == current) return null;
        this.disguises().put(pos, new Disguise(real, shown));
        this.touched.add(pos);
        this.stage.level.setBlock(pos, shown, FLAGS);
        return shown;
    }

    /** Donne leur vrai état aux flammes, celui de {@link #settle} après un succès. Le serveur a pu en remplacer ou en casser. */
    void restore(boolean accomplished) {
        for (BlockPos pos : this.touched) {
            Disguise disguise = this.disguises().remove(pos);
            if (disguise != null && this.stage.level.getBlockState(pos) == disguise.shown)
                this.stage.level.setBlock(pos, accomplished
                        ? outcome(this.stage.staging, disguise.real, this.stage.distance(Vec3.atCenterOf(pos)) - this.stage.radius)
                        : disguise.real, FLAGS);
        }
        this.touched.clear();
    }
}
