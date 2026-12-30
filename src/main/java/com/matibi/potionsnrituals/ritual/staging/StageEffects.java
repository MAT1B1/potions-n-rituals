package com.matibi.potionsnrituals.ritual.staging;

import com.matibi.potionsnrituals.block.custom.flame.Flames;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.particle.RingParticleOptions;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Les effets fournis par le mod. */
public final class StageEffects {
    private static final Codec<Integer> TICKS = Codec.intRange(1, 200);
    private static final Codec<Float> INTERVAL = Codec.floatRange(1, 1200);

    private StageEffects() {}

    /** Noms de tous les effets, y compris ceux ajoutés par {@link StageEffect#register}. */
    public static Set<String> names() {
        Objects.requireNonNull(Loaded.TYPES);
        return Set.copyOf(StageEffect.TYPES.keySet());
    }

    public static Optional<StageEffect.Type<?>> type(String name) {
        Objects.requireNonNull(Loaded.TYPES);
        return Optional.ofNullable(StageEffect.TYPES.get(name));
    }

    /** Un cercle se trace autour du motif, puis y reste. {@code trace} : part de la période que prend le tracé. */
    public record Circle(Timing timing, float trace) implements StageEffect {
        private static final int RENEWAL = 10, LIFE = 20, FADE = 4;

        public static final Type<Circle> TYPE = StageEffect.register("circle", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Circle::timing),
                Codec.floatRange(0, 1).optionalFieldOf("trace", 0.25F).forGetter(Circle::trace)
        ).apply(inst, Circle::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            // Prolongé peu à peu : un joueur qui arrive en cours de rituel le voit aussi.
            if (!stage.isBeat(this.timing, RENEWAL, RENEWAL)) return;
            ModConfig config = ModConfig.local();
            int end = this.timing.end(stage.duration);
            RingParticleOptions ring = new RingParticleOptions(config.circle_particle, config.circle_ring, stage.color(), stage.color(), config.circle_ring_speed)
                    .radius((float) stage.radius, (float) stage.radius).width(config.circle_ring_width)
                    .lasting(Math.min(LIFE, end - stage.tick() + FADE)).sparks(config.circle_particles, config.circle_particle_size)
                    .tracing(Math.round(this.trace * (end - this.timing.start(stage.duration))));
            if (!ring.isEmpty()) stage.ring(ring, 0.1);
        }
    }

    /** Le sang s'allume du bord vers le centre, comme de la redstone. {@code spread} : part de la période que met la lueur à l'atteindre. */
    public record BloodGlow(Timing timing, float spread, int color) implements StageEffect {
        /** Ticks que met une case à s'allumer, et tout le sang à s'éteindre. */
        private static final float KINDLE = 6, FADE = 10;

        public static final Type<BloodGlow> TYPE = StageEffect.register("blood_glow", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(BloodGlow::timing),
                Codec.floatRange(0, 1).optionalFieldOf("spread", 0.3F).forGetter(BloodGlow::spread),
                Staging.COLOR.optionalFieldOf("color", 0xFF2A1A).forGetter(BloodGlow::color)
        ).apply(inst, BloodGlow::new)));

        @Override
        public Type<?> type() { return TYPE; }

        /** Le sang lui-même est dessiné par RitualControllerRenderer. */
        @Override
        public void tick(Stage stage) {}

        /** Éclat de cette case, de 0 à 1 : elle s'allume à son tour, puis gagne en force jusqu'à la fin. */
        public float light(Stage stage, BlockPos cell, float time) {
            float start = this.timing.start(stage.duration), end = this.timing.end(stage.duration);
            double fromEdge = Math.clamp(1 - stage.distance(Vec3.atCenterOf(cell)) / stage.radius, 0.0, 1.0);
            float lit = (float) (time - start - fromEdge * this.spread * (end - start));
            float kindled = Math.clamp(lit / KINDLE, 0F, 1F), fading = Math.clamp(1 - (time - end) / FADE, 0F, 1F);
            return kindled * fading * (0.6F + 0.4F * this.timing.progress(time, stage.duration));
        }
    }

    /** Les flammes des piédestaux s'éteignent : elles cacheraient les objets qui s'élèvent. */
    public record Snuff(Timing timing) implements StageEffect {
        public static final Type<Snuff> TYPE = StageEffect.register("snuff",
                Timing.MOMENT.xmap(Snuff::new, Snuff::timing));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void begin(ServerLevel level, List<BlockPos> cells) {
            for (BlockPos cell : cells) {
                BlockState state = level.getBlockState(cell);
                if (!(state.getBlock() instanceof PedestalBlock) || !state.getValue(PedestalBlock.LIT)) continue;
                level.setBlock(cell, state.setValue(PedestalBlock.LIT, false), Block.UPDATE_ALL);
                level.playSound(null, cell, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.15F, 1.4F);
            }
        }
    }

    private static final Codec<Float> REACH = Codec.floatRange(0, 16);

    /** Les torches et les lanternes des alentours s'éteignent, du bord vers le centre. {@code reach} : distance au cercle, sinon celle de la config. */
    public record Douse(Timing timing, Optional<Float> reach) implements StageFlames.Effect {
        public static final Type<Douse> TYPE = StageEffect.register("douse", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Douse::timing),
                REACH.optionalFieldOf("reach").forGetter(Douse::reach)
        ).apply(inst, Douse::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            stage.flames.sweep(this, 0, true, pos -> stage.flames.douse(this, pos));
        }

        @Override
        public @Nullable BlockState next(BlockState real, BlockState current) {
            return Flames.doused(current);
        }
    }

    /**
     * Les torches et les lanternes éteintes s'allument, du centre vers le bord.
     *
     * @param soul  flamme bleue ou ordinaire ; sans précision, chacune reprend la sienne
     * @param ticks durée de la vague au-delà de son moment
     */
    public record Light(Timing timing, Optional<Float> reach, Optional<Boolean> soul, int ticks) implements StageFlames.Effect {
        public static final Type<Light> TYPE = StageEffect.register("light", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.MOMENT.forGetter(Light::timing),
                REACH.optionalFieldOf("reach").forGetter(Light::reach),
                Codec.BOOL.optionalFieldOf("soul").forGetter(Light::soul),
                TICKS.optionalFieldOf("ticks", 10).forGetter(Light::ticks)
        ).apply(inst, Light::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public int lingering() { return this.ticks; }

        @Override
        public void tick(Stage stage) {
            stage.flames.sweep(this, this.ticks, false, pos -> stage.flames.light(this, pos));
        }

        @Override
        public @Nullable BlockState next(BlockState real, BlockState current) {
            if (Flames.doused(current) != null) return null;
            return this.soul.isEmpty() && Flames.doused(real) != null ? real : Flames.burning(real, this.soul.orElse(false));
        }
    }

    /** Les flammes allumées passent au bleu ({@code soul}) ou reviennent à l'orange, du centre vers le bord. */
    public record ChangeFlame(Timing timing, Optional<Float> reach, boolean soul) implements StageFlames.Effect {
        public static final Type<ChangeFlame> TYPE = StageEffect.register("change_flame", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(ChangeFlame::timing),
                REACH.optionalFieldOf("reach").forGetter(ChangeFlame::reach),
                Codec.BOOL.optionalFieldOf("soul", true).forGetter(ChangeFlame::soul)
        ).apply(inst, ChangeFlame::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            stage.flames.sweep(this, 0, false, pos -> stage.flames.change(this, pos, this.soul));
        }

        @Override
        public @Nullable BlockState next(BlockState real, BlockState current) {
            return Flames.doused(current) == null ? null : Flames.burning(current, this.soul);
        }
    }

    /** Les objets s'élèvent et tournent de plus en plus vite. */
    public record Lift(Timing timing, float height, float turns) implements StageEffect {
        public static final Type<Lift> TYPE = StageEffect.register("lift", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Lift::timing),
                Codec.floatRange(0, 16).optionalFieldOf("height", 1.3F).forGetter(Lift::height),
                Codec.floatRange(0, 100).optionalFieldOf("turns", 4F).forGetter(Lift::turns)
        ).apply(inst, Lift::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void pose(Stage stage, ItemPose pose, float time) {
            float progress = this.timing.progress(time, stage.duration);
            pose.position = pose.position.add(0, this.height * Stage.smooth(progress), 0);
            pose.spin += 360 * this.turns * progress * progress * progress;
        }
    }

    /** Des filets de lumière vont des ingrédients au foyer. */
    public record Streams(Timing timing) implements StageEffect {
        private static final int MAX_PER_TICK = 12;

        public static final Type<Streams> TYPE = StageEffect.register("streams",
                Timing.PERIOD.xmap(Streams::new, Streams::timing));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            if (!stage.isDuring(this.timing)) return;
            List<Vec3> sources = stage.sources();
            Vec3 focus = stage.focus();
            float chance = Math.min(1.5F, (float) MAX_PER_TICK / Math.max(1, sources.size()));
            for (Vec3 source : sources) {
                if (source.closerThan(focus, 0.5)) continue;
                for (float left = chance; left > 0; left--)
                    if (stage.random().nextFloat() < left)
                        stage.glow(stage.color(), stage.scatter(source, 0.05), focus, 14);
            }
        }
    }

    /** Une boule de lumière grossit au foyer. */
    public record Orb(Timing timing, float size) implements StageEffect {
        public static final Type<Orb> TYPE = StageEffect.register("orb", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Orb::timing),
                Codec.floatRange(0, 8).optionalFieldOf("size", 0.35F).forGetter(Orb::size)
        ).apply(inst, Orb::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            if (!stage.isDuring(this.timing)) return;
            float growth = Stage.smooth(stage.progress(this.timing));
            Vec3 focus = stage.focus();
            int count = 1 + (int) (growth * 18);
            for (int i = 0; i < count; i++) {
                Vec3 pos = stage.scatter(focus, 0.05 + this.size * 0.5 * growth);
                stage.glow(stage.color(), pos, focus.add(focus.subtract(pos).scale(0.4)), 10);
            }
            if (stage.random().nextFloat() < growth * 0.3F)
                stage.particle(ParticleTypes.END_ROD, stage.scatter(focus, this.size * 0.3), stage.scatter(Vec3.ZERO, 0.015));
        }
    }

    /** Les objets sont aspirés en spirale par le foyer et y disparaissent. */
    public record Converge(Timing timing, float turns) implements StageEffect {
        public static final Type<Converge> TYPE = StageEffect.register("converge", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Converge::timing),
                Codec.floatRange(0, 20).optionalFieldOf("turns", 0.55F).forGetter(Converge::turns)
        ).apply(inst, Converge::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void pose(Stage stage, ItemPose pose, float time) {
            float progress = this.timing.progress(time, stage.duration);
            if (progress <= 0) return;
            float pull = Stage.smooth(progress);
            double angle = Math.PI * 2 * this.turns * pull;
            double cos = Math.cos(angle) * (1 - pull);
            double sin = Math.sin(angle) * (1 - pull);
            Vec3 focus = stage.focus();
            double x = pose.position.x - focus.x;
            double z = pose.position.z - focus.z;
            pose.position = new Vec3(
                    focus.x + x * cos - z * sin,
                    pose.position.y + (focus.y - pose.position.y) * pull,
                    focus.z + x * sin + z * cos);
            pose.scale *= 1 - Stage.smooth((progress - 0.5F) / 0.5F);
        }
    }

    /**
     * Des éclairs inoffensifs. Sur une période, ils tombent autour du rituel ; à un instant, un seul frappe le centre.
     *
     * @param every  ticks entre deux éclairs
     * @param margin distance au cercle, en blocs
     */
    public record Lightning(Timing timing, float every, float margin) implements StageEffect {
        public static final Type<Lightning> TYPE = StageEffect.register("lightning", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Lightning::timing),
                INTERVAL.optionalFieldOf("every", 26F).forGetter(Lightning::every),
                Codec.floatRange(0, 32).optionalFieldOf("margin", 4F).forGetter(Lightning::margin)
        ).apply(inst, Lightning::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            if (!stage.isBeat(this.timing, this.every, this.every)) return;
            Stage.lightning.accept(stage.level, this.timing.isInstant()
                    ? stage.center
                    : stage.onCircle(stage.random().nextDouble() * Math.PI * 2, stage.radius + this.margin, 0));
        }
    }

    /** Une colonne de lumière monte du centre, puis s'amincit. Dessinée par {@code RitualControllerRenderer}. */
    public record Beam(Timing timing, int ticks, float width) implements StageEffect {
        public static final Type<Beam> TYPE = StageEffect.register("beam", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.MOMENT.forGetter(Beam::timing),
                TICKS.optionalFieldOf("ticks", 50).forGetter(Beam::ticks),
                Codec.floatRange(0, 8).optionalFieldOf("width", 0.55F).forGetter(Beam::width)
        ).apply(inst, Beam::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public int lingering() { return this.ticks; }

        /** Rayon à cet instant, 0 si la colonne n'est pas visible. */
        public float radius(Stage stage, float time) {
            float since = stage.since(this.timing, time);
            float left = this.timing.end(stage.duration) + this.ticks - time;
            if (since <= 0 || left <= 0) return 0;
            return this.width * Stage.smooth(since / 4) * Stage.smooth(left / (this.ticks * 0.65F));
        }
    }

    /** Un anneau de lumière court au sol. Son dessin et ses particules sont choisis par chaque joueur, dans sa config. */
    public record Shockwave(Timing timing, int ticks, float range) implements StageEffect {
        public static final Type<Shockwave> TYPE = StageEffect.register("shockwave", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.MOMENT.forGetter(Shockwave::timing),
                TICKS.optionalFieldOf("ticks", 14).forGetter(Shockwave::ticks),
                Codec.floatRange(0, 32).optionalFieldOf("range", 8F).forGetter(Shockwave::range)
        ).apply(inst, Shockwave::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public int lingering() { return this.ticks; }

        @Override
        public void tick(Stage stage) {
            if (!stage.isStarting(this.timing)) return;
            ModConfig config = ModConfig.local();
            boolean ritual = config.shockwave_ritual_color;
            RingParticleOptions ring = new RingParticleOptions(config.shockwave_particle, config.shockwave_ring,
                    ritual ? stage.color() : config.shockwave_particle_color, ritual ? stage.color() : config.shockwave_ring_color,
                    config.shockwave_ring_speed)
                    .radius(0.6F, 0.6F + this.range).width(config.shockwave_ring_width).lasting(this.ticks)
                    .sparks(config.shockwave_particles, config.shockwave_particle_size);
            if (!ring.isEmpty()) stage.particle(ring, stage.center.add(0, 0.12, 0), Vec3.ZERO);
        }
    }

    /** Un éclat de lumière au foyer, et une gerbe d'étincelles. */
    public record Burst(Timing timing, int count, float speed) implements StageEffect {
        public static final Type<Burst> TYPE = StageEffect.register("burst", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.MOMENT.forGetter(Burst::timing),
                Codec.intRange(0, 300).optionalFieldOf("count", 50).forGetter(Burst::count),
                Codec.floatRange(0, 2).optionalFieldOf("speed", 0.25F).forGetter(Burst::speed)
        ).apply(inst, Burst::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            if (!stage.isStarting(this.timing)) return;
            Vec3 focus = stage.focus();
            stage.particle(ColorParticleOption.create(ParticleTypes.FLASH, 0xFF000000 | stage.color()), focus, Vec3.ZERO);
            for (int i = 0; i < this.count; i++)
                stage.particle(ParticleTypes.END_ROD, stage.scatter(focus, 0.2), stage.scatter(Vec3.ZERO, this.speed * 0.6));
        }
    }

    /**
     * Un son, joué une fois à un instant ou répété sur une période.
     *
     * @param every     ticks entre deux répétitions, au début de la période
     * @param everyEnd  le même intervalle à la fin
     */
    public record Sound(Timing timing, Identifier sound, float volume, float pitch, Optional<Float> pitchEnd,
                        float every, Optional<Float> everyEnd) implements StageEffect {
        public static final Type<Sound> TYPE = StageEffect.register("sound", RecordCodecBuilder.mapCodec(inst -> inst.group(
                Timing.PERIOD.forGetter(Sound::timing),
                Identifier.CODEC.fieldOf("sound").forGetter(Sound::sound),
                Codec.floatRange(0, 10).optionalFieldOf("volume", 1F).forGetter(Sound::volume),
                Codec.floatRange(0.5F, 2).optionalFieldOf("pitch", 1F).forGetter(Sound::pitch),
                Codec.floatRange(0.5F, 2).optionalFieldOf("pitch_end").forGetter(Sound::pitchEnd),
                INTERVAL.optionalFieldOf("every", 20F).forGetter(Sound::every),
                INTERVAL.optionalFieldOf("every_end").forGetter(Sound::everyEnd)
        ).apply(inst, Sound::new)));

        @Override
        public Type<?> type() { return TYPE; }

        @Override
        public void tick(Stage stage) {
            if (!stage.isBeat(this.timing, this.every, this.everyEnd.orElse(this.every))) return;
            float progress = this.timing.isInstant() ? 0 : stage.progress(this.timing);
            stage.sound(this.sound, this.volume, this.pitch + (this.pitchEnd.orElse(this.pitch) - this.pitch) * progress);
        }
    }

    /** Charge les effets du mod : une classe imbriquée ne s'enregistre qu'une fois chargée. */
    private static final class Loaded {
        private static final List<StageEffect.Type<?>> TYPES = List.of(
                Circle.TYPE, BloodGlow.TYPE, Snuff.TYPE, Douse.TYPE, Light.TYPE, ChangeFlame.TYPE, Lift.TYPE, Streams.TYPE, Orb.TYPE,
                Converge.TYPE, Lightning.TYPE, Beam.TYPE, Shockwave.TYPE, Burst.TYPE, Sound.TYPE);
    }
}
