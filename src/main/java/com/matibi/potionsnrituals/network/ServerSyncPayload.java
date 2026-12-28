package com.matibi.potionsnrituals.network;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import org.jspecify.annotations.NonNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ce que seul le serveur connaît et que le client montre : sa config, ses rituels, leur mise en scène et les recettes du mod
 * (le jeu n'envoie au client que les recettes déjà débloquées). Envoyé à la connexion et après chaque /reload.
 */
public record ServerSyncPayload(String config, Map<Identifier, JsonElement> rituals,
                                Map<Identifier, JsonElement> stagings,
                                List<RecipeDisplay> recipes) implements CustomPacketPayload {
    public static final Type<ServerSyncPayload> TYPE = new Type<>(ModUtils.id("server_sync"));

    // Le JSON voyage tel quel : le passer en NBT changerait les booléens en nombres.
    private static final StreamCodec<io.netty.buffer.ByteBuf, String> TEXT = ByteBufCodecs.stringUtf8(1 << 18);
    private static final StreamCodec<io.netty.buffer.ByteBuf, JsonElement> JSON =
            TEXT.map(JsonParser::parseString, JsonElement::toString);

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerSyncPayload> CODEC =
            StreamCodec.composite(
                    TEXT, ServerSyncPayload::config,
                    ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, JSON), ServerSyncPayload::rituals,
                    ByteBufCodecs.map(HashMap::new, Identifier.STREAM_CODEC, JSON), ServerSyncPayload::stagings,
                    RecipeDisplay.STREAM_CODEC.apply(ByteBufCodecs.list()), ServerSyncPayload::recipes,
                    ServerSyncPayload::new
            );

    /** Recettes du mod annoncées par le serveur, débloquées ou non. */
    public static volatile List<RecipeDisplay> clientRecipes = List.of();

    public static ServerSyncPayload of(MinecraftServer server) {
        List<RecipeDisplay> recipes = server.getRecipeManager().getRecipes().stream()
                .filter(recipe -> recipe.id().identifier().getNamespace().equals(PotionsNRituals.MOD_ID))
                .flatMap(recipe -> recipe.value().display().stream())
                .toList();
        return new ServerSyncPayload(ModConfig.get().toJson(), RitualManager.rawRituals(), StagingManager.rawStagings(), recipes);
    }

    /** Après un changement de config ou de données pendant la partie. */
    public static void sendToAll(MinecraftServer server) {
        ServerSyncPayload payload = of(server);
        server.getPlayerList().getPlayers().forEach(player -> ServerPlayNetworking.send(player, payload));
    }

    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
