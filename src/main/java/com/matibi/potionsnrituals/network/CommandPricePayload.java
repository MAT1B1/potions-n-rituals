package com.matibi.potionsnrituals.network;

import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

public record CommandPricePayload(int price) implements CustomPacketPayload {
    public static final Type<CommandPricePayload> TYPE = new Type<>(ModUtils.id("command_price"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CommandPricePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, CommandPricePayload::price,
                    CommandPricePayload::new
            );

    /** Dernier prix annoncé par le serveur, -1 tant qu'aucun n'a été reçu. */
    public static volatile int clientPrice = -1;

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
