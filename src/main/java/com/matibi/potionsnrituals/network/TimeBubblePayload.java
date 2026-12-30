package com.matibi.potionsnrituals.network;

import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.UUID;

/** Une bulle de temps arrêté, avec ce qu'il lui reste à durer. */
public record TimeBubblePayload(UUID caster, Vec3 center, float radius, int ticks) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TimeBubblePayload> TYPE =
            new CustomPacketPayload.Type<>(ModUtils.id("time_bubble"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TimeBubblePayload> CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, TimeBubblePayload::caster,
                    Vec3.STREAM_CODEC, TimeBubblePayload::center,
                    ByteBufCodecs.FLOAT, TimeBubblePayload::radius,
                    ByteBufCodecs.VAR_INT, TimeBubblePayload::ticks,
                    TimeBubblePayload::new
            );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
