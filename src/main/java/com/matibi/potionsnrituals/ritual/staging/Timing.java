package com.matibi.potionsnrituals.ritual.staging;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

/**
 * Moment d'un effet, en fraction de la durée du rituel : 0 au début, 1 quand il s'accomplit.
 * S'écrit {@code "at": 0.5} pour un instant, ou {@code "from": 0.2, "to": 0.8} pour une période.
 */
public record Timing(float from, float to) {
    private static final Codec<Float> FRACTION = Codec.floatRange(0, 1);

    /** Sans précision, l'effet dure tout le rituel. */
    public static final MapCodec<Timing> PERIOD = codec(new Timing(0, 1));
    /** Sans précision, l'effet se joue quand le rituel s'accomplit. */
    public static final MapCodec<Timing> MOMENT = codec(new Timing(1, 1));

    private static MapCodec<Timing> codec(Timing fallback) {
        return RecordCodecBuilder.<Raw>mapCodec(inst -> inst.group(
                FRACTION.optionalFieldOf("at").forGetter(Raw::at),
                FRACTION.optionalFieldOf("from").forGetter(Raw::from),
                FRACTION.optionalFieldOf("to").forGetter(Raw::to)
        ).apply(inst, Raw::new)).flatXmap(raw -> raw.read(fallback), timing -> DataResult.success(Raw.write(timing)));
    }

    public static Timing at(float moment) {
        return new Timing(moment, moment);
    }

    public static Timing between(float from, float to) {
        return new Timing(from, to);
    }

    public boolean isInstant() {
        return this.from == this.to;
    }

    public int start(int duration) {
        return Math.round(this.from * duration);
    }

    public int end(int duration) {
        return Math.round(this.to * duration);
    }

    /** Avancement de la période : 0 avant, 1 après. */
    public float progress(float tick, int duration) {
        float start = this.from * duration;
        float length = (this.to - this.from) * duration;
        if (length <= 0) return tick >= start ? 1 : 0;
        return Math.clamp((tick - start) / length, 0F, 1F);
    }

    private record Raw(Optional<Float> at, Optional<Float> from, Optional<Float> to) {
        private DataResult<Timing> read(Timing fallback) {
            if (this.at.isEmpty() && this.from.isEmpty() && this.to.isEmpty())
                return DataResult.success(fallback);
            if (this.at.isPresent())
                return this.from.isPresent() || this.to.isPresent()
                        ? DataResult.error(() -> "\"at\" ne se combine pas avec \"from\" et \"to\"")
                        : DataResult.success(Timing.at(this.at.get()));
            float start = this.from.orElse(0F);
            float end = this.to.orElse(1F);
            return start > end
                    ? DataResult.error(() -> "\"from\" (" + start + ") dépasse \"to\" (" + end + ")")
                    : DataResult.success(new Timing(start, end));
        }

        private static Raw write(Timing timing) {
            return timing.isInstant()
                    ? new Raw(Optional.of(timing.from), Optional.empty(), Optional.empty())
                    : new Raw(Optional.empty(), Optional.of(timing.from), Optional.of(timing.to));
        }
    }
}
