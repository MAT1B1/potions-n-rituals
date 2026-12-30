package com.matibi.potionsnrituals.particle;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.entity.Entity;
import org.jspecify.annotations.NonNull;

/**
 * Un cercle posé à plat, avec ou sans particules le long de son tracé. Un seul envoi suffit : chaque client l'anime.
 * <pre>{@code
 * new RingParticleOptions(SparkStyle.STAR, RingStyle.RUNES, 0xFFFFFF, 0xFFC83D, 0.05F)
 *         .radius(0.5F, 6).width(1).lasting(20).sparks(10, 1)
 * }</pre>
 *
 * @param particle      particules semées à chaque tick, ou {@link SparkStyle#NONE}
 * @param ring          dessin du cercle, ou {@link RingStyle#NONE} pour n'avoir que les particules
 * @param speed         rotation, en radians par tick
 * @param startRadius   rayon au départ, en blocs ; égal à {@code endRadius}, le cercle ne grandit pas
 * @param width         épaisseur du trait, en blocs
 * @param duration      ticks
 * @param particles     nombre de particules par tick
 * @param entity        numéro de l'entité suivie, ou {@link #NOBODY}
 * @param height        hauteur au-dessus de la position ou des pieds de l'entité
 * @param sweep         ticks que met le cercle à se tracer, une étoile au bout du trait, ou 0 pour le montrer entier
 */
public record RingParticleOptions(SparkStyle particle, RingStyle ring, int particleColor, int ringColor, float speed,
                                  float startRadius, float endRadius, float width, int duration,
                                  int particles, float particleSize, int entity, float height, int sweep) implements ParticleOptions {
    public static final int NOBODY = -1;

    public static final MapCodec<RingParticleOptions> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SparkStyle.CODEC.optionalFieldOf("particle", SparkStyle.NONE).forGetter(RingParticleOptions::particle),
            RingStyle.CODEC.optionalFieldOf("ring", RingStyle.TRAIL).forGetter(RingParticleOptions::ring),
            ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("particle_color", 0xFFFFFF).forGetter(RingParticleOptions::particleColor),
            ExtraCodecs.RGB_COLOR_CODEC.optionalFieldOf("ring_color", 0xFFFFFF).forGetter(RingParticleOptions::ringColor),
            Codec.floatRange(-10, 10).optionalFieldOf("speed", 0F).forGetter(RingParticleOptions::speed),
            Codec.floatRange(0, 256).optionalFieldOf("start_radius", 0.5F).forGetter(RingParticleOptions::startRadius),
            Codec.floatRange(0, 256).optionalFieldOf("end_radius", 4F).forGetter(RingParticleOptions::endRadius),
            Codec.floatRange(0, 16).optionalFieldOf("width", 1F).forGetter(RingParticleOptions::width),
            Codec.intRange(1, 1200).optionalFieldOf("duration", 20).forGetter(RingParticleOptions::duration),
            Codec.intRange(0, 512).optionalFieldOf("particles", 10).forGetter(RingParticleOptions::particles),
            Codec.floatRange(0.01F, 4).optionalFieldOf("particle_size", 1F).forGetter(RingParticleOptions::particleSize),
            Codec.INT.optionalFieldOf("entity", NOBODY).forGetter(RingParticleOptions::entity),
            Codec.floatRange(-64, 64).optionalFieldOf("height", 0F).forGetter(RingParticleOptions::height),
            Codec.intRange(0, 1200).optionalFieldOf("sweep", 0).forGetter(RingParticleOptions::sweep)
    ).apply(inst, RingParticleOptions::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RingParticleOptions> STREAM_CODEC = StreamCodec.of(
            (buf, ring) -> {
                buf.writeEnum(ring.particle);
                buf.writeEnum(ring.ring);
                buf.writeInt(ring.particleColor);
                buf.writeInt(ring.ringColor);
                buf.writeFloat(ring.speed);
                buf.writeFloat(ring.startRadius);
                buf.writeFloat(ring.endRadius);
                buf.writeFloat(ring.width);
                buf.writeVarInt(ring.duration);
                buf.writeVarInt(ring.particles);
                buf.writeFloat(ring.particleSize);
                buf.writeVarInt(ring.entity);
                buf.writeFloat(ring.height);
                buf.writeVarInt(ring.sweep);
            },
            buf -> new RingParticleOptions(buf.readEnum(SparkStyle.class), buf.readEnum(RingStyle.class), buf.readInt(), buf.readInt(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt(),
                    buf.readVarInt(), buf.readFloat(), buf.readVarInt(), buf.readFloat(), buf.readVarInt()));

    /** Un cercle d'une seconde qui grandit jusqu'à 4 blocs ; les méthodes suivantes règlent le reste. */
    public RingParticleOptions(SparkStyle particle, RingStyle ring, int particleColor, int ringColor, float speed) {
        this(particle, ring, particleColor, ringColor, speed, 0.5F, 4, 1, 20, 10, 1, NOBODY, 0, 0);
    }

    public RingParticleOptions radius(float start, float end) {
        return new RingParticleOptions(particle, ring, particleColor, ringColor, speed, start, end, width, duration, particles, particleSize, entity, height, sweep);
    }

    public RingParticleOptions width(float blocks) {
        return new RingParticleOptions(particle, ring, particleColor, ringColor, speed, startRadius, endRadius, blocks, duration, particles, particleSize, entity, height, sweep);
    }

    public RingParticleOptions lasting(int ticks) {
        return new RingParticleOptions(particle, ring, particleColor, ringColor, speed, startRadius, endRadius, width, ticks, particles, particleSize, entity, height, sweep);
    }

    public RingParticleOptions sparks(int perTick, float size) {
        return new RingParticleOptions(particle, ring, particleColor, ringColor, speed, startRadius, endRadius, width, duration, perTick, size, entity, height, sweep);
    }

    /** Le cercle accompagne cette entité. S'il ne grandit pas, en renvoyer un prolonge celui qu'elle porte déjà. */
    public RingParticleOptions following(Entity entity, float height) {
        return new RingParticleOptions(particle, ring, particleColor, ringColor, speed, startRadius, endRadius, width, duration, particles, particleSize, entity.getId(), height, sweep);
    }

    /** Le cercle se trace peu à peu, et ne se referme qu'au bout de ce temps. */
    public RingParticleOptions tracing(int ticks) {
        return new RingParticleOptions(particle, ring, particleColor, ringColor, speed, startRadius, endRadius, width, duration, particles, particleSize, entity, height, ticks);
    }

    public boolean grows() {
        return startRadius != endRadius;
    }

    /** Ni cercle ni particules : inutile de l'envoyer. */
    public boolean isEmpty() {
        return ring == RingStyle.NONE && (particle == SparkStyle.NONE || particles <= 0);
    }

    @Override
    public @NonNull ParticleType<RingParticleOptions> getType() {
        return ModParticles.RING;
    }
}
