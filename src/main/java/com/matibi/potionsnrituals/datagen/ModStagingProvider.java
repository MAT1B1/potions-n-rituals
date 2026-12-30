package com.matibi.potionsnrituals.datagen;

import com.matibi.potionsnrituals.ritual.staging.StageEffect;
import com.matibi.potionsnrituals.ritual.staging.StageEffects.*;
import com.matibi.potionsnrituals.ritual.staging.Staging;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import com.matibi.potionsnrituals.ritual.staging.Timing;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/** Les trois modèles de mise en scène. Un rituel en choisit un, sa couleur, et peut y ajouter ou retirer des effets. */
public class ModStagingProvider implements DataProvider {
    private static final int GOLD = 0xFFC83D;
    private static final int RED = 0xE0262A;
    /** Un court silence précède le final. */
    private static final float SILENCE = 0.95F;

    private final FabricPackOutput output;

    public ModStagingProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> ignored) {
        this.output = output;
    }

    /** Discret : les objets se rejoignent bas, sans colonne de lumière. */
    private static Staging small() {
        return new Staging(GOLD, 2.2F, List.of(
                new Circle(Timing.between(0, SILENCE), 0.3F),
                new BloodGlow(Timing.between(0, SILENCE), 0.3F, 0xFF2A1A),
                new Snuff(Timing.at(0.3F)),
                new Douse(Timing.between(0.05F, 0.3F), Optional.empty()),
                new Lift(Timing.between(0.3F, 0.75F), 0.7F, 2),
                new Orb(Timing.between(0.4F, SILENCE), 0.2F),
                new Converge(Timing.between(0.75F, 0.96F), 0.3F),
                rising(SoundEvents.AMETHYST_BLOCK_CHIME, 0.3F, 0.8F, 0.6F, 1.6F, 12, 12),
                new Burst(Timing.at(1), 20, 0.15F),
                new Shockwave(Timing.at(1), 8, 4),
                relight(8),
                once(SoundEvents.BEACON_POWER_SELECT, 1, 1.2F)
        ));
    }

    /** Toutes les étapes, avec la colonne de lumière. */
    private static Staging medium() {
        return new Staging(GOLD, 3, List.of(
                new Circle(Timing.between(0, SILENCE), 0.23F),
                new BloodGlow(Timing.between(0, SILENCE), 0.27F, 0xFF2A1A),
                rising(SoundEvents.WARDEN_HEARTBEAT, 0, 1.2F, 0.8F, 1.4F, 22, 5),
                new Snuff(Timing.at(0.22F)),
                new ChangeFlame(Timing.between(0, 0.22F), Optional.empty(), true),
                new Lift(Timing.between(0.22F, 0.72F), 1.3F, 4),
                new Streams(Timing.between(0.22F, SILENCE)),
                new Orb(Timing.between(0.22F, SILENCE), 0.35F),
                rising(SoundEvents.AMETHYST_BLOCK_CHIME, 0.22F, 1, 0.8F, 1.7F, 8, 8),
                new Converge(Timing.between(0.78F, 0.96F), 0.55F),
                new Douse(Timing.between(0.78F, SILENCE), Optional.empty()),
                new Burst(Timing.at(1), 50, 0.25F),
                new Beam(Timing.at(1), 50, 0.55F),
                new Shockwave(Timing.at(1), 14, 8),
                relight(14),
                once(SoundEvents.TOTEM_USE, 1, 0.6F),
                once(SoundEvents.BEACON_ACTIVATE, 1.5F, 0.7F)
        ));
    }

    /** Comme le moyen, en plus large, avec des éclairs inoffensifs. */
    private static Staging grand() {
        return new Staging(RED, 3.4F, List.of(
                new Circle(Timing.between(0, SILENCE), 0.23F),
                new BloodGlow(Timing.between(0, SILENCE), 0.27F, 0xFF2A1A),
                rising(SoundEvents.WARDEN_HEARTBEAT, 0, 1.6F, 0.7F, 1.4F, 22, 4),
                new Snuff(Timing.at(0.22F)),
                new ChangeFlame(Timing.between(0, 0.22F), Optional.empty(), true),
                new Lift(Timing.between(0.22F, 0.72F), 1.6F, 5),
                new Streams(Timing.between(0.22F, SILENCE)),
                new Orb(Timing.between(0.22F, SILENCE), 0.5F),
                rising(SoundEvents.AMETHYST_BLOCK_CHIME, 0.22F, 1, 0.5F, 1.7F, 8, 6),
                new Lightning(Timing.between(0.55F, SILENCE), 26, 4),
                new Converge(Timing.between(0.78F, 0.96F), 0.8F),
                new Douse(Timing.between(0.7F, SILENCE), Optional.empty()),
                new Burst(Timing.at(1), 90, 0.3F),
                new Beam(Timing.at(1), 70, 0.8F),
                new Shockwave(Timing.at(1), 18, 13),
                relight(18),
                new Lightning(Timing.at(1), 26, 0),
                once(SoundEvents.TOTEM_USE, 1.2F, 0.5F),
                once(SoundEvents.BEACON_ACTIVATE, 2, 0.6F)
        ));
    }

    /** L'onde de choc rallume les torches et les lanternes, chacune avec sa flamme d'origine. */
    private static StageEffect relight(int ticks) {
        return new Light(Timing.at(1), Optional.empty(), Optional.empty(), ticks);
    }

    private static StageEffect rising(SoundEvent sound, float from, float volume, float pitch, float pitchEnd, float every, float everyEnd) {
        return new Sound(Timing.between(from, SILENCE), sound.location(), volume, pitch, Optional.of(pitchEnd),
                every, every == everyEnd ? Optional.empty() : Optional.of(everyEnd));
    }

    private static StageEffect once(SoundEvent sound, float volume, float pitch) {
        return new Sound(Timing.at(1), sound.location(), volume, pitch, Optional.empty(), 20, Optional.empty());
    }

    @Override
    public @NonNull CompletableFuture<?> run(@NonNull CachedOutput writer) {
        PackOutput.PathProvider paths = this.output.createPathProvider(PackOutput.Target.DATA_PACK, StagingManager.FOLDER);
        Map<Identifier, Staging> presets = Map.of(
                Staging.SMALL, small(), Staging.MEDIUM, medium(), Staging.GRAND, grand());
        return CompletableFuture.allOf(presets.entrySet().stream()
                .map(entry -> DataProvider.saveStable(writer,
                        Staging.CODEC.encodeStart(JsonOps.INSTANCE, entry.getValue()).getOrThrow(),
                        paths.json(entry.getKey())))
                .toArray(CompletableFuture<?>[]::new));
    }

    @Override
    public @NonNull String getName() {
        return "Potions N' Rituals - Ritual staging";
    }
}
