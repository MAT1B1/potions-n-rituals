package com.matibi.potionsnrituals.ritual.staging;

import com.google.gson.JsonElement;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Les modèles de mise en scène, lus dans {@code data/<namespace>/ritual_staging/}. */
public class StagingManager extends SimpleJsonResourceReloadListener<JsonElement> {
    public static final String FOLDER = "ritual_staging";

    private static volatile Map<Identifier, JsonElement> raw = Map.of();
    private static volatile Map<Identifier, Staging> presets = Map.of();
    /** Modèles du serveur distant, {@code null} en solo ou sur le serveur lui-même. */
    private static volatile @Nullable Map<Identifier, Staging> remote;

    public StagingManager() {
        super(ExtraCodecs.JSON, FileToIdConverter.json(FOLDER));
    }

    @Override
    protected void apply(@NonNull Map<Identifier, JsonElement> parsed, @NonNull ResourceManager manager, @NonNull ProfilerFiller profiler) {
        raw = Map.copyOf(parsed);
        presets = decode(raw);
        PotionsNRituals.LOGGER.info("{} modèles de mise en scène de rituel chargés.", presets.size());
    }

    private static Map<Identifier, Staging> decode(Map<Identifier, JsonElement> source) {
        Map<Identifier, Staging> result = new HashMap<>();
        source.forEach((id, json) -> Staging.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(error -> PotionsNRituals.LOGGER.error("Mise en scène invalide {} : {}", id, error))
                .ifPresent(staging -> result.put(id, staging)));
        return Map.copyOf(result);
    }

    public static Map<Identifier, JsonElement> rawStagings() {
        return raw;
    }

    public static void useRemote(Map<Identifier, JsonElement> fromServer) {
        remote = decode(fromServer);
    }

    public static void forgetRemote() {
        remote = null;
    }

    public static Map<Identifier, Staging> presets() {
        Map<Identifier, Staging> fromServer = remote;
        return fromServer != null ? fromServer : presets;
    }

    /** Sans indication, un rituel qui vieillit est un grand rituel, les autres sont petits. */
    public static Staging of(Ritual ritual) {
        Identifier fallback = ritual.ages() ? Staging.GRAND : Staging.SMALL;
        Staging.Choice choice = ritual.staging().orElseGet(() -> Staging.Choice.of(fallback));

        Staging base = presets().get(choice.preset());
        if (base == null) {
            PotionsNRituals.LOGGER.warn("Modèle de mise en scène introuvable : {}", choice.preset());
            base = presets().getOrDefault(fallback, Staging.NONE);
        }
        return choice.applyTo(base);
    }
}
