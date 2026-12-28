package com.matibi.potionsnrituals.ritual;

import com.google.gson.JsonElement;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class RitualManager extends SimpleJsonResourceReloadListener<JsonElement> {

    private static final Map<Identifier, Ritual> RITUALS = new HashMap<>();
    private static final Map<Identifier, JsonElement> RAW_RITUALS = new HashMap<>();
    /** Rituels du serveur distant, {@code null} en solo ou sur le serveur lui-même. */
    private static volatile @Nullable Map<Identifier, Ritual> remote;
    private static final FileToIdConverter CONVERTER = FileToIdConverter.json("rituals");

    public RitualManager() {
        super(ExtraCodecs.JSON, CONVERTER);
    }

    @Override
    protected void apply(@NonNull Map<Identifier, JsonElement> parsed, @NonNull ResourceManager manager, @NonNull ProfilerFiller profiler) {
        RAW_RITUALS.clear();
        RAW_RITUALS.putAll(parsed);
        PotionsNRituals.LOGGER.info("Fichiers JSON des rituels mis en cache ({}). En attente du registre serveur...", RAW_RITUALS.size());
    }

    public static void decodeRituals(HolderLookup.Provider lookup) {
        RITUALS.clear();
        RITUALS.putAll(decode(RAW_RITUALS, lookup));

        if (RITUALS.isEmpty())
            PotionsNRituals.LOGGER.error("Aucun rituel n'a pu être décodé !");
        else
            PotionsNRituals.LOGGER.info("Décodage de {} rituels terminé avec succès !", RITUALS.size());
    }

    private static Map<Identifier, Ritual> decode(Map<Identifier, JsonElement> raw, HolderLookup.Provider lookup) {
        Map<Identifier, Ritual> rituals = new HashMap<>();
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, lookup);

        for (Map.Entry<Identifier, JsonElement> entry : raw.entrySet()) {
            DataResult<Ritual> result = Ritual.CODEC.parse(ops, entry.getValue());
            result.error().ifPresentOrElse(
                    err -> PotionsNRituals.LOGGER.error("Rituel invalide {} : {}", entry.getKey(), err.message()),
                    () -> rituals.put(entry.getKey(), result.result().orElseThrow())
            );
        }
        return rituals;
    }

    public static Map<Identifier, JsonElement> rawRituals() {
        return Map.copyOf(RAW_RITUALS);
    }

    /** Côté client : adopte les rituels du serveur distant. */
    public static void useRemote(Map<Identifier, JsonElement> raw, HolderLookup.Provider lookup) {
        remote = decode(raw, lookup);
    }

    public static void forgetRemote() {
        remote = null;
    }

    public static Map<Identifier, Ritual> getAllRituals() {
        Map<Identifier, Ritual> fromServer = remote;
        return fromServer != null ? fromServer : RITUALS;
    }
}