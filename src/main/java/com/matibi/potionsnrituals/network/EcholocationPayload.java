package com.matibi.potionsnrituals.network;

import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

import java.util.List;

public record EcholocationPayload(List<Integer> entityIds, int duration) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<EcholocationPayload> TYPE =
            new CustomPacketPayload.Type<>(ModUtils.id("echolocation"));

    public static final StreamCodec<RegistryFriendlyByteBuf, EcholocationPayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), EcholocationPayload::entityIds,
                    ByteBufCodecs.VAR_INT, EcholocationPayload::duration,
                    EcholocationPayload::new
            );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
