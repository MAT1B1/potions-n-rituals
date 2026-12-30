package com.matibi.potionsnrituals.network;

import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

public record AskQuillPricePayload(String command) implements CustomPacketPayload {
    public static final Type<AskQuillPricePayload> TYPE = new Type<>(ModUtils.id("ask_quill_price"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AskQuillPricePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.stringUtf8(256), AskQuillPricePayload::command, AskQuillPricePayload::new);

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
