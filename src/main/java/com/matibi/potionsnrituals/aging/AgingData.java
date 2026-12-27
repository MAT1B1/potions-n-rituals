package com.matibi.potionsnrituals.aging;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * État de vieillissement d'un joueur.
 *
 * @param age         âge en « ticks d'âge » (voir {@link AgingManager})
 * @param ageless     le joueur est protégé par une Pierre Philosophale
 * @param doses       potions bues récemment (décroît avec le temps)
 * @param oldAgeTimer ticks écoulés depuis le dernier jet de mort de vieillesse
 */
public record AgingData(long age, boolean ageless, float doses, int oldAgeTimer) {

    public static final AgingData DEFAULT = new AgingData(0L, false, 0f, 0);

    public static final Codec<AgingData> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.LONG.optionalFieldOf("age", 0L).forGetter(AgingData::age),
            Codec.BOOL.optionalFieldOf("ageless", false).forGetter(AgingData::ageless),
            Codec.FLOAT.optionalFieldOf("doses", 0f).forGetter(AgingData::doses),
            Codec.INT.optionalFieldOf("old_age_timer", 0).forGetter(AgingData::oldAgeTimer)
    ).apply(inst, AgingData::new));

    /** Synchronisé vers le client du joueur pour l'afficher dans son inventaire. */
    public static final StreamCodec<ByteBuf, AgingData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_LONG, AgingData::age,
            ByteBufCodecs.BOOL, AgingData::ageless,
            ByteBufCodecs.FLOAT, AgingData::doses,
            ByteBufCodecs.VAR_INT, AgingData::oldAgeTimer,
            AgingData::new);

    public AgingData withAge(long age) {
        return new AgingData(Math.max(0L, age), ageless, doses, oldAgeTimer);
    }

    public AgingData withAgeless(boolean ageless) {
        return new AgingData(age, ageless, doses, oldAgeTimer);
    }

    public AgingData withDoses(float doses) {
        return new AgingData(age, ageless, Math.max(0f, doses), oldAgeTimer);
    }

    public AgingData withOldAgeTimer(int oldAgeTimer) {
        return new AgingData(age, ageless, doses, oldAgeTimer);
    }
}
