package com.matibi.potionsnrituals.config;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.Setting.Choice;
import com.matibi.potionsnrituals.config.Setting.Unit;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Table des matières de l'écran de configuration : chaque réglage y est déclaré une seule fois, et chaque effet du mod a sa page.
 * Pour ajouter un réglage : un champ dans {@link ModConfig}, une ligne ici, un texte dans ModConfigLanguageHelper.
 */
public final class ConfigCatalog {

    private static final String KEY = "config." + PotionsNRituals.MOD_ID + ".";

    /**
     * Image d'une page ou d'un chapitre : un effet, ou l'image d'un objet. Pas d'ItemStack : sur l'écran titre, avant le
     * chargement d'un monde, les objets n'ont pas encore leurs composants. {@code liquid} : fiole à remplir de couleur.
     */
    public record Icon(@Nullable Holder<MobEffect> effect, @Nullable Identifier texture, boolean liquid) {
        public static Icon of(Holder<MobEffect> effect) {
            return new Icon(effect, null, false);
        }

        public static Icon of(ItemLike item) {
            boolean liquid = item == Items.POTION || item == Items.SPLASH_POTION || item == ModItems.BREAKABLE_POTION;
            Identifier id = item instanceof Block block
                    ? BuiltInRegistries.BLOCK.getKey(block).withPrefix("textures/block/")
                    : BuiltInRegistries.ITEM.getKey(item.asItem()).withPrefix("textures/item/");
            return new Icon(null, id.withSuffix(".png"), liquid);
        }
    }

    /** {@code theme} range les effets ; {@code summary} : la page ne fait que rassembler des réglages qui ont déjà la leur. */
    public record Page(String id, Component title, Icon icon, @Nullable String theme, boolean summary, List<Setting> settings) {
        public Component description() {
            return Component.translatable(KEY + "page." + id + ".desc");
        }
    }

    public record Chapter(String id, int color, Icon icon, List<Page> pages) {
        public Component title() {
            return Component.translatable(KEY + "chapter." + id);
        }
    }

    /** Un réglage et la page où il se trouve d'abord. */
    public record Home(Chapter chapter, Page page) {}

    /** Rayon de la pierre d'un effet : ces deux réglages se rangent d'eux-mêmes sur sa page. */
    public static final String STONE_REACH = "_stone_reach", STONE_REACH_PER_LEVEL = "_stone_reach_per_level";

    private static final Map<String, Setting> SETTINGS = new LinkedHashMap<>();

    public static final List<String> THEMES = List.of("combat", "body", "magic", "mind", "power");
    public static final List<Chapter> CHAPTERS = List.of(potions(), items(), effects(), aging(), miasma(), display(), banned());

    private static final Map<Setting, Home> HOMES = new LinkedHashMap<>();
    static {
        for (Chapter chapter : CHAPTERS)
            for (Page page : chapter.pages())
                if (!page.summary())
                    page.settings().forEach(setting -> HOMES.putIfAbsent(setting, new Home(chapter, page)));
        // Une page qui rassemble a quand même la durée de sa propre potion.
        for (Chapter chapter : CHAPTERS)
            for (Page page : chapter.pages())
                page.settings().forEach(setting -> HOMES.putIfAbsent(setting, new Home(chapter, page)));
    }

    private ConfigCatalog() {}

    /** Tous les réglages, dans l'ordre du livre. */
    public static Map<Setting, Home> homes() {
        return HOMES;
    }

    public static Component themeTitle(String theme) {
        return Component.translatable(KEY + "theme." + theme);
    }

    // ── Potions ─────────────────────────────────────────────────────────────────────────

    private static Chapter potions() {
        return new Chapter("potions", 0xFF5555FF, Icon.of(ModItems.BREAKABLE_POTION), List.of(
                page("discovery", ModItems.ALBEDO_GUIDE, toggle("discover_potions")),
                page("durations", Items.POTION,
                        time("dur_instant", 5).from(1).restart(), time("dur_very_short", 60).from(1).restart(),
                        time("dur_short", 180).from(1).restart(), time("dur_basic", 900).from(1).restart(),
                        time("dur_long", 1800).from(1).restart(), time("dur_inf", 3600).from(-1).restart()),
                page("durations.other", ModItems.MATERIA_PRIMA, lengths(ConfigCatalog::hasNoPage).toArray(Setting[]::new)),
                page("thrown", Items.SPLASH_POTION,
                        time("splash_potion_cooldown", 30), time("splash_potion_short_cooldown", 30), time("splash_potion_long_cooldown", 30),
                        time("lingering_potion_cooldown", 30), time("lingering_potion_short_cooldown", 30), time("lingering_potion_long_cooldown", 30)),
                page("breakable", ModItems.BREAKABLE_POTION,
                        time("breakable_potion_cooldown", 180), time("breakable_potion_short_cooldown", 180), time("breakable_potion_long_cooldown", 180),
                        hearts("breakable_min_damage", 20), share("breakable_duration_scale").restart(),
                        stack("breakable_potion_stack"), list("breakable_blocked_effects").of(Choice.EFFECT)),
                page("elixirs", Icon.of(ModEffects.PERM_HEALTH),
                        hearts("perm_heal", 20), number("perm_speed", 0.1), hearts("perm_strength", 10)),
                page("brewing", ModItems.MATERIA_PRIMA,
                        stack("max_potion_stack"), stack("max_splash_potion_stack"), stack("max_lingering_potion_stack"), stack("alchemical_stone_stack"),
                        number("blaze_replacer_fuel", 40).from(1).restart(),
                        number("max_diff", 5), time("unstable_cauldron_fuse", 30), number("default_hit", 64).from(1), number("instant_hit", 64).from(1),
                        list("arrows_per_level"), list("stones_per_level"))
        ));
    }

    // ── Objets ──────────────────────────────────────────────────────────────────────────

    private static Chapter items() {
        return new Chapter("items", 0xFFFFAA00, Icon.of(ModItems.GAUNTLET), List.of(
                page("syringe", ModItems.SYRINGE,
                        hearts("syringe_damage", 20), time("syringe_max_transfer_duration_ticks", 120),
                        number("syringe_durability", 200).from(1).restart(), number("syringe_durability_loss", 20)),
                page("gauntlet", ModItems.GAUNTLET,
                        time("gauntlet_cooldown", 60), number("gauntlet_durability", 512).from(1).restart(), list("gauntlet_effect_wear")),
                page("quill", ModItems.PHOENIX_QUILL,
                        levels("xp_command_price", 200), list("quill_forbidden_commands"), list("quill_forbidden_words")),
                page("bag", ModItems.ALCHEMICAL_BAG,
                        blocks("pocket_dimension_width", 16).from(1), blocks("pocket_dimension_length", 16).from(1),
                        blocks("pocket_dimension_height", 16).from(1)),
                page("nether", ModItems.NETHER_SEAL_BREAKER, toggle("nether_open")),
                page("rituals", ModBlocks.UNLIT_LANTERN.asItem(),
                        blocks("ritual_flame_reach", 16), blocks("ritual_flame_below", 16), blocks("ritual_flame_above", 16)),
                page("lightning", ModItems.CHARGED_COPPER,
                        time("lightning_attractor_min_threshold", 120), time("lightning_attractor_max_threshold", 120))
        ));
    }

    // ── Effets ──────────────────────────────────────────────────────────────────────────

    private static Chapter effects() {
        List<Page> pages = new ArrayList<>(List.of(
                // Combat
                effect("combat", ModEffects.VAMPIRISM, gain("vampirism_heal", 1), gain("vampirism_heal_per_level", 1)),
                effect("combat", ModEffects.EMPATHY, gain("empathy_dmg", 1), gain("empathy_dmg_per_level", 1)),
                effect("combat", ModEffects.THORNS, gain("base_thorns", 1), gain("thorns_per_level", 1),
                        hearts("thorns_stone_damage", 20), hearts("thorns_stone_damage_per_level", 20), time("thorns_stone_duration", 60).from(1)),
                effect("combat", ModEffects.DEATH,
                        share("boss_death_damage"), share("boss_death_backlash"), share("undead_death_heal"), share("undead_death_backlash")),
                effect("combat", ModEffects.AFTERMATH, share("health_required_after_aftermath")),
                effect("combat", ModEffects.BERSERK,
                        gain("berserk_damage", 4), gain("berserk_attack_speed", 4), gain("berserk_mining", 4), gain("berserk_speed", 2),
                        gain("berserk_jump", 2), time("berserk_aftermath_duration", 60)),
                effect("combat", ModEffects.UNSTABLE,
                        share("unstable_explosion_chance"), share("unstable_explosion_chance_per_level"),
                        number("unstable_explosion_power", 10), number("unstable_explosion_power_per_level", 5),
                        seconds("unstable_effect_seconds", 60), seconds("unstable_effect_seconds_per_level", 60),
                        number("unstable_stone_power", 10), number("unstable_stone_power_per_level", 5), time("unstable_stone_fuse", 30).from(1)),
                effect("combat", ModEffects.RUST, gain("rust_damage", 0.05), number("rust_min_damage", 20)),
                effect("combat", ModEffects.ACID),
                effect("combat", MobEffects.FREEZING),
                effect("combat", ModEffects.DOUBLE_HEALTH, gain("double_health_bonus", 4)),
                effect("combat", ModEffects.STUN, share("stun_loss")),
                effect("combat", ModEffects.NO_INTERACTION, time("no_interaction_stone_duration", 600).from(1)),
                effect("combat", ModEffects.PETRIFICATION),
                // Corps
                effect("body", ModEffects.GIANT,
                        gain("giant_size", 4), gain("giant_reach", 4), gain("giant_damage", 4), gain("giant_speed", 4), gain("giant_jump", 4),
                        gain("giant_step", 4), share("giant_attack_speed_loss"), share("giant_attack_speed_min")),
                effect("body", ModEffects.DWARF,
                        share("dwarf_size_loss"), share("dwarf_reach_loss"), share("dwarf_damage_loss"), share("dwarf_speed_loss"),
                        share("dwarf_jump_loss"), share("dwarf_step_loss"), gain("dwarf_attack_speed", 4)),
                effect("body", ModEffects.LONG_LEG, blocks("long_leg_step", 3), gain("long_leg_speed", 2)),
                effect("body", ModEffects.WEIGHT, number("weight_water_gravity", 0.2)),
                effect("body", ModEffects.BOUNCING, share("bouncing_restitution")),
                effect("body", ModEffects.ADHESION,
                        number("base_climb", 1), number("climb_per_level", 0.5), share("horizontal_damping")),
                effect("body", ModEffects.LIQUID_WALKER, levels("liquid_walker_lava_level", 5).from(1)),
                effect("body", ModEffects.SATURATION, number("base_saturation", 0.1), number("saturation_per_level", 0.1)),
                effect("body", ModEffects.PHOTOSYNTHESIS,
                        number("photosynthesis_food", 10), number("photosynthesis_base_saturation", 2), number("photosynthesis_saturation_per_level", 1),
                        number("growth_max_tries", 32), number("growth_max_tries_per_level", 32)),
                effect("body", MobEffects.LEVITATION, blocks("levitation_lift_height", 8).from(1)),
                effect("body", MobEffects.GLOWING),
                effect("body", ModEffects.PREGNANT, time("pregnancy_duration", 7200).from(20), blocks("max_distance_pregnancy", 32)),
                effect("body", ModEffects.COLD, seconds("min_cough_time", 60), seconds("max_cough_time", 60)),
                effect("body", ModEffects.ASTHMA,
                        number("asthma_air_loss", 30), number("asthma_running_air_loss", 30), hearts("asthma_damage", 20)),
                effect("body", ModEffects.ZOMBIE_CONTAGION, time("zombie_contagion_duration", 3600).from(20).restart()),
                effect("body", ModEffects.HYDROPHOBIA,
                        hearts("hydrophobia_damage", 20), hearts("hydrophobia_damage_per_level", 20),
                        hearts("hydrophobia_potion_damage", 20), hearts("hydrophobia_potion_damage_per_level", 20)),
                effect("body", ModEffects.SENESCENCE,
                        age("senescence_age_per_second", 5000), age("senescence_age_per_level", 5000)),
                effect("body", ModEffects.REJUVENATION,
                        age("rejuvenation_age_per_second", 5000), age("rejuvenation_age_per_level", 5000), time("rejuvenation_cure_duration", 300).from(1)),
                effect("body", ModEffects.AGELESS),
                effect("body", ModEffects.PERM_HEALTH, known("perm_heal")),
                effect("body", ModEffects.PERM_SPEED, known("perm_speed")),
                effect("body", ModEffects.PERM_STRENGTH, known("perm_strength")),
                // Magie
                effect("magic", ModEffects.RESURRECTION, levels("max_resurrection", 20).from(1)),
                effect("magic", ModEffects.INFINITY, hearts("max_health_lost_per_effect", 20)),
                effect("magic", ModEffects.REACTIVATION,
                        factor("reactivation_duration", 10).from(1), factor("reactivation_duration_per_level", 10),
                        time("reactivation_max_duration", 7200)),
                effect("magic", ModEffects.RESONANCE, blocks("resonance_radius", 32), blocks("resonance_radius_per_level", 16)),
                effect("magic", ModEffects.PURIFICATION, percent("miasma_purification_reduction"), percent("miasma_purification_threshold")),
                effect("magic", ModEffects.COUNTER_EFFECT, list("counter_effect_exceptions").of(Choice.EFFECT)),
                effect("magic", ModEffects.MASKING, list("masking_exceptions").of(Choice.EFFECT), time("masking_passage_duration", 60).from(1)),
                effect("magic", ModEffects.RECALL),
                effect("magic", ModEffects.TELEPORTATION,
                        blocks("teleportation_min_distance", 64), blocks("teleportation_max_distance", 64), number("tp_max_try", 200).from(1)),
                effect("magic", ModEffects.ALCHEMIST, number("alchemist_max_items", 64)),
                effect("magic", ModEffects.MIDAS_BENEDICTION, time("midas_interval", 30).from(1)),
                effect("magic", ModEffects.GHOST_WALK, number("ghost_y_movement", 1), share("ghost_movement_absorber")),
                // Esprit
                effect("mind", ModEffects.ORE_SENSE,
                        blocks("ore_scan_range", 24), blocks("ore_scan_range_per_level", 12), time("ore_scan_interval", 5).from(1),
                        list("ore_blocks").of(Choice.BLOCK)),
                effect("mind", ModEffects.ECHOLOCATION,
                        blocks("echolocation_range", 96), blocks("echolocation_range_per_level", 32),
                        time("echolocation_interval", 30).from(1), time("echolocation_reveal_duration", 30)),
                effect("mind", ModEffects.PARANOIA, share("paranoia_chance"), blocks("paranoia_distance", 16)),
                effect("mind", ModEffects.BRAINWASHING, blocks("brainwashing_range", 64), factor("brainwashing_price_multiplier", 16).from(1)),
                effect("mind", ModEffects.OBLIVION, share("inventory_forgotten")),
                effect("mind", ModEffects.REALITY_CHECK, share("reality_check_max_slowdown")),
                effect("mind", ModEffects.MAGNETISM,
                        blocks("magnetism_range", 32), blocks("magnetism_range_per_level", 16), number("magnetism_pull_strength", 1),
                        blocks("magnetism_stone_range", 32), blocks("magnetism_stone_range_per_level", 16), time("magnetism_stone_duration", 600).from(1)),
                effect("mind", ModEffects.ACTIVATION, number("activation_signal", 15).from(1).strict(), time("activation_stone_duration", 300).from(1)),
                effect("mind", ModEffects.XP_BOOST, factor("xp_boost_multiplier", 10), factor("xp_boost_multiplier_per_level", 10), number("xp_boost_stone_multiplier", 20).from(1)),
                effect("mind", ModEffects.XP_REDUCTION, factor("xp_reduction_divisor", 10).from(1), factor("xp_reduction_divisor_per_level", 10), number("xp_reduction_stone_divisor", 20).from(1), number("xp_reduction_stone_items", 8).from(1)),
                effect("mind", ModEffects.XP_LIFE, hearts("xp_life_health_per_level", 20).from(0.5),
                        number("xp_bottle_points", 5000).from(1), share("sculk_echo_shard_chance")),
                effect("mind", ModEffects.CLUMSINESS, percent("drop_percentage"), time("clumsiness_stone_duration", 600).from(1)),
                // Pouvoirs
                effect("power", ModEffects.IGNITION, number("fireball_speed", 5),
                        time("fireball_cooldown", 60), time("fireball_short_cooldown", 60), time("fireball_long_cooldown", 60)),
                effect("power", ModEffects.MEDUSA_BENEDICTION, blocks("medusa_range", 64), blocks("medusa_range_per_level", 32),
                        time("medusa_cooldown", 60), time("medusa_short_cooldown", 60), time("medusa_long_cooldown", 60)),
                effect("power", ModEffects.CHRONOS_BENEDICTION, blocks("chronos_range", 32), blocks("chronos_range_per_level", 8), time("chronos_duration", 60).from(1),
                        time("chronos_cooldown", 300), time("chronos_short_cooldown", 300), time("chronos_long_cooldown", 300)),
                effect("power", ModEffects.ACTIVE_TP, blocks("active_teleport_range", 256), blocks("active_teleport_range_per_level", 64),
                        time("active_teleport_cooldown", 60), time("active_teleport_short_cooldown", 60), time("active_teleport_long_cooldown", 60)),
                effect("power", ModEffects.ZEUS_BENEDICTION, blocks("zeus_range", 256), blocks("zeus_range_per_level", 64),
                        time("zeus_cooldown", 60), time("zeus_short_cooldown", 60), time("zeus_long_cooldown", 60), time("zeus_stone_delay", 30).from(1)),
                effect("power", ModEffects.WARDEN_ECHO,
                        blocks("warden_echo_detection_range", 96), blocks("warden_echo_detection_range_per_level", 32),
                        hearts("warden_echo_damage", 60), blocks("warden_echo_attack_range", 96), blocks("warden_echo_attack_range_per_level", 32),
                        time("warden_echo_cooldown", 60), time("warden_echo_short_cooldown", 60), time("warden_echo_long_cooldown", 60)),
                effect("power", ModEffects.LOVE, blocks("love_follow_range", 64), number("love_follow_speed", 4))
        ));
        pages.add(gathering("magic", ModEffects.SHORT_COOLDOWN, name -> name.endsWith("_short_cooldown"), time("short_cooldown_stone_duration", 600).from(1)));
        pages.add(gathering("magic", ModEffects.LONG_COOLDOWN, name -> name.endsWith("_long_cooldown"), time("long_cooldown_stone_duration", 600).from(1)));

        table("vampirism_heal", "vampirism_heal_per_level");
        table("empathy_dmg", "empathy_dmg_per_level");
        table("base_thorns", "thorns_per_level");
        table("thorns_stone_damage", "thorns_stone_damage_per_level");
        table("unstable_explosion_chance", "unstable_explosion_chance_per_level");
        table("unstable_explosion_power", "unstable_explosion_power_per_level");
        table("unstable_stone_power", "unstable_stone_power_per_level");
        table("unstable_effect_seconds", "unstable_effect_seconds_per_level");
        table("growth_max_tries", "growth_max_tries_per_level");
        table("base_climb", "climb_per_level");
        table("base_saturation", "saturation_per_level");
        table("photosynthesis_base_saturation", "photosynthesis_saturation_per_level");
        table("hydrophobia_damage", "hydrophobia_damage_per_level");
        table("hydrophobia_potion_damage", "hydrophobia_potion_damage_per_level");
        table("senescence_age_per_second", "senescence_age_per_level");
        table("rejuvenation_age_per_second", "rejuvenation_age_per_level");
        table("reactivation_duration", "reactivation_duration_per_level");
        table("resonance_radius", "resonance_radius_per_level");
        table("ore_scan_range", "ore_scan_range_per_level");
        table("echolocation_range", "echolocation_range_per_level");
        table("warden_echo_detection_range", "warden_echo_detection_range_per_level");
        table("warden_echo_attack_range", "warden_echo_attack_range_per_level");
        table("magnetism_range", "magnetism_range_per_level");
        table("magnetism_stone_range", "magnetism_stone_range_per_level");
        table("xp_boost_multiplier", "xp_boost_multiplier_per_level");
        table("xp_reduction_divisor", "xp_reduction_divisor_per_level");
        table("medusa_range", "medusa_range_per_level");
        table("chronos_range", "chronos_range_per_level");
        table("active_teleport_range", "active_teleport_range_per_level");
        table("zeus_range", "zeus_range_per_level");
        return new Chapter("effects", 0xFFAA00AA, Icon.of(ModEffects.VAMPIRISM), List.copyOf(pages));
    }

    // ── Vieillissement ──────────────────────────────────────────────────────────────────

    private static Chapter aging() {
        return new Chapter("aging", 0xFFC9803A, Icon.of(ModItems.YOUNG_BLOOD_BAG), List.of(
                page("aging.general", Icon.of(ModEffects.AGELESS),
                        toggle("aging_enabled"),
                        age("aging_youth_duration", 24000 * 60), age("aging_adult_duration", 24000 * 60),
                        age("aging_mature_duration", 24000 * 60), age("aging_senescence_duration", 24000 * 60),
                        factor("aging_youth_speed", 5), factor("aging_adult_speed", 5), factor("aging_mature_speed", 5), factor("aging_senescence_speed", 5)),
                page("aging.stages", Icon.of(ModEffects.XP_BOOST),
                        factor("aging_youth_xp_multiplier", 5), factor("aging_mature_xp_multiplier", 5), factor("aging_senescence_xp_multiplier", 5),
                        factor("aging_mature_potion_multiplier", 5), factor("aging_senescence_potion_multiplier", 5),
                        hearts("aging_mature_health_penalty", 18), hearts("aging_senescence_health_penalty", 18)),
                page("aging.death", Icon.of(ModEffects.DEATH),
                        share("aging_old_age_death_chance"), time("aging_old_age_check_interval", 7200).from(20)),
                page("aging.accelerators", ModItems.PHOENIX_QUILL,
                        number("aging_potion_dose_threshold", 20), time("aging_potion_dose_decay_ticks", 1200).from(1),
                        age("aging_potion_overdose_penalty", 24000 * 3), age("aging_combat_death_penalty", 24000 * 5),
                        age("aging_quill_penalty", 24000 * 5), age("aging_ritual_penalty", 24000 * 5)),
                page("aging.transfusion", ModItems.YOUNG_BLOOD_BAG,
                        age("transfusion_rejuvenation", 24000 * 3), time("transfusion_cooldown", 7200),
                        time("transfusion_paranoia_duration", 600), share("transfusion_nausea_chance")),
                page("aging.potions", Icon.of(ModEffects.SENESCENCE),
                        known("senescence_age_per_second"), known("senescence_age_per_level"),
                        known("rejuvenation_age_per_second"), known("rejuvenation_age_per_level")),
                page("aging.horcrux", ModItems.LOCK, hearts("horcrux_backlash_damage", 100))
        ));
    }

    // ── Miasme ──────────────────────────────────────────────────────────────────────────

    private static Chapter miasma() {
        return new Chapter("miasma", 0xFF3F9A4A, Icon.of(ModItems.MIASMATIC_BUCKET), List.of(
                page("miasma.general", ModItems.MIASMATIC_BUCKET, toggle("miasma_enabled")),
                page("miasma.deposit", ModBlocks.MIASMATIC_RESIDUE,
                        share("miasma_deposit_chance"), blocks("miasma_deposit_radius", 8), number("miasma_deposit_max_layers", 8).from(1).strict(),
                        percent("miasma_exposure_per_second"), blocks("miasma_exposure_radius", 8),
                        percent("miasma_burst_min"), percent("miasma_burst_max"), blocks("miasma_burst_radius", 16),
                        time("miasma_wither_delay", 1800), time("miasma_wither_interval", 120).from(1), blocks("miasma_wither_radius", 8),
                        share("miasma_wither_rose_chance")),
                page("miasma.potions", Items.POTION,
                        setting("miasma_potion_per_tick", Unit.PERCENT, 0.05), percent("miasma_potion_per_level"),
                        percent("miasma_elixir_min"), percent("miasma_elixir_max")),
                page("miasma.stages", Icon.of(ModEffects.ASTHMA),
                        percent("miasma_irritation_threshold"), percent("miasma_intoxication_threshold"),
                        percent("miasma_poisoning_threshold"), percent("miasma_overdose_threshold"), share("miasma_regen_multiplier")),
                page("miasma.remedies", Icon.of(ModEffects.PURIFICATION),
                        setting("miasma_decay_amount", Unit.PERCENT, 20), time("miasma_decay_interval", 60).from(1),
                        percent("miasma_milk_reduction"), known("miasma_purification_reduction"), known("miasma_purification_threshold"))
        ));
    }

    // ── Affichage ───────────────────────────────────────────────────────────────────────

    private static Chapter display() {
        return new Chapter("display", 0xFF35B5C5, Icon.of(ModEffects.ORE_SENSE), List.of(
                page("display.ores", Icon.of(ModEffects.ORE_SENSE),
                        share("alpha_max").display(), share("thick").display(), share("lerp_speed").display(),
                        color("coal_color"), color("iron_color"), color("copper_color"), color("gold_color"), color("redstone_color"),
                        color("lapis_color"), color("emerald_color"), color("diamond_color"), color("quartz_color"), color("ancient_debris_color"),
                        known("ore_blocks")),
                page("display.miasma", ModItems.MIASMATIC_BUCKET, share("miasma_border_opacity").display()),
                page("display.pulse", Icon.of(ModEffects.RESONANCE),
                        toggle("pulse_effect_colors"),
                        oneOf("pulse_ring"), blocks("pulse_ring_width", 4), number("pulse_ring_speed", 0.5), tint("pulse_ring_color"),
                        time("pulse_period", 5).from(1),
                        oneOf("pulse_particle"), number("pulse_particles", 64), number("scale_pulse", 4), tint("pulse_particle_color")),
                page("display.orbit", Icon.of(ModEffects.RESONANCE),
                        toggle("orbit_effect_colors"),
                        oneOf("orbit_ring"), blocks("orbit_ring_width", 4), number("orbit_speed_base", 0.5), tint("orbit_ring_color"),
                        oneOf("orbit_particle"), number("orbit_particles", 64), number("scale_orbit", 4), tint("orbit_particle_color")),
                page("display.circle", ModItems.BLOOD_BAG,
                        oneOf("circle_ring").display(), blocks("circle_ring_width", 4).display(), number("circle_ring_speed", 0.5).display(),
                        oneOf("circle_particle").display(), number("circle_particles", 64).display(), number("circle_particle_size", 4).display()),
                page("display.shockwave", Items.NETHER_STAR,
                        toggle("shockwave_ritual_color").display(),
                        oneOf("shockwave_ring").display(), blocks("shockwave_ring_width", 4).display(),
                        number("shockwave_ring_speed", 0.5).display(), color("shockwave_ring_color"),
                        oneOf("shockwave_particle").display(), number("shockwave_particles", 64).display(),
                        number("shockwave_particle_size", 4).display(), color("shockwave_particle_color"))
        ));
    }

    // ── Interdits ───────────────────────────────────────────────────────────────────────

    private static Chapter banned() {
        return new Chapter("banned", 0xFF6E6E6E, Icon.of(Items.BARRIER), List.of(
                page("banned.effects", Icon.of(MobEffects.WITHER), list("banned_effects").of(Choice.EFFECT)),
                page("banned.potions", Items.POTION, list("banned_potions").of(Choice.POTION)),
                page("banned.items", ModItems.TALISMAN, list("banned_items").of(Choice.ITEM))
        ));
    }

    // ── Pages ───────────────────────────────────────────────────────────────────────────

    private static Page page(String id, ItemLike icon, Setting... settings) {
        return page(id, Icon.of(icon), settings);
    }

    private static Page page(String id, Icon icon, Setting... settings) {
        return new Page(id, Component.translatable(KEY + "page." + id), icon, null, false, List.of(settings));
    }

    private static Page effect(String theme, Holder<MobEffect> effect, Setting... settings) {
        return effect(theme, effect, false, List.of(settings));
    }

    private static Page effect(String theme, Holder<MobEffect> effect, boolean summary, List<Setting> settings) {
        String name = effect.unwrapKey().orElseThrow().identifier().getPath();
        List<Setting> all = new ArrayList<>(lengths(effect::equals));
        all.addAll(settings);
        if (Setting.exists(name + STONE_REACH)) {
            all.add(blocks(name + STONE_REACH, 8));
            all.add(blocks(name + STONE_REACH_PER_LEVEL, 4));
            table(name + STONE_REACH, name + STONE_REACH_PER_LEVEL);
        }
        return new Page("effect." + name, effect.value().getDisplayName(), Icon.of(effect), theme, summary, List.copyOf(all));
    }

    /** Un effet de Minecraft : la durée de ses potions est réglée avec celle des autres, dans le chapitre des potions. */
    public static boolean hasNoPage(Holder<MobEffect> effect) {
        return !effect.is(MobEffects.FREEZING) && !effect.unwrapKey().orElseThrow().identifier().getNamespace().equals(PotionsNRituals.MOD_ID);
    }

    /** Durée de chaque potion de ces effets : normale, longue, et forte si elle dure autre chose. */
    private static List<Setting> lengths(Predicate<Holder<MobEffect>> effects) {
        return PotionDurations.entries().stream().filter(potion -> effects.test(potion.effect()))
                .sorted(Comparator.comparing(PotionDurations.Entry::family).thenComparing(PotionDurations.Entry::version))
                .map(potion -> new Setting(potion, 20 * 60 * 30)).toList();
    }

    /** Page d'un effet qui agit sur les réglages des autres : elle les rassemble tous, avec les siens. */
    private static Page gathering(String theme, Holder<MobEffect> effect, Predicate<String> names, Setting... own) {
        List<Setting> settings = new ArrayList<>(SETTINGS.values().stream().filter(setting -> names.test(setting.name())).toList());
        settings.addAll(List.of(own));
        return effect(theme, effect, true, settings);
    }

    // ── Réglages ────────────────────────────────────────────────────────────────────────

    private static Setting setting(String name, Unit unit, double max) {
        Setting setting = new Setting(name, unit, max);
        if (SETTINGS.put(name, setting) != null) throw new IllegalStateException("Réglage déclaré deux fois : " + name);
        return setting;
    }

    /** Réglage déjà déclaré sur une autre page. */
    private static Setting known(String name) {
        Setting setting = SETTINGS.get(name);
        if (setting == null) throw new IllegalStateException("Réglage pas encore déclaré : " + name);
        return setting;
    }

    /** Deux réglages qui vont ensemble : la page montre ce qu'ils donnent à chaque niveau. */
    private static void table(String base, String perLevel) {
        known(base).perLevel(known(perLevel));
    }

    private static Setting toggle(String name) { return setting(name, Unit.SWITCH, 1); }
    private static Setting color(String name) { return tint(name).display(); }
    /** Couleur que le serveur envoie, la même pour tous. */
    private static Setting tint(String name) { return setting(name, Unit.COLOR, 0xFFFFFF); }
    private static Setting oneOf(String name) { return setting(name, Unit.ONE_OF, 0); }
    private static Setting list(String name) { return setting(name, Unit.LIST, 0); }
    /** Le jeu refuse une pile de plus de 99. */
    private static Setting stack(String name) { return setting(name, Unit.NUMBER, 99).from(1).strict().restart(); }
    private static Setting time(String name, int maxSeconds) { return setting(name, Unit.TIME, maxSeconds * 20); }
    private static Setting age(String name, int max) { return setting(name, Unit.AGE, max); }
    private static Setting seconds(String name, int max) { return setting(name, Unit.SECONDS, max); }
    /** Part ou chance : jamais plus de 100 %. */
    private static Setting share(String name) { return setting(name, Unit.SHARE, 1).strict(); }
    /** Bonus en pourcentage, qui peut dépasser 100 %. */
    private static Setting gain(String name, double max) { return setting(name, Unit.SHARE, max); }
    private static Setting percent(String name) { return setting(name, Unit.PERCENT, 100).strict(); }
    private static Setting factor(String name, double max) { return setting(name, Unit.FACTOR, max); }
    private static Setting hearts(String name, double max) { return setting(name, Unit.HEARTS, max); }
    private static Setting blocks(String name, double max) { return setting(name, Unit.BLOCKS, max); }
    private static Setting levels(String name, double max) { return setting(name, Unit.LEVELS, max); }
    private static Setting number(String name, double max) { return setting(name, Unit.NUMBER, max); }
}
