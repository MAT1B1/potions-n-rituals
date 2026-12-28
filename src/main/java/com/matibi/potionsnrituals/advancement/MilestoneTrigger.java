package com.matibi.potionsnrituals.advancement;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.Codec;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

/**
 * Critère de progrès « le joueur a vécu telle étape du mod », pour ce que les critères du jeu ne voient pas.
 * Un datapack peut s'en servir : {@code "trigger": "potions-n-rituals:milestone", "conditions": {"milestone": "ritual/summon_night"}}.
 */
public final class MilestoneTrigger extends SimpleCriterionTrigger<MilestoneTrigger.Instance> {

    public static final String RITUAL_FAILED = "ritual_failed";
    public static final String SEAL_BROKEN = "seal_broken";
    public static final String MIX = "mix";
    public static final String CAULDRON_EXPLOSION = "cauldron_explosion";
    public static final String BREAKABLE_POTION = "breakable_potion";
    public static final String MIASMA_CLOUD = "miasma_cloud";
    public static final String MIASMA_OVERDOSE = "miasma_overdose";
    public static final String SENESCENCE = "senescence";
    public static final String OLD_AGE_DEATH = "old_age_death";
    public static final String REBIRTH = "rebirth";
    public static final String TRANSFUSION = "transfusion";
    public static final String AGELESS = "ageless";
    public static final String HORCRUX = "horcrux";
    public static final String SEVEN_HORCRUXES = "seven_horcruxes";
    public static final String HORCRUX_SACRIFICED = "horcrux_sacrificed";
    public static final String FULL_GAUNTLET = "full_gauntlet";
    public static final String CAPTURE = "capture";
    public static final String QUILL = "quill";

    private static final MilestoneTrigger TRIGGER =
            Registry.register(BuiltInRegistries.TRIGGER_TYPES, ModUtils.id("milestone"), new MilestoneTrigger());

    private MilestoneTrigger() {}

    /** Charge la classe, donc enregistre le critère. */
    public static void register() {}

    /** Étape propre à un rituel : « ritual/summon_night », ou « ritual/pack:nom » s'il vient d'un datapack. */
    public static String ritual(Identifier id) {
        return "ritual/" + (id.getNamespace().equals(PotionsNRituals.MOD_ID) ? id.getPath() : id.toString());
    }

    public static void reach(ServerPlayer player, String milestone) {
        TRIGGER.trigger(player, instance -> instance.milestone().equals(milestone));
    }

    public static Criterion<Instance> reached(String milestone) {
        return TRIGGER.createCriterion(new Instance(milestone));
    }

    @Override
    public @NonNull Codec<Instance> codec() {
        return Instance.CODEC;
    }

    public record Instance(String milestone) implements SimpleInstance {
        private static final Codec<Instance> CODEC =
                Codec.STRING.fieldOf("milestone").codec().xmap(Instance::new, Instance::milestone);

        @Override
        public @NonNull Optional<Holder<LootItemCondition>> player() {
            return Optional.empty();
        }
    }
}
