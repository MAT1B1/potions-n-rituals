package com.matibi.potionsnrituals.potion;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.world.item.component.BrewingFuel;
import net.minecraft.world.level.storage.loot.providers.number.floats.ResolvableFloat;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.Potions;

import com.matibi.potionsnrituals.config.ModConfig;

public class ModPotions {

    /** Une recette d'alambic : potion de départ + ingrédient = potion obtenue (pour les trois contenants). */
    public record Mix(Holder<Potion> from, Item ingredient, Holder<Potion> to) {}

    private static final List<Mix> MIXES = new ArrayList<>();
    private static final List<Mix> VANILLA_BOOK_MIXES = new ArrayList<>();

    public static final Holder<Potion>
            // ── Vanilla extended ─────────────────────────────────────────────────────
            LEVITATION = reg(MobEffects.LEVITATION, ModConfig.get().dur_very_short, 0, "levitation", "levitation"),
            LONG_LEVITATION = reg(MobEffects.LEVITATION, ModConfig.get().dur_short, 0, "levitation", "long_levitation"),

            GLOWING = reg(MobEffects.GLOWING, ModConfig.get().dur_basic, 0, "glowing", "glowing"),
            LONG_GLOWING = reg(MobEffects.GLOWING, ModConfig.get().dur_long, 0, "glowing", "long_glowing"),

            ALCOHOL = reg(MobEffects.NAUSEA, ModConfig.get().dur_basic, 0, "alcohol", "alcohol"),
            LONG_ALCOHOL = reg(MobEffects.NAUSEA, ModConfig.get().dur_long, 0, "alcohol", "long_alcohol"),
            STRONG_ALCOHOL = reg(MobEffects.NAUSEA, ModConfig.get().dur_basic, 1, "alcohol", "strong_alcohol"),

            DARKNESS = reg(MobEffects.DARKNESS, ModConfig.get().dur_short, 0, "darkness", "darkness"),
            LONG_DARKNESS = reg(MobEffects.DARKNESS, ModConfig.get().dur_basic, 0, "darkness", "long_darkness"),

            HASTE = reg(MobEffects.HASTE, ModConfig.get().dur_basic, 0, "haste", "haste"),
            LONG_HASTE = reg(MobEffects.HASTE, ModConfig.get().dur_long, 0, "haste", "long_haste"),
            STRONG_HASTE = reg(MobEffects.HASTE, ModConfig.get().dur_basic, 1, "haste", "strong_haste"),

            MINING_FATIGUE = reg(MobEffects.MINING_FATIGUE, ModConfig.get().dur_basic, 0, "mining_fatigue", "mining_fatigue"),
            LONG_MINING_FATIGUE = reg(MobEffects.MINING_FATIGUE, ModConfig.get().dur_long, 0, "mining_fatigue", "long_mining_fatigue"),
            STRONG_MINING_FATIGUE = reg(MobEffects.MINING_FATIGUE, ModConfig.get().dur_basic, 1, "mining_fatigue", "strong_mining_fatigue"),

            // ── Permanent ────────────────────────────────────────────────────────────
            PERM_HEALTH = reg(ModEffects.PERM_HEALTH, ModConfig.get().dur_instant, 0, "perm_health", "perm_health"),
            PERM_SPEED = reg(ModEffects.PERM_SPEED, ModConfig.get().dur_instant, 0, "perm_speed", "perm_speed"),
            PERM_STRENGTH = reg(ModEffects.PERM_STRENGTH, ModConfig.get().dur_instant, 0, "perm_strength", "perm_strength"),

            // ── Terrain ──────────────────────────────────────────────────────────────
            ACID = reg(ModEffects.ACID, ModConfig.get().dur_short, 0, "acid", "acid"),
            LONG_ACID = reg(ModEffects.ACID, ModConfig.get().dur_basic, 0, "acid", "long_acid"),
            STRONG_ACID = reg(ModEffects.ACID, ModConfig.get().dur_short, 1, "acid", "strong_acid"),

            ALCHEMIST = reg(ModEffects.ALCHEMIST, ModConfig.get().dur_instant, 0, "alchemist", "alchemist"),

            GIANT = reg(ModEffects.GIANT, ModConfig.get().dur_basic, 0, "giant", "giant"),
            LONG_GIANT = reg(ModEffects.GIANT, ModConfig.get().dur_long, 0, "giant", "long_giant"),
            STRONG_GIANT = reg(ModEffects.GIANT, ModConfig.get().dur_basic, 1, "giant", "strong_giant"),

            IGNITION = reg(ModEffects.IGNITION, ModConfig.get().dur_short, 0, "ignition", "ignition"),
            LONG_IGNITION = reg(ModEffects.IGNITION, ModConfig.get().dur_basic, 0, "ignition", "long_ignition"),

            PETRIFICATION = reg(ModEffects.PETRIFICATION, ModConfig.get().dur_short, 0, "petrification", "petrification"),
            LONG_PETRIFICATION = reg(ModEffects.PETRIFICATION, ModConfig.get().dur_basic, 0, "petrification", "long_petrification"),
            STRONG_PETRIFICATION = reg(ModEffects.PETRIFICATION, ModConfig.get().dur_short, 1, "petrification", "strong_petrification"),

            RESURRECTION = reg(ModEffects.RESURRECTION, ModConfig.get().dur_inf, 0, "resurrection", "resurrection"),

            // ── Normal ───────────────────────────────────────────────────────────────
            ADHESION = reg(ModEffects.ADHESION, ModConfig.get().dur_basic, 0, "adhesion", "adhesion"),
            LONG_ADHESION = reg(ModEffects.ADHESION, ModConfig.get().dur_long, 0, "adhesion", "long_adhesion"),

            BERSERK = reg(ModEffects.BERSERK, ModConfig.get().dur_short, 0, "berserk", "berserk"),
            LONG_BERSERK = reg(ModEffects.BERSERK, ModConfig.get().dur_basic, 0, "berserk", "long_berserk"),
            STRONG_BERSERK = reg(ModEffects.BERSERK, ModConfig.get().dur_short, 1, "berserk", "strong_berserk"),

            BRAINWASHING = reg(ModEffects.BRAINWASHING, ModConfig.get().dur_basic, 0, "brainwashing", "brainwashing"),
            LONG_BRAINWASHING = reg(ModEffects.BRAINWASHING, ModConfig.get().dur_long, 0, "brainwashing", "long_brainwashing"),

            DEATH = reg(ModEffects.DEATH, ModConfig.get().dur_instant, 0, "death", "death"),

            DOUBLE_HEALTH = reg(ModEffects.DOUBLE_HEALTH, ModConfig.get().dur_instant, 0, "double_health", "double_health"),
            STRONG_DOUBLE_HEALTH = reg(ModEffects.DOUBLE_HEALTH, ModConfig.get().dur_instant, 1, "double_health", "strong_double_health"),

            DWARF = reg(ModEffects.DWARF, ModConfig.get().dur_basic, 0, "dwarf", "dwarf"),
            LONG_DWARF = reg(ModEffects.DWARF, ModConfig.get().dur_long, 0, "dwarf", "long_dwarf"),
            STRONG_DWARF = reg(ModEffects.DWARF, ModConfig.get().dur_basic, 1, "dwarf", "strong_dwarf"),

            GHOST_WALK = reg(ModEffects.GHOST_WALK, ModConfig.get().dur_very_short, 0, "ghost_walk", "ghost_walk"),
            LONG_GHOST_WALK = reg(ModEffects.GHOST_WALK, ModConfig.get().dur_short, 0, "ghost_walk", "long_ghost_walk"),

            LIQUID_WALKER = reg(ModEffects.LIQUID_WALKER, ModConfig.get().dur_basic, 0, "liquid_walker", "liquid_walker"),
            LONG_LIQUID_WALKER = reg(ModEffects.LIQUID_WALKER, ModConfig.get().dur_long, 0, "liquid_walker", "long_liquid_walker"),
            STRONG_LIQUID_WALKER = reg(ModEffects.LIQUID_WALKER, ModConfig.get().dur_basic, 1, "liquid_walker", "strong_liquid_walker"),

            LONG_COOLDOWN = reg(ModEffects.LONG_COOLDOWN, ModConfig.get().dur_basic, 0, "long_cooldown", "long_cooldown"),
            LONG_LONG_COOLDOWN = reg(ModEffects.LONG_COOLDOWN, ModConfig.get().dur_long, 0, "long_cooldown", "long_long_cooldown"),

            LONG_LEG = reg(ModEffects.LONG_LEG, ModConfig.get().dur_basic, 0, "long_leg", "long_leg"),
            LONG_LONG_LEG = reg(ModEffects.LONG_LEG, ModConfig.get().dur_long, 0, "long_leg", "long_long_leg"),

            LOVE = reg(ModEffects.LOVE, ModConfig.get().dur_basic, 0, "love", "love"),
            LONG_LOVE = reg(ModEffects.LOVE, ModConfig.get().dur_long, 0, "love", "long_love"),

            MASKING = reg(ModEffects.MASKING, ModConfig.get().dur_instant, 0, "masking", "masking"),

            NO_INTERACTION = reg(ModEffects.NO_INTERACTION, ModConfig.get().dur_basic, 0, "no_interaction", "no_interaction"),
            LONG_NO_INTERACTION = reg(ModEffects.NO_INTERACTION, ModConfig.get().dur_long, 0, "no_interaction", "long_no_interaction"),

            OBLIVION = reg(ModEffects.OBLIVION, ModConfig.get().dur_instant, 0, "oblivion", "oblivion"),

            ORE_SENSE = reg(ModEffects.ORE_SENSE, ModConfig.get().dur_basic, 0, "ore_sense", "ore_sense"),
            LONG_ORE_SENSE = reg(ModEffects.ORE_SENSE, ModConfig.get().dur_long, 0, "ore_sense", "long_ore_sense"),
            STRONG_ORE_SENSE = reg(ModEffects.ORE_SENSE, ModConfig.get().dur_basic, 1, "ore_sense", "strong_ore_sense"),

            PHOTOSYNTHESIS = reg(ModEffects.PHOTOSYNTHESIS, ModConfig.get().dur_basic, 0, "photosynthesis", "photosynthesis"),
            LONG_PHOTOSYNTHESIS = reg(ModEffects.PHOTOSYNTHESIS, ModConfig.get().dur_long, 0, "photosynthesis", "long_photosynthesis"),
            STRONG_PHOTOSYNTHESIS = reg(ModEffects.PHOTOSYNTHESIS, ModConfig.get().dur_basic, 1, "photosynthesis", "strong_photosynthesis"),

            PURIFICATION = reg(ModEffects.PURIFICATION, ModConfig.get().dur_basic, 0, "purification", "purification"),
            LONG_PURIFICATION = reg(ModEffects.PURIFICATION, ModConfig.get().dur_long, 0, "purification", "long_purification"),

            REACTIVATION = reg(ModEffects.REACTIVATION, ModConfig.get().dur_instant, 0, "reactivation", "reactivation"),
            STRONG_REACTIVATION = reg(ModEffects.REACTIVATION, ModConfig.get().dur_instant, 1, "reactivation", "strong_reactivation"),

            RESONANCE = reg(ModEffects.RESONANCE, ModConfig.get().dur_basic, 0, "resonance", "resonance"),
            LONG_RESONANCE = reg(ModEffects.RESONANCE, ModConfig.get().dur_long, 0, "resonance", "long_resonance"),
            STRONG_RESONANCE = reg(ModEffects.RESONANCE, ModConfig.get().dur_basic, 1, "resonance", "strong_resonance"),

            INFINITY = reg(ModEffects.INFINITY, ModConfig.get().dur_instant, 0, "infinity", "infinity"),

            RUST = reg(ModEffects.RUST, ModConfig.get().dur_short, 0, "rust", "rust"),
            LONG_RUST = reg(ModEffects.RUST, ModConfig.get().dur_basic, 0, "rust", "long_rust"),

            SATURATION = reg(ModEffects.SATURATION, ModConfig.get().dur_short, 0, "saturation", "saturation"),
            LONG_SATURATION = reg(ModEffects.SATURATION, ModConfig.get().dur_basic, 0, "saturation", "long_saturation"),
            STRONG_SATURATION = reg(ModEffects.SATURATION, ModConfig.get().dur_short, 1, "saturation", "strong_saturation"),

            SHORT_COOLDOWN = reg(ModEffects.SHORT_COOLDOWN, ModConfig.get().dur_basic, 0, "short_cooldown", "short_cooldown"),
            LONG_SHORT_COOLDOWN = reg(ModEffects.SHORT_COOLDOWN, ModConfig.get().dur_long, 0, "short_cooldown", "long_short_cooldown"),

            STUN = reg(ModEffects.STUN, 20 * 5, 0, "stun", "stun"),
            LONG_STUN = reg(ModEffects.STUN, 20 * 15, 0, "stun", "long_stun"),

            TELEPORTATION = reg(ModEffects.TELEPORTATION, ModConfig.get().dur_instant, 0, "teleportation", "teleportation"),
            STRONG_TELEPORTATION = reg(ModEffects.TELEPORTATION, ModConfig.get().dur_instant, 1, "teleportation", "strong_teleportation"),

            THORNS = reg(ModEffects.THORNS, ModConfig.get().dur_basic, 0, "thorns", "thorns"),
            LONG_THORNS = reg(ModEffects.THORNS, ModConfig.get().dur_long, 0, "thorns", "long_thorns"),
            STRONG_THORNS = reg(ModEffects.THORNS, ModConfig.get().dur_basic, 1, "thorns", "strong_thorns"),

            UNSTABLE = reg(ModEffects.UNSTABLE, ModConfig.get().dur_instant, 0, "unstable", "unstable"),
            STRONG_UNSTABLE = reg(ModEffects.UNSTABLE, ModConfig.get().dur_instant, 1, "unstable", "strong_unstable"),

            VAMPIRISM = reg(ModEffects.VAMPIRISM, ModConfig.get().dur_basic, 0, "vampirism", "vampirism"),
            LONG_VAMPIRISM = reg(ModEffects.VAMPIRISM, ModConfig.get().dur_long, 0, "vampirism", "long_vampirism"),
            STRONG_VAMPIRISM = reg(ModEffects.VAMPIRISM, ModConfig.get().dur_basic, 1, "vampirism", "strong_vampirism"),

            XP_BOOST = reg(ModEffects.XP_BOOST, ModConfig.get().dur_basic, 0, "xp_boost", "xp_boost"),
            LONG_XP_BOOST = reg(ModEffects.XP_BOOST, ModConfig.get().dur_long, 0, "xp_boost", "long_xp_boost"),
            STRONG_XP_BOOST = reg(ModEffects.XP_BOOST, ModConfig.get().dur_basic, 1, "xp_boost", "strong_xp_boost"),

            XP_REDUCTION = reg(ModEffects.XP_REDUCTION, ModConfig.get().dur_basic, 0, "xp_reduction", "xp_reduction"),
            LONG_XP_REDUCTION = reg(ModEffects.XP_REDUCTION, ModConfig.get().dur_long, 0, "xp_reduction", "long_xp_reduction"),
            STRONG_XP_REDUCTION = reg(ModEffects.XP_REDUCTION, ModConfig.get().dur_basic, 1, "xp_reduction", "strong_xp_reduction"),

            XP_LIFE = reg(ModEffects.XP_LIFE, ModConfig.get().dur_basic, 0, "xp_life", "xp_life"),
            LONG_XP_LIFE = reg(ModEffects.XP_LIFE, ModConfig.get().dur_long, 0, "xp_life", "long_xp_life"),

            ZEUS = reg(ModEffects.ZEUS_BENEDICTION, ModConfig.get().dur_basic, 0, "zeus", "zeus"),
            LONG_ZEUS = reg(ModEffects.ZEUS_BENEDICTION, ModConfig.get().dur_long, 0, "zeus", "long_zeus"),

            COLD = reg(ModEffects.COLD, ModConfig.get().dur_basic, 0, "cold", "cold"),
            LONG_COLD = reg(ModEffects.COLD, ModConfig.get().dur_long, 0, "cold", "long_cold"),

            CLUMSINESS = reg(ModEffects.CLUMSINESS, ModConfig.get().dur_basic, 0, "clumsiness", "clumsiness"),
            LONG_CLUMSINESS = reg(ModEffects.CLUMSINESS, ModConfig.get().dur_long, 0, "clumsiness", "long_clumsiness"),

            ASTHMA = reg(ModEffects.ASTHMA, ModConfig.get().dur_basic, 0, "asthma", "asthma"),
            LONG_ASTHMA = reg(ModEffects.ASTHMA, ModConfig.get().dur_long, 0, "asthma", "long_asthma"),

            PARANOIA = reg(ModEffects.PARANOIA, ModConfig.get().dur_basic, 0, "paranoia", "paranoia"),
            LONG_PARANOIA = reg(ModEffects.PARANOIA, ModConfig.get().dur_long, 0, "paranoia", "long_paranoia"),

            MEDUSA = reg(ModEffects.MEDUSA_BENEDICTION, ModConfig.get().dur_basic, 0, "medusa", "medusa"),
            LONG_MEDUSA = reg(ModEffects.MEDUSA_BENEDICTION, ModConfig.get().dur_long, 0, "medusa", "long_medusa"),

            CHRONOS = reg(ModEffects.CHRONOS_BENEDICTION, ModConfig.get().dur_basic, 0, "chronos", "chronos"),
            LONG_CHRONOS = reg(ModEffects.CHRONOS_BENEDICTION, ModConfig.get().dur_long, 0, "chronos", "long_chronos"),

            MIDAS = reg(ModEffects.MIDAS_BENEDICTION, ModConfig.get().dur_basic, 0, "midas", "midas"),
            LONG_MIDAS = reg(ModEffects.MIDAS_BENEDICTION, ModConfig.get().dur_long, 0, "midas", "long_midas"),

            ACTIVE_TELEPORT = reg(ModEffects.ACTIVE_TP, ModConfig.get().dur_basic, 0, "active_tp", "active_tp"),
            LONG_ACTIVE_TELEPORT = reg(ModEffects.ACTIVE_TP, ModConfig.get().dur_long, 0, "active_tp", "long_active_tp"),

            HYDROPHOBIA = reg(ModEffects.HYDROPHOBIA, ModConfig.get().dur_basic, 0, "hydrophobia", "hydrophobia"),
            LONG_HYDROPHOBIA = reg(ModEffects.HYDROPHOBIA, ModConfig.get().dur_long, 0, "hydrophobia", "long_hydrophobia"),
            STRONG_HYDROPHOBIA = reg(ModEffects.HYDROPHOBIA, ModConfig.get().dur_basic, 1, "hydrophobia", "strong_hydrophobia"),

            ZOMBIE_CONTAGION = reg(ModEffects.ZOMBIE_CONTAGION, ModConfig.get().zombie_contagion_duration, 0, "zombie_contagion", "zombie_contagion"),

            MAGNETISM = reg(ModEffects.MAGNETISM, ModConfig.get().dur_basic, 0, "magnetism", "magnetism"),
            LONG_MAGNETISM = reg(ModEffects.MAGNETISM, ModConfig.get().dur_long, 0, "magnetism", "long_magnetism"),
            STRONG_MAGNETISM = reg(ModEffects.MAGNETISM, ModConfig.get().dur_basic, 1, "magnetism", "strong_magnetism"),

            REALITY_CHECK = reg(ModEffects.REALITY_CHECK, ModConfig.get().dur_basic, 0, "reality_check", "reality_check"),
            LONG_REALITY_CHECK = reg(ModEffects.REALITY_CHECK, ModConfig.get().dur_long, 0, "reality_check", "long_reality_check"),

            REJUVENATION = reg(ModEffects.REJUVENATION, ModConfig.get().dur_basic, 0, "rejuvenation", "rejuvenation"),
            LONG_REJUVENATION = reg(ModEffects.REJUVENATION, ModConfig.get().dur_long, 0, "rejuvenation", "long_rejuvenation"),

            SENESCENCE = reg(ModEffects.SENESCENCE, ModConfig.get().dur_short, 0, "senescence", "senescence"),
            LONG_SENESCENCE = reg(ModEffects.SENESCENCE, ModConfig.get().dur_basic, 0, "senescence", "long_senescence"),

            EMPATHY = reg(ModEffects.EMPATHY, ModConfig.get().dur_short, 0, "empathy", "empathy"),
            LONG_EMPATHY = reg(ModEffects.EMPATHY, ModConfig.get().dur_long, 0, "empathy", "long_empathy"),
            STRONG_EMPATHY = reg(ModEffects.EMPATHY, ModConfig.get().dur_short, 1, "empathy", "strong_empathy"),

            BOUNCING = reg(ModEffects.BOUNCING, ModConfig.get().dur_basic, 0, "bouncing", "bouncing"),
            LONG_BOUNCING = reg(ModEffects.BOUNCING, ModConfig.get().dur_long, 0, "bouncing", "long_bouncing"),
            STRONG_BOUNCING = reg(ModEffects.BOUNCING, ModConfig.get().dur_basic, 1, "bouncing", "strong_bouncing"),

            RECALL = reg(ModEffects.RECALL, ModConfig.get().dur_short, 0, "recall", "recall"),
            LONG_RECALL = reg(ModEffects.RECALL, ModConfig.get().dur_basic, 0, "recall", "long_recall"),

            ACTIVATION = reg(ModEffects.ACTIVATION, ModConfig.get().dur_basic, 0, "activation", "activation"),
            LONG_ACTIVATION = reg(ModEffects.ACTIVATION, ModConfig.get().dur_long, 0, "activation", "long_activation"),

            ECHOLOCATION = reg(ModEffects.ECHOLOCATION, ModConfig.get().dur_basic, 0, "echolocation", "echolocation"),
            LONG_ECHOLOCATION = reg(ModEffects.ECHOLOCATION, ModConfig.get().dur_long, 0, "echolocation", "long_echolocation"),

            WARDEN_ECHO = reg(ModEffects.WARDEN_ECHO, ModConfig.get().dur_basic, 0, "warden_echo", "warden_echo"),
            LONG_WARDEN_ECHO = reg(ModEffects.WARDEN_ECHO, ModConfig.get().dur_long, 0, "warden_echo", "long_warden_echo"),

            WEIGHT = reg(ModEffects.WEIGHT, ModConfig.get().dur_basic, 0, "weight", "weight"),
            LONG_WEIGHT = reg(ModEffects.WEIGHT, ModConfig.get().dur_long, 0, "weight", "long_weight"),

            COUNTER_EFFECT = reg(ModEffects.COUNTER_EFFECT, ModConfig.get().dur_basic, 0, "counter_effect", "counter_effect"),
            LONG_COUNTER_EFFECT = reg(ModEffects.COUNTER_EFFECT, ModConfig.get().dur_long, 0, "counter_effect", "long_counter_effect"),
            STRONG_COUNTER_EFFECT = reg(ModEffects.COUNTER_EFFECT, ModConfig.get().dur_basic, 1, "counter_effect", "strong_counter_effect");

    static {
        defineMixes();
        defineVanillaBookMixes();
    }

    /** Recettes ajoutées par le mod, générées en données (voir ModBrewingProvider). */
    public static List<Mix> mixes() {
        return List.copyOf(MIXES);
    }

    /** Recettes vanilla affichées dans le grimoire (non générées : elles existent déjà dans le jeu). */
    public static List<Mix> bookMixes() {
        List<Mix> all = new ArrayList<>(MIXES);
        all.addAll(VANILLA_BOOK_MIXES);
        return all;
    }

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering potions for " + PotionsNRituals.MOD_ID);

        stackTo(Items.POTION, ModConfig.get().max_potion_stack);
        stackTo(Items.SPLASH_POTION, ModConfig.get().max_splash_potion_stack);
        stackTo(Items.LINGERING_POTION, ModConfig.get().max_lingering_potion_stack);
        stackTo(ModItems.ALCHEMICAL_STONE, ModConfig.get().alchemical_stone_stack);
        stackTo(ModItems.BREAKABLE_POTION, ModConfig.get().breakable_potion_stack);

        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
                item -> item == ModItems.BREAKABLE_POTION,
                (builder, _) -> builder.set(DataComponents.POTION_DURATION_SCALE, ModConfig.get().breakable_duration_scale)
        ));

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FOOD_AND_DRINKS).register(output ->
                output.getDisplayStacks().removeIf(stack ->
                stack.getItem() instanceof PotionItem
        ));

        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
                item -> item == Items.LAVA_BUCKET,
                (builder, _) -> builder.set(DataComponents.BREWING_FUEL, new BrewingFuel(
                        new ResolvableInt.Constant(ModConfig.get().blaze_replacer_fuel),
                        new ResolvableFloat.Constant(1.0F)))
        ));
    }

    /** Le jeu refuse une pile de plus de 99. */
    private static void stackTo(Item target, int size) {
        DefaultItemComponentEvents.MODIFY.register(context -> context.modify(
                item -> item == target,
                (builder, _) -> builder.set(DataComponents.MAX_STACK_SIZE, Math.clamp(size, 1, 99))));
    }

    private static void defineVanillaBookMixes() {
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.BLAZE_POWDER, Potions.STRENGTH));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.SUGAR, Potions.SWIFTNESS));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.SPIDER_EYE, Potions.POISON));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.GLISTERING_MELON_SLICE, Potions.HEALING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.GOLDEN_CARROT, Potions.NIGHT_VISION));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.NIGHT_VISION, Items.FERMENTED_SPIDER_EYE, Potions.INVISIBILITY));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.PUFFERFISH, Potions.WATER_BREATHING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.RABBIT_FOOT, Potions.LEAPING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.TURTLE_HELMET, Potions.TURTLE_MASTER));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.PHANTOM_MEMBRANE, Potions.SLOW_FALLING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.WATER, Items.FERMENTED_SPIDER_EYE, Potions.WEAKNESS));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.SWIFTNESS, Items.FERMENTED_SPIDER_EYE, Potions.SLOWNESS));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.HEALING, Items.FERMENTED_SPIDER_EYE, Potions.HARMING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.ICE_BALL, Potions.FREEZING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.SLIME_BLOCK, Potions.OOZING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.STONE, Potions.INFESTED));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.COBWEB, Potions.WEAVING));
        VANILLA_BOOK_MIXES.add(new Mix(Potions.AWKWARD, Items.BREEZE_ROD, Potions.WIND_CHARGED));
    }

    private static void defineMixes() {
            // changement de base, mais moins efficace que de farmer des nether wart
            addMix(Potions.WATER, ModItems.MATERIA_PRIMA, Potions.AWKWARD);

            // potions accessible early
            addMix(Potions.AWKWARD, Items.MAGMA_BLOCK, Potions.FIRE_RESISTANCE);
            addMix(Potions.AWKWARD, Items.GOLDEN_APPLE, Potions.REGENERATION);
            addMix(Potions.AWKWARD, Items.FIREWORK_STAR, Potions.STRENGTH);
            addMix(Potions.AWKWARD, ModItems.POISONOUS_CARROT, Potions.POISON);
            addMix(Potions.AWKWARD, ModItems.POISONOUS_BEETROOT, Potions.POISON);
            addMix(Potions.AWKWARD, Items.POISONOUS_POTATO, Potions.POISON);

            // potion custom
            addMix(Potions.SLOW_FALLING, Items.FEATHER, ModPotions.LEVITATION);
            addMix(Potions.NIGHT_VISION, Items.GLOW_BERRIES, ModPotions.GLOWING);
            addMix(Potions.AWKWARD, Items.SWEET_BERRIES, ModPotions.ALCOHOL);
            addMix(Potions.AWKWARD, Items.INK_SAC, ModPotions.DARKNESS);
            addMix(Potions.AWKWARD, Items.BAMBOO, ModPotions.LONG_LEG);
            addMix(Potions.AWKWARD, Items.POPPY, ModPotions.LOVE);
            addMix(Potions.AWKWARD, Items.LILY_PAD, ModPotions.LIQUID_WALKER);
            addMix(Potions.NIGHT_VISION, Items.IRON_ORE, ModPotions.ORE_SENSE);
            addMix(Potions.AWKWARD, Items.ECHO_SHARD, ModPotions.RESONANCE);
            addMix(ModPotions.SHORT_COOLDOWN, Items.SUNFLOWER, ModPotions.REACTIVATION);
            addMix(Potions.AWKWARD, Items.MILK_BUCKET, ModPotions.PURIFICATION);
            addMix(Potions.TURTLE_MASTER, Items.OBSIDIAN, ModPotions.PETRIFICATION);
            addMix(Potions.POISON, Items.ROTTEN_FLESH, ModPotions.ACID);
            addMix(Potions.FIRE_RESISTANCE, Items.FERMENTED_SPIDER_EYE, ModPotions.IGNITION);
            addMix(Potions.AWKWARD, Items.ENDER_PEARL, ModPotions.TELEPORTATION);
            addMix(Potions.AWKWARD, Items.CACTUS, ModPotions.THORNS);
            addMix(Potions.AWKWARD, ModItems.ZOMBIE_BRAIN, ModPotions.BRAINWASHING);
            addMix(Potions.AWKWARD, Items.SNOWBALL, ModPotions.COLD);
            addMix(Potions.AWKWARD, ModItems.MERCURY_BALL, ModPotions.ALCHEMIST);
            addMix(ModPotions.RESURRECTION, Items.WITHER_ROSE, ModPotions.DEATH);
            addMix(Potions.AWKWARD, Items.BEETROOT, ModPotions.SATURATION);
            addMix(Potions.STRONG_HEALING, Items.GOLDEN_APPLE, ModPotions.DOUBLE_HEALTH);
            addMix(Potions.AWKWARD, Items.TOTEM_OF_UNDYING, ModPotions.RESURRECTION);
            addMix(Potions.AWKWARD, ModItems.CLAW, ModPotions.HASTE);
            addMix(ModPotions.HASTE, Items.FERMENTED_SPIDER_EYE, ModPotions.MINING_FATIGUE);
            addMix(Potions.AWKWARD, Items.SUNFLOWER, ModPotions.SHORT_COOLDOWN);
            addMix(ModPotions.SHORT_COOLDOWN, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_COOLDOWN);
            addMix(Potions.INVISIBILITY, Items.FERMENTED_SPIDER_EYE, ModPotions.MASKING);
            addMix(Potions.AWKWARD, ModItems.BLOOD_BAG, ModPotions.VAMPIRISM);
            addMix(Potions.AWKWARD, Items.TORCHFLOWER, ModPotions.BERSERK);
            addMix(Potions.AWKWARD, Items.BONE_MEAL, ModPotions.GIANT);
            addMix(ModPotions.GIANT, Items.FERMENTED_SPIDER_EYE, ModPotions.DWARF);
            addMix(Potions.AWKWARD, Items.LEAF_LITTER, ModPotions.PHOTOSYNTHESIS);
            addMix(Potions.AWKWARD, Items.PITCHER_PLANT, ModPotions.OBLIVION);
            addMix(Potions.AWKWARD, Items.GHAST_TEAR, ModPotions.GHOST_WALK);
            addMix(Potions.AWKWARD, ModItems.CHARGED_COPPER, ModPotions.STUN);
            addMix(Potions.AWKWARD, ModItems.OXYDATION, ModPotions.RUST);
            addMix(Potions.AWKWARD, Items.RESIN_CLUMP, ModPotions.ADHESION);
            addMix(ModPotions.BRAINWASHING, Items.RABBIT_FOOT, ModPotions.NO_INTERACTION);
            addMix(Potions.AWKWARD, Items.LAPIS_LAZULI, ModPotions.XP_BOOST);
            addMix(ModPotions.XP_BOOST, Items.FERMENTED_SPIDER_EYE, ModPotions.XP_REDUCTION);
            addMix(ModPotions.XP_BOOST, Items.GLISTERING_MELON_SLICE, ModPotions.XP_LIFE);
            addMix(ModPotions.TELEPORTATION, ModItems.SULFUR_BALL, ModPotions.ACTIVE_TELEPORT);
            addMix(Potions.WATER_BREATHING, Items.FERMENTED_SPIDER_EYE, ModPotions.HYDROPHOBIA);
            addMix(Potions.AWKWARD, Items.ROTTEN_FLESH, ModPotions.ZOMBIE_CONTAGION);
            addMix(Potions.AWKWARD, Items.IRON_INGOT, ModPotions.MAGNETISM);
            addMix(ModPotions.STRONG_PETRIFICATION, ModItems.MATERIA_PRIMA, ModPotions.MEDUSA);
            addMix(ModPotions.ALCHEMIST, ModItems.MATERIA_PRIMA, ModPotions.MIDAS);
            addMix(ModPotions.STUN, ModItems.MATERIA_PRIMA, ModPotions.ZEUS);
            addMix(Potions.AWKWARD, Items.CREEPER_HEAD, ModPotions.PARANOIA);
            addMix(Potions.AWKWARD, Items.ANVIL, ModPotions.REALITY_CHECK);
            addMix(ModPotions.ALCOHOL, Items.FERMENTED_SPIDER_EYE, ModPotions.CLUMSINESS);
            addMix(Potions.AWKWARD, ModItems.ZOMBIE_LUNG, ModPotions.ASTHMA);
            addMix(ModPotions.THORNS, Items.FERMENTED_SPIDER_EYE, ModPotions.EMPATHY);
            addMix(Potions.AWKWARD, Items.GOLDEN_DANDELION, ModPotions.REJUVENATION);
            addMix(ModPotions.REJUVENATION, Items.FERMENTED_SPIDER_EYE, ModPotions.SENESCENCE);

            addMix(Potions.AWKWARD, Items.SLIME_BALL, ModPotions.BOUNCING);
            addMix(ModPotions.TELEPORTATION, Items.CLOCK, ModPotions.RECALL);
            addMix(ModPotions.RECALL, ModItems.MATERIA_PRIMA, ModPotions.CHRONOS);
            addMix(Potions.AWKWARD, Items.REDSTONE_BLOCK, ModPotions.ACTIVATION);
            addMix(Potions.AWKWARD, ModItems.BAT_WING, ModPotions.ECHOLOCATION);
            addMix(Potions.SLOW_FALLING, Items.FERMENTED_SPIDER_EYE, ModPotions.WEIGHT);
            addMix(ModPotions.PURIFICATION, Items.HONEYCOMB, ModPotions.COUNTER_EFFECT);

            // version longue
            addLong(ModPotions.REJUVENATION, ModPotions.LONG_REJUVENATION);
            addLong(ModPotions.SENESCENCE, ModPotions.LONG_SENESCENCE);
            addMix(ModPotions.LONG_REJUVENATION, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_SENESCENCE);
            addLong(ModPotions.LEVITATION, ModPotions.LONG_LEVITATION);
            addLong(ModPotions.GLOWING, ModPotions.LONG_GLOWING);
            addLong(ModPotions.ALCOHOL, ModPotions.LONG_ALCOHOL);
            addLong(ModPotions.DARKNESS, ModPotions.LONG_DARKNESS);
            addLong(ModPotions.LONG_LEG, ModPotions.LONG_LONG_LEG);
            addLong(ModPotions.LOVE, ModPotions.LONG_LOVE);
            addLong(ModPotions.LIQUID_WALKER, ModPotions.LONG_LIQUID_WALKER);
            addLong(ModPotions.ORE_SENSE, ModPotions.LONG_ORE_SENSE);
            addLong(ModPotions.RESONANCE, ModPotions.LONG_RESONANCE);
            addLong(ModPotions.PURIFICATION, ModPotions.LONG_PURIFICATION);
            addLong(ModPotions.PETRIFICATION, ModPotions.LONG_PETRIFICATION);
            addLong(ModPotions.ACID, ModPotions.LONG_ACID);
            addLong(ModPotions.IGNITION, ModPotions.LONG_IGNITION);
            addLong(ModPotions.THORNS, ModPotions.LONG_THORNS);
            addLong(ModPotions.BRAINWASHING, ModPotions.LONG_BRAINWASHING);
            addLong(ModPotions.COLD, ModPotions.LONG_COLD);
            addLong(ModPotions.SATURATION, ModPotions.LONG_SATURATION);
            addLong(ModPotions.HASTE, ModPotions.LONG_HASTE);
            addLong(ModPotions.MINING_FATIGUE, ModPotions.LONG_MINING_FATIGUE);
            addMix(ModPotions.LONG_HASTE, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_MINING_FATIGUE);
            addLong(ModPotions.SHORT_COOLDOWN, ModPotions.LONG_SHORT_COOLDOWN);
            addLong(ModPotions.LONG_COOLDOWN, ModPotions.LONG_LONG_COOLDOWN);
            addMix(ModPotions.LONG_SHORT_COOLDOWN, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_LONG_COOLDOWN);
            addLong(ModPotions.VAMPIRISM, ModPotions.LONG_VAMPIRISM);
            addLong(ModPotions.STUN, ModPotions.LONG_STUN);
            addLong(ModPotions.NO_INTERACTION, ModPotions.LONG_NO_INTERACTION);
            addLong(ModPotions.BERSERK, ModPotions.LONG_BERSERK);
            addLong(ModPotions.GHOST_WALK, ModPotions.LONG_GHOST_WALK);
            addLong(ModPotions.GIANT, ModPotions.LONG_GIANT);
            addLong(ModPotions.DWARF, ModPotions.LONG_DWARF);
            addLong(ModPotions.PHOTOSYNTHESIS, ModPotions.LONG_PHOTOSYNTHESIS);
            addLong(ModPotions.ADHESION, ModPotions.LONG_ADHESION);
            addLong(ModPotions.RUST, ModPotions.LONG_RUST);
            addLong(ModPotions.XP_BOOST, ModPotions.LONG_XP_BOOST);
            addLong(ModPotions.XP_REDUCTION, ModPotions.LONG_XP_REDUCTION);
            addMix(ModPotions.LONG_XP_BOOST, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_XP_REDUCTION);
            addLong(ModPotions.XP_LIFE, ModPotions.LONG_XP_LIFE);
            addLong(ModPotions.ZEUS, ModPotions.LONG_ZEUS);
            addLong(ModPotions.ASTHMA, ModPotions.LONG_ASTHMA);
            addLong(ModPotions.PARANOIA, ModPotions.LONG_PARANOIA);
            addLong(ModPotions.CLUMSINESS, ModPotions.LONG_CLUMSINESS);
            addLong(ModPotions.MEDUSA, ModPotions.LONG_MEDUSA);
            addLong(ModPotions.ACTIVE_TELEPORT, ModPotions.LONG_ACTIVE_TELEPORT);
            addLong(ModPotions.HYDROPHOBIA, ModPotions.LONG_HYDROPHOBIA);
            addLong(ModPotions.MAGNETISM, ModPotions.LONG_MAGNETISM);
            addLong(ModPotions.MIDAS, ModPotions.LONG_MIDAS);
            addLong(ModPotions.REALITY_CHECK, ModPotions.LONG_REALITY_CHECK);
            addLong(ModPotions.EMPATHY, ModPotions.LONG_EMPATHY);
            addMix(ModPotions.LONG_THORNS, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_EMPATHY);

            addLong(ModPotions.BOUNCING, ModPotions.LONG_BOUNCING);
            addLong(ModPotions.RECALL, ModPotions.LONG_RECALL);
            addLong(ModPotions.CHRONOS, ModPotions.LONG_CHRONOS);
            addLong(ModPotions.ACTIVATION, ModPotions.LONG_ACTIVATION);
            addLong(ModPotions.ECHOLOCATION, ModPotions.LONG_ECHOLOCATION);
            addLong(ModPotions.WARDEN_ECHO, ModPotions.LONG_WARDEN_ECHO);
            addLong(ModPotions.WEIGHT, ModPotions.LONG_WEIGHT);
            addMix(Potions.LONG_SLOW_FALLING, Items.FERMENTED_SPIDER_EYE, ModPotions.LONG_WEIGHT);
            addLong(ModPotions.COUNTER_EFFECT, ModPotions.LONG_COUNTER_EFFECT);

            // version strong
            addStrong(ModPotions.ALCOHOL, ModPotions.STRONG_ALCOHOL);
            addStrong(ModPotions.ORE_SENSE, ModPotions.STRONG_ORE_SENSE);
            addStrong(ModPotions.RESONANCE, ModPotions.STRONG_RESONANCE);
            addStrong(ModPotions.REACTIVATION, ModPotions.STRONG_REACTIVATION);
            addStrong(ModPotions.ACID, ModPotions.STRONG_ACID);
            addStrong(ModPotions.THORNS, ModPotions.STRONG_THORNS);
            addStrong(ModPotions.SATURATION, ModPotions.STRONG_SATURATION);
            addStrong(ModPotions.DOUBLE_HEALTH, ModPotions.STRONG_DOUBLE_HEALTH);
            addStrong(ModPotions.MINING_FATIGUE, ModPotions.STRONG_MINING_FATIGUE);
            addStrong(ModPotions.UNSTABLE, ModPotions.STRONG_UNSTABLE);
            addStrong(ModPotions.VAMPIRISM, ModPotions.STRONG_VAMPIRISM);
            addStrong(ModPotions.BERSERK, ModPotions.STRONG_BERSERK);
            addStrong(ModPotions.TELEPORTATION, ModPotions.STRONG_TELEPORTATION);
            addStrong(ModPotions.GIANT, ModPotions.STRONG_GIANT);
            addStrong(ModPotions.DWARF, ModPotions.STRONG_DWARF);
            addStrong(ModPotions.PHOTOSYNTHESIS, ModPotions.STRONG_PHOTOSYNTHESIS);
            addStrong(ModPotions.LIQUID_WALKER, ModPotions.STRONG_LIQUID_WALKER);
            addStrong(ModPotions.PETRIFICATION, ModPotions.STRONG_PETRIFICATION);
            addStrong(ModPotions.HASTE, ModPotions.STRONG_HASTE);
            addStrong(ModPotions.XP_BOOST, ModPotions.STRONG_XP_BOOST);
            addStrong(ModPotions.XP_REDUCTION, ModPotions.STRONG_XP_REDUCTION);
            addStrong(ModPotions.HYDROPHOBIA, ModPotions.STRONG_HYDROPHOBIA);
            addStrong(ModPotions.MAGNETISM, ModPotions.STRONG_MAGNETISM);
            addStrong(ModPotions.EMPATHY, ModPotions.STRONG_EMPATHY);
            addMix(ModPotions.STRONG_THORNS, Items.FERMENTED_SPIDER_EYE, ModPotions.STRONG_EMPATHY);
            addStrong(ModPotions.BOUNCING, ModPotions.STRONG_BOUNCING);
            // La version forte est un effet à part : elle ajoute l'attaque sonique.
            addStrong(ModPotions.ECHOLOCATION, ModPotions.WARDEN_ECHO);
            addStrong(ModPotions.LONG_ECHOLOCATION, ModPotions.LONG_WARDEN_ECHO);
            addStrong(ModPotions.COUNTER_EFFECT, ModPotions.STRONG_COUNTER_EFFECT);

    }

    private static void addMix(Holder<Potion> input, Item ingredient, Holder<Potion> output) {
        MIXES.add(new Mix(input, ingredient, output));
    }

    private static void addLong(Holder<Potion> input, Holder<Potion> output) {
        addMix(input, Items.REDSTONE, output);
    }

    private static void addStrong(Holder<Potion> input, Holder<Potion> output) {
        addMix(input, Items.GLOWSTONE_DUST, output);
    }

    private static Holder<Potion> reg(Holder<MobEffect> effect,
                                      int duration,
                                      int amplifier,
                                      String name,
                                      String id) {
        return Registry.registerForHolder(
                BuiltInRegistries.POTION,
                ModUtils.id(id),
                new Potion(name, new MobEffectInstance(effect, duration, amplifier))
        );
    }
}
