package com.matibi.potionsnrituals.network;

import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;

/** Bloc cherché le plus proche dans le champ de vision, et hors de lui. Une intensité de 0 éteint la lueur. */
public record OreSensePayload(
        float inViewIntensity,  Block inView,
        float offViewIntensity, Block offView, float offViewAngle
) implements CustomPacketPayload {

    public static final OreSensePayload NOTHING = new OreSensePayload(0.0f, Blocks.AIR, 0.0f, Blocks.AIR, 0.0f);

    public static final CustomPacketPayload.Type<OreSensePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ModUtils.id("ore_sense")
            );

    private static final StreamCodec<RegistryFriendlyByteBuf, Block> BLOCK = ByteBufCodecs.registry(Registries.BLOCK);

    public static final StreamCodec<RegistryFriendlyByteBuf, OreSensePayload> CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.FLOAT, OreSensePayload::inViewIntensity,
                    BLOCK,               OreSensePayload::inView,
                    ByteBufCodecs.FLOAT, OreSensePayload::offViewIntensity,
                    BLOCK,               OreSensePayload::offView,
                    ByteBufCodecs.FLOAT, OreSensePayload::offViewAngle,
                    OreSensePayload::new
            );

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}