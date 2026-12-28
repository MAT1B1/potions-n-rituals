package com.matibi.potionsnrituals.ritual.staging;

import com.matibi.potionsnrituals.block.custom.BloodTrailBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntity;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Un rituel en train d'être joué chez un client. Les effets y lisent la forme du rituel et le temps écoulé :
 * rien ne passe par le réseau.
 */
public final class Stage {
    /** Fait tomber un éclair purement visuel ; posé par le client. */
    public static BiConsumer<Level, Vec3> lightning = (_, _) -> {};

    public final Level level;
    public final Staging staging;
    public final int duration;
    /** Milieu du rituel, au niveau du sol. */
    public final Vec3 center;
    /** Rayon du cercle qui entoure tout le motif. */
    public final double radius;

    private final List<BlockPos> cells;
    private final List<BlockPos> pedestals = new ArrayList<>();
    private final List<BlockPos> blood = new ArrayList<>();
    private final List<BlockPos> others = new ArrayList<>();

    private int previous;
    private int now;
    private boolean over = false;

    public Stage(Level level, Ritual ritual, BlockPos centerPos, int duration, int startTick) {
        this.level = level;
        this.staging = StagingManager.of(ritual);
        this.duration = duration;
        this.center = Vec3.atBottomCenterOf(centerPos);
        this.cells = cells(ritual, centerPos);
        this.radius = this.cells.stream()
                .mapToDouble(cell -> this.distance(Vec3.atBottomCenterOf(cell)))
                .max().orElse(0) + 0.9;
        this.now = startTick;
        this.previous = startTick;
    }

    /** Cases occupées par le motif d'un rituel. */
    public static List<BlockPos> cells(Ritual ritual, BlockPos center) {
        List<BlockPos> cells = new ArrayList<>();
        List<String> pattern = ritual.pattern();
        int xOffset = pattern.getFirst().length() / 2;
        int zOffset = pattern.size() / 2;
        for (int z = 0; z < pattern.size(); z++)
            for (int x = 0; x < pattern.get(z).length(); x++)
                if (pattern.get(z).charAt(x) != ' ')
                    cells.add(center.offset(x - xOffset, 0, z - zOffset));
        return List.copyOf(cells);
    }

    /** Avance jusqu'à ce tick et joue ce qui s'y passe. Ne recule jamais. */
    public void advance(int tick) {
        this.previous = this.now;
        if (tick <= this.now) return;
        this.now = tick;
        this.readCells();
        for (StageEffect effect : this.staging.effects())
            effect.tick(this);
    }

    public void end() {
        this.over = true;
    }

    /** Les objets des piédestaux suivent-ils encore ce rituel ? */
    public boolean holdsItems() {
        return !this.over && this.now <= this.duration;
    }

    private void readCells() {
        this.pedestals.clear();
        this.blood.clear();
        this.others.clear();
        for (BlockPos cell : this.cells) {
            BlockState state = this.level.getBlockState(cell);
            if (state.getBlock() instanceof PedestalBlock) {
                this.pedestals.add(cell);
                if (this.level.getBlockEntity(cell) instanceof PedestalBlockEntity pedestal) pedestal.stage = this;
            } else if (state.getBlock() instanceof BloodTrailBlock)
                this.blood.add(cell);
            else if (!state.isAir())
                this.others.add(cell);
        }
    }

    // --- Temps ---

    public int tick() {
        return this.now;
    }

    public float time(float partialTicks) {
        return Mth.lerp(partialTicks, this.previous, this.now);
    }

    public float progress(Timing timing) {
        return timing.progress(this.now, this.duration);
    }

    public boolean isDuring(Timing timing) {
        return this.now >= timing.start(this.duration) && this.now < timing.end(this.duration);
    }

    /** Vrai au seul tick où cet instant est atteint. */
    public boolean isStarting(Timing timing) {
        int start = Math.max(1, timing.start(this.duration));
        return this.previous < start && this.now >= start;
    }

    /** Ticks écoulés depuis le début d'un effet, négatif s'il n'a pas commencé. */
    public float since(Timing timing, float time) {
        return time - timing.start(this.duration);
    }

    /**
     * Vrai aux ticks d'une répétition dont l'intervalle passe de {@code first} à {@code last} ticks sur la période.
     */
    public boolean isBeat(Timing timing, float first, float last) {
        if (timing.isInstant()) return this.isStarting(timing);
        if (!this.isDuring(timing)) return false;
        int start = Math.max(1, timing.start(this.duration));
        float length = Math.max(1, timing.end(this.duration) - start);
        return this.now == start
                || beats(this.now - start, length, first, last) != beats(this.previous - start, length, first, last);
    }

    /** Nombre de répétitions déjà passées : l'intégrale de 1 / intervalle. */
    static int beats(float elapsed, float length, float first, float last) {
        if (elapsed <= 0) return 0;
        float slope = (last - first) / length;
        double count = Math.abs(slope) < 1.0E-4 ? elapsed / first : Math.log(1 + slope * elapsed / first) / slope;
        return (int) Math.floor(count + 1.0E-3);
    }

    // --- Lieu ---

    public Vec3 focus() {
        return this.center.add(0, this.staging.focus(), 0);
    }

    public List<BlockPos> pedestals() {
        return this.pedestals;
    }

    public List<BlockPos> blood() {
        return this.blood;
    }

    /** D'où part l'énergie : les ingrédients, ou le sang d'un rituel qui n'a que lui. */
    public List<Vec3> sources() {
        List<Vec3> sources = new ArrayList<>();
        for (BlockPos pedestal : this.pedestals) sources.add(this.itemPose(pedestal, this.now).position);
        for (BlockPos block : this.others) sources.add(Vec3.atCenterOf(block).add(0, 0.6, 0));
        if (sources.isEmpty())
            for (BlockPos cell : this.blood) sources.add(Vec3.atBottomCenterOf(cell).add(0, 0.1, 0));
        return sources;
    }

    /** Position de repos d'un objet sur son piédestal. */
    public static Vec3 restingItem(BlockPos pedestal) {
        return Vec3.atBottomCenterOf(pedestal).add(0, 1, 0);
    }

    public ItemPose itemPose(BlockPos pedestal, float time) {
        ItemPose pose = new ItemPose(restingItem(pedestal));
        for (StageEffect effect : this.staging.effects())
            effect.pose(this, pose, time);
        return pose;
    }

    public double distance(Vec3 point) {
        return Math.hypot(point.x - this.center.x, point.z - this.center.z);
    }

    public Vec3 onCircle(double angle, double radius, double height) {
        return this.center.add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
    }

    // --- Moyens ---

    public RandomSource random() {
        return this.level.getRandom();
    }

    public int color() {
        return this.staging.color();
    }

    /** Le réglage « Particules » du joueur s'applique. */
    public void particle(ParticleOptions particle, Vec3 pos, Vec3 speed) {
        this.level.addParticle(particle, false, false, pos.x, pos.y, pos.z, speed.x, speed.y, speed.z);
    }

    /** Une étincelle qui luit dans le noir et glisse d'un point à un autre. */
    public void glow(int color, Vec3 from, Vec3 to, int ticks) {
        this.particle(new TrailParticleOption(to, color, ticks), from, Vec3.ZERO);
    }

    /** Un nuage de la couleur du rituel, éclairé comme le reste du monde. */
    public void dust(Vec3 pos, float size) {
        this.particle(new DustParticleOptions(this.color(), size), pos, Vec3.ZERO);
    }

    public Vec3 scatter(Vec3 pos, double spread) {
        RandomSource random = this.random();
        return pos.add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread);
    }

    public void sound(Identifier sound, float volume, float pitch) {
        this.level.playLocalSound(this.center.x, this.center.y + 1, this.center.z,
                SoundEvent.createVariableRangeEvent(sound), SoundSource.BLOCKS, volume, pitch, false);
    }

    public static float smooth(float x) {
        float t = Math.clamp(x, 0F, 1F);
        return t * t * (3 - 2 * t);
    }
}
