package com.matibi.potionsnrituals.network;

import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jspecify.annotations.NonNull;

/**
 * Vrai prix d'une commande qui copie, contenu compris : seul le serveur sait ce que renferme un coffre.
 *
 * @param refused le contenu est interdit à la Plume
 * @param unsure  le contenu ne se connaîtra qu'en lançant la commande
 */
public record QuillPricePayload(String command, float cost, boolean refused, boolean unsure) implements CustomPacketPayload {
    public static final Type<QuillPricePayload> TYPE = new Type<>(ModUtils.id("quill_price"));

    public static final StreamCodec<RegistryFriendlyByteBuf, QuillPricePayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, QuillPricePayload::command,
            ByteBufCodecs.FLOAT, QuillPricePayload::cost,
            ByteBufCodecs.BOOL, QuillPricePayload::refused,
            ByteBufCodecs.BOOL, QuillPricePayload::unsure,
            QuillPricePayload::new
    );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
