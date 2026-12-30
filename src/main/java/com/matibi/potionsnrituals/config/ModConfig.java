package com.matibi.potionsnrituals.config;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.FormattingStyle;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.particle.RingStyle;
import com.matibi.potionsnrituals.particle.SparkStyle;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ModConfig {

    /** Effets sans potion cassable : ils rendraient son porteur intouchable. */
    public static final List<Holder<MobEffect>> DEFAULT_BREAKABLE_BLOCKED_EFFECTS = List.of(ModEffects.DOUBLE_HEALTH);

    /** Usure du Gantelet pour certains effets. Les autres coûtent 1. */
    public static final Map<Holder<MobEffect>, Integer> DEFAULT_GAUNTLET_EFFECT_WEAR = ordered(
            Map.entry(ModEffects.ALCHEMIST, 8), Map.entry(ModEffects.ZEUS_BENEDICTION, 8), Map.entry(ModEffects.REACTIVATION, 8)
    );

    /** Flèches trempées par niveau de chaudron ou par potion persistante. Les autres effets prennent toute la pile. */
    public static final Map<Holder<MobEffect>, Integer> DEFAULT_ARROWS_PER_LEVEL = ordered(
            Map.entry(ModEffects.DEATH, 8), Map.entry(ModEffects.RESURRECTION, 1)
    );

    /** Pierres chargées par niveau de chaudron ou par potion. Les autres effets en chargent 8. */
    public static final Map<Holder<MobEffect>, Integer> DEFAULT_STONES_PER_LEVEL = ordered(Map.entry(ModEffects.RESURRECTION, 1));

    /** Commandes d'administration que la Plume de Phénix refuse d'écrire, même derrière {@code /execute ... run}. Une sous-commande suffit : « aging ageless ». */
    public static final List<String> DEFAULT_QUILL_FORBIDDEN_COMMANDS = List.of(
            "op", "deop", "ban", "ban-ip", "banlist", "pardon", "pardon-ip", "kick", "whitelist",
            "stop", "reload", "datapack", "save-all", "save-off", "save-on", "publish", "transfer",
            "debug", "jfr", "perf", "aging ageless"
    );

    /** Mots que la Plume de Phénix refuse, où qu'ils soient dans la commande. */
    public static final List<String> DEFAULT_QUILL_FORBIDDEN_WORDS = List.of("command_block", "phoenix_quill", "philosophers_stone");

    /** Une Résurrection cachée ferait oublier qu'il reste des vies. */
    public static final List<Holder<MobEffect>> DEFAULT_MASKING_EXCEPTIONS = List.of(ModEffects.RESURRECTION);

    /** États posés par le mod lui-même, que Contre-effet ne doit pas bloquer. */
    public static final List<Holder<MobEffect>> DEFAULT_COUNTER_EFFECT_EXCEPTIONS = List.of(ModEffects.AGELESS, ModEffects.PREGNANT);

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("potionsnrituals.json");

    // Doivent rester après les listes ci-dessus, dont chaque instance se sert.
    private static final ModConfig DEFAULTS = new ModConfig();
    private static volatile ModConfig local = new ModConfig();

    // ── Non-serialized (runtime only) ──────────────────────────────────────────────────
    public Set<Holder<MobEffect>> infinity_blacklist = Set.of(
            ModEffects.RESONANCE, ModEffects.BERSERK, ModEffects.GHOST_WALK, ModEffects.COUNTER_EFFECT,
            // L'une ferait oublier les cœurs payés, l'autre tout le Miasme à venir.
            ModEffects.XP_LIFE, ModEffects.PURIFICATION
    );

    /** Berserk empêche de mourir : le prolonger rendrait immortel, et Résurrection est déjà sans durée. */
    public Set<Holder<MobEffect>> reactivation_blacklist = Set.of(ModEffects.RESURRECTION, ModEffects.BERSERK);

    /** Effets trop puissants pour être dilués dans un mélange. */
    public Set<Holder<MobEffect>> mix_blacklist = Set.of(
            ModEffects.PERM_HEALTH, ModEffects.PERM_SPEED, ModEffects.PERM_STRENGTH,
            ModEffects.INFINITY, ModEffects.DEATH, ModEffects.RESURRECTION
    );

    /** Élixirs : une fiole à boire et rien d'autre. Un seul nuage donnerait le bonus plusieurs fois. */
    public Set<Holder<MobEffect>> drink_only = Set.of(ModEffects.PERM_HEALTH, ModEffects.PERM_SPEED, ModEffects.PERM_STRENGTH);

    /** Effets que le rituel aléatoire ne donne jamais : les mortels, et ceux qui coûtent un grand rituel ou une potion rare. */
    public Set<Holder<MobEffect>> random_ritual_blacklist = Set.of(
            ModEffects.DEATH, ModEffects.ZOMBIE_CONTAGION, ModEffects.UNSTABLE,
            ModEffects.PERM_HEALTH, ModEffects.PERM_SPEED, ModEffects.PERM_STRENGTH,
            ModEffects.INFINITY, ModEffects.RESURRECTION
    );

    /** Effets que le Gantelet refuse : il ne consomme pas ses pierres, une seule Résurrection y vaudrait des dizaines de vies. */
    public Set<Holder<MobEffect>> gauntlet_blacklist = Set.of(ModEffects.RESURRECTION);

    public List<Holder<MobEffect>> unstable_pool = List.of(
            MobEffects.POISON, MobEffects.WEAKNESS, MobEffects.BLINDNESS,
            MobEffects.HUNGER, MobEffects.WITHER, MobEffects.BAD_OMEN,
            ModEffects.RESURRECTION
    );

    // ── Interdits ───────────────────────────────────────────────────────────────────────
    // Des identifiants, sans « potions-n-rituals: » pour ce qui vient du mod. Voir Bans.
    @SerialEntry public List<String> banned_effects = new ArrayList<>();
    @SerialEntry public List<String> banned_potions = new ArrayList<>();
    @SerialEntry public List<String> banned_items = new ArrayList<>();

    // ── Potions & Items ─────────────────────────────────────────────────────────────────

    // ── Syringe ───────────────────────────────────────────────────────────────
    @SerialEntry public float syringe_damage = 1.0f;
    @SerialEntry public int syringe_durability_loss = 1;
    @SerialEntry public int syringe_max_transfer_duration_ticks = 20 * 10;
    @SerialEntry public int syringe_durability = 20;

    // ── Lingering Potion Cooldown ─────────────────────────────────────────────
    @SerialEntry public int lingering_potion_cooldown = 3 * 20;
    @SerialEntry public int lingering_potion_short_cooldown = 20;
    @SerialEntry public int lingering_potion_long_cooldown = 10 * 20;

    // ── Splash Potion Cooldown ────────────────────────────────────────────────
    @SerialEntry public int splash_potion_cooldown = 3 * 20;
    @SerialEntry public int splash_potion_short_cooldown = 20;
    @SerialEntry public int splash_potion_long_cooldown = 10 * 20;

    // ── Breakable Potion ──────────────────────────────────────────────────────
    /** « effet=nombre », une ligne par effet. */
    @SerialEntry public List<String> arrows_per_level = amountLines(DEFAULT_ARROWS_PER_LEVEL);
    @SerialEntry public List<String> stones_per_level = amountLines(DEFAULT_STONES_PER_LEVEL);
    @SerialEntry public int breakable_potion_cooldown = 30 * 20;
    @SerialEntry public int breakable_potion_short_cooldown = 15 * 20;
    @SerialEntry public int breakable_potion_long_cooldown = 60 * 20;
    @SerialEntry public int breakable_potion_stack = 1;
    @SerialEntry public float breakable_duration_scale = 1.0f / 3.0f;
    @SerialEntry public float breakable_min_damage = 2.0f;
    @SerialEntry public List<String> breakable_blocked_effects = names(DEFAULT_BREAKABLE_BLOCKED_EFFECTS);

    // ── Brewing Stand Alternative Fuel ────────────────────────────────────────
    @SerialEntry public int blaze_replacer_fuel = 4;

    // ── Potion Stacks ─────────────────────────────────────────────────────────
    @SerialEntry public int max_potion_stack = 16;
    @SerialEntry public int max_splash_potion_stack = 16;
    @SerialEntry public int max_lingering_potion_stack = 16;
    @SerialEntry public int alchemical_stone_stack = 16;

    // ── Potion duration ───────────────────────────────────────────────────────
    @SerialEntry public int dur_instant = 1;
    @SerialEntry public int dur_very_short = 20 * 10;
    @SerialEntry public int dur_short = 20 * 45;
    @SerialEntry public int dur_basic = 20 * 60 * 3;
    @SerialEntry public int dur_long = 20 * 60 * 8;
    @SerialEntry public int dur_inf = -1;
    /** Potions qui ne suivent pas leur famille. Voir PotionDurations. */
    @SerialEntry public List<String> potion_durations = new ArrayList<>();

    // ── Imbued Effect Hit ─────────────────────────────────────────────────────
    @SerialEntry public int default_hit = 10;
    @SerialEntry public int instant_hit = 1;

    // ── Effect Combination ────────────────────────────────────────────────────
    @SerialEntry public int max_diff = 1;
    /** Temps pendant lequel un chaudron instable fume avant d'exploser. */
    @SerialEntry public int unstable_cauldron_fuse = 20 * 4;

    // ── Permanent Potion ──────────────────────────────────────────────────────
    @SerialEntry public double perm_heal = 2.0D;
    @SerialEntry public double perm_speed = 0.02D;
    @SerialEntry public double perm_strength = 1.0D;

    // ── Misc ────────────────────────────────────────────────────────────────────────────

    @SerialEntry public int pocket_dimension_width = 3;
    @SerialEntry public int pocket_dimension_length = 3;
    @SerialEntry public int pocket_dimension_height = 3;
    /** Un monde neuf laisse allumer les portails du Nether. Le rituel du Sceau peut toujours le fermer. */
    @SerialEntry public boolean nether_open = false;
    /** Dans l'Albedo, les pages d'une potion restent scellées tant que le joueur n'en a pas subi l'effet. */
    @SerialEntry public boolean discover_potions = true;
    @SerialEntry public int xp_command_price = 50;
    @SerialEntry public int gauntlet_cooldown = 5 * 20;
    @SerialEntry public int gauntlet_durability = 64;
    /** « effet=usure », une ligne par effet. */
    @SerialEntry public List<String> gauntlet_effect_wear = amountLines(DEFAULT_GAUNTLET_EFFECT_WEAR);
    @SerialEntry public List<String> quill_forbidden_commands = new ArrayList<>(DEFAULT_QUILL_FORBIDDEN_COMMANDS);
    @SerialEntry public List<String> quill_forbidden_words = new ArrayList<>(DEFAULT_QUILL_FORBIDDEN_WORDS);
    /** Absent, donc 0, dans un fichier écrit avant que ce nombre existe : voir {@link #upgrade}. */
    @SerialEntry public int config_version = 0;

    // ── Lightning Attractor ─────────────────────────────────────────────────────────────
    @SerialEntry public int lightning_attractor_min_threshold = 20 * 3;
    @SerialEntry public int lightning_attractor_max_threshold = 20 * 20;

    // ── Aging ───────────────────────────────────────────────────────────────────────────
    // Durées exprimées en « ticks d'âge » : 1 tick réel = `vitesse` ticks d'âge selon la tranche.
    @SerialEntry public boolean aging_enabled = true;
    @SerialEntry public int aging_youth_duration = 24000 * 3;
    @SerialEntry public int aging_adult_duration = 24000 * 20;
    @SerialEntry public int aging_mature_duration = 24000 * 10;
    @SerialEntry public int aging_senescence_duration = 24000 * 5;
    @SerialEntry public double aging_youth_speed = 2.0D;
    @SerialEntry public double aging_adult_speed = 1.0D;
    @SerialEntry public double aging_mature_speed = 0.5D;
    @SerialEntry public double aging_senescence_speed = 0.5D;
    @SerialEntry public float aging_youth_xp_multiplier = 0.5f;
    @SerialEntry public float aging_mature_xp_multiplier = 1.5f;
    @SerialEntry public float aging_senescence_xp_multiplier = 2.0f;
    @SerialEntry public float aging_mature_potion_multiplier = 1.25f;
    @SerialEntry public float aging_senescence_potion_multiplier = 1.5f;
    @SerialEntry public double aging_mature_health_penalty = 2.0D;
    @SerialEntry public double aging_senescence_health_penalty = 6.0D;
    @SerialEntry public float aging_old_age_death_chance = 0.25f;
    @SerialEntry public int aging_old_age_check_interval = 24000;
    @SerialEntry public float aging_potion_dose_threshold = 3.0f;
    @SerialEntry public int aging_potion_dose_decay_ticks = 20 * 60 * 2;
    @SerialEntry public int aging_potion_overdose_penalty = 6000;
    @SerialEntry public int aging_combat_death_penalty = 24000;
    @SerialEntry public int aging_quill_penalty = 12000;
    @SerialEntry public int aging_ritual_penalty = 12000;

    // ── Rituels ─────────────────────────────────────────────────────────────────────────
    /** Jusqu'où les torches et les lanternes réagissent : au-delà du cercle, sous le sol du rituel et au-dessus. */
    @SerialEntry public int ritual_flame_reach = 8;
    @SerialEntry public int ritual_flame_below = 3;
    @SerialEntry public int ritual_flame_above = 7;

    // ── Miasma ──────────────────────────────────────────────────────────────────────────
    // Tous les taux sont en points de pourcentage (jauge de 0 à 100).
    @SerialEntry public boolean miasma_enabled = true;
    /** Opacité de la bordure d'écran à 100 % de Miasme ; 0 la masque. */
    @SerialEntry public float miasma_border_opacity = 1.0f;
    @SerialEntry public float miasma_deposit_chance = 0.25f;
    @SerialEntry public int miasma_deposit_radius = 2;
    /** Entre 1 et 8. */
    @SerialEntry public int miasma_deposit_max_layers = 8;
    @SerialEntry public float miasma_exposure_per_second = 2.0f;
    @SerialEntry public int miasma_exposure_radius = 1;
    @SerialEntry public float miasma_burst_min = 80.0f;
    @SerialEntry public float miasma_burst_max = 90.0f;
    @SerialEntry public float miasma_burst_radius = 3.0f;
    @SerialEntry public int miasma_wither_delay = 20 * 60 * 5;
    @SerialEntry public int miasma_wither_interval = 20 * 10;
    @SerialEntry public int miasma_wither_radius = 1;
    @SerialEntry public float miasma_wither_rose_chance = 0.1f;
    @SerialEntry public float miasma_potion_per_tick = 0.0025f;
    @SerialEntry public float miasma_potion_per_level = 10.0f;
    @SerialEntry public float miasma_elixir_min = 50.0f;
    @SerialEntry public float miasma_elixir_max = 70.0f;
    @SerialEntry public float miasma_irritation_threshold = 25.0f;
    @SerialEntry public float miasma_intoxication_threshold = 50.0f;
    @SerialEntry public float miasma_poisoning_threshold = 75.0f;
    @SerialEntry public float miasma_overdose_threshold = 95.0f;
    @SerialEntry public float miasma_regen_multiplier = 0.5f;
    @SerialEntry public float miasma_decay_amount = 1.0f;
    @SerialEntry public int miasma_decay_interval = 90;
    @SerialEntry public float miasma_milk_reduction = 25.0f;
    @SerialEntry public float miasma_purification_reduction = 35.0f;
    @SerialEntry public float miasma_purification_threshold = 50.0f;

    // ── Transfusion ───────────────────────────────────────────────────────────
    @SerialEntry public int transfusion_rejuvenation = 6000;
    @SerialEntry public int transfusion_cooldown = 24000;
    @SerialEntry public int transfusion_paranoia_duration = 20 * 60;
    @SerialEntry public float transfusion_nausea_chance = 0.5f;

    // ── Senescence / Rejuvenation ─────────────────────────────────────────────
    @SerialEntry public int senescence_age_per_second = 200;
    @SerialEntry public int senescence_age_per_level = 200;
    @SerialEntry public int rejuvenation_age_per_second = 50;
    @SerialEntry public int rejuvenation_age_per_level = 50;

    // ── Horcrux ───────────────────────────────────────────────────────────────
    @SerialEntry public float horcrux_backlash_damage = 30.0f;

    // ── Mob Effect ──────────────────────────────────────────────────────────────────────

    // ── Ghost Walk ────────────────────────────────────────────────────────────
    @SerialEntry public float ghost_y_movement = 0.15f;
    @SerialEntry public float ghost_movement_absorber = 0.5f;
    @SerialEntry public int masking_passage_duration = 20 * 10;

    // ── Ignition ──────────────────────────────────────────────────────────────
    @SerialEntry public double fireball_speed = 1.5;
    @SerialEntry public int fireball_short_cooldown = 20;
    @SerialEntry public int fireball_cooldown = 5 * 20;
    @SerialEntry public int fireball_long_cooldown = 10 * 20;

    // ── Rayon des pierres alchimiques ─────────────────────────────────────────
    // 0 : le bloc touché, seul. 1 : un cube de 3×3×3. 2 : 5×5×5. Chaque niveau au-dessus du premier ajoute le sien.
    @SerialEntry public int acid_stone_reach = 0;
    @SerialEntry public int acid_stone_reach_per_level = 1;
    @SerialEntry public int petrification_stone_reach = 0;
    @SerialEntry public int petrification_stone_reach_per_level = 0;
    @SerialEntry public int photosynthesis_stone_reach = 0;
    @SerialEntry public int photosynthesis_stone_reach_per_level = 1;
    @SerialEntry public int freezing_stone_reach = 1;
    @SerialEntry public int freezing_stone_reach_per_level = 1;
    @SerialEntry public int thorns_stone_reach = 0;
    @SerialEntry public int thorns_stone_reach_per_level = 1;
    @SerialEntry public int unstable_stone_reach = 0;
    @SerialEntry public int unstable_stone_reach_per_level = 0;
    @SerialEntry public int hydrophobia_stone_reach = 1;
    @SerialEntry public int hydrophobia_stone_reach_per_level = 1;
    @SerialEntry public int dwarf_stone_reach = 0;
    @SerialEntry public int dwarf_stone_reach_per_level = 1;
    @SerialEntry public int giant_stone_reach = 0;
    @SerialEntry public int giant_stone_reach_per_level = 1;
    @SerialEntry public int xp_boost_stone_reach = 0;
    @SerialEntry public int xp_boost_stone_reach_per_level = 1;
    @SerialEntry public int xp_reduction_stone_reach = 0;
    @SerialEntry public int xp_reduction_stone_reach_per_level = 1;
    @SerialEntry public int alchemist_stone_reach = 0;
    @SerialEntry public int alchemist_stone_reach_per_level = 1;
    @SerialEntry public int ignition_stone_reach = 0;
    @SerialEntry public int ignition_stone_reach_per_level = 1;
    @SerialEntry public int levitation_stone_reach = 0;
    @SerialEntry public int levitation_stone_reach_per_level = 1;
    @SerialEntry public int senescence_stone_reach = 0;
    @SerialEntry public int senescence_stone_reach_per_level = 1;
    @SerialEntry public int rejuvenation_stone_reach = 0;
    @SerialEntry public int rejuvenation_stone_reach_per_level = 1;
    @SerialEntry public int purification_stone_reach = 0;
    @SerialEntry public int purification_stone_reach_per_level = 1;
    @SerialEntry public int glowing_stone_reach = 0;
    @SerialEntry public int glowing_stone_reach_per_level = 1;
    @SerialEntry public int ghost_walk_stone_reach = 0;
    @SerialEntry public int ghost_walk_stone_reach_per_level = 1;
    @SerialEntry public int activation_stone_reach = 0;
    @SerialEntry public int activation_stone_reach_per_level = 1;
    @SerialEntry public int zeus_stone_reach = 0;
    @SerialEntry public int zeus_stone_reach_per_level = 1;
    @SerialEntry public int oblivion_stone_reach = 0;
    @SerialEntry public int oblivion_stone_reach_per_level = 1;
    @SerialEntry public int masking_stone_reach = 0;
    @SerialEntry public int masking_stone_reach_per_level = 1;
    @SerialEntry public int reality_check_stone_reach = 0;
    @SerialEntry public int reality_check_stone_reach_per_level = 1;
    @SerialEntry public int clumsiness_stone_reach = 0;
    @SerialEntry public int clumsiness_stone_reach_per_level = 1;
    @SerialEntry public int short_cooldown_stone_reach = 0;
    @SerialEntry public int short_cooldown_stone_reach_per_level = 1;
    @SerialEntry public int long_cooldown_stone_reach = 0;
    @SerialEntry public int long_cooldown_stone_reach_per_level = 1;
    @SerialEntry public int reactivation_stone_reach = 0;
    @SerialEntry public int reactivation_stone_reach_per_level = 1;
    @SerialEntry public int no_interaction_stone_reach = 0;
    @SerialEntry public int no_interaction_stone_reach_per_level = 1;
    @SerialEntry public int asthma_stone_reach = 0;
    @SerialEntry public int asthma_stone_reach_per_level = 1;
    @SerialEntry public int brainwashing_stone_reach = 0;
    @SerialEntry public int brainwashing_stone_reach_per_level = 1;
    @SerialEntry public int zombie_contagion_stone_reach = 0;
    @SerialEntry public int zombie_contagion_stone_reach_per_level = 1;
    // ── Vampirism ─────────────────────────────────────────────────────────────
    @SerialEntry public float vampirism_heal = 0.20f;
    @SerialEntry public float vampirism_heal_per_level = 0.10f;

    // ── Empathy ───────────────────────────────────────────────────────────────
    @SerialEntry public float empathy_dmg = 0.30f;
    @SerialEntry public float empathy_dmg_per_level = 0.20f;

    // ── Photosynthesis (pierre alchimique) ────────────────────────────────────
    @SerialEntry public int growth_max_tries = 4;
    @SerialEntry public int growth_max_tries_per_level = 4;

    // ── Levitation (pierre alchimique) ────────────────────────────────────────
    @SerialEntry public int levitation_lift_height = 3;

    // ── Resurrection ──────────────────────────────────────────────────────────
    @SerialEntry public int max_resurrection = 5;

    // ── Adhesion ──────────────────────────────────────────────────────────────
    @SerialEntry public double horizontal_damping = 0.90D;
    @SerialEntry public double base_climb = 0.20D;
    @SerialEntry public double climb_per_level = 0.05D;

    // ── Aftermath ─────────────────────────────────────────────────────────────
    @SerialEntry public float health_required_after_aftermath = 0.5f;

    // ── Death ─────────────────────────────────────────────────────────────────
    @SerialEntry public float boss_death_damage = 0.5f;
    @SerialEntry public float undead_death_heal = 1.0f;
    @SerialEntry public float boss_death_backlash = 0.5f;
    @SerialEntry public float undead_death_backlash = 0.2f;

    // ── Alchemist ─────────────────────────────────────────────────────────────
    @SerialEntry public int alchemist_max_items = 8;

    // ── Oblivion ──────────────────────────────────────────────────────────────
    @SerialEntry public float inventory_forgotten = 0.25f;

    // ── Ore Sense ─────────────────────────────────────────────────────────────
    @SerialEntry public int ore_scan_range = 5;
    @SerialEntry public int ore_scan_range_per_level = 3;
    @SerialEntry public int ore_scan_interval = 10;
    /** Voir OreBlocks. */
    @SerialEntry public List<String> ore_blocks = new ArrayList<>();
    @SerialEntry public int coal_color = 0x2A2A2A;
    @SerialEntry public int iron_color = 0xD8A98A;
    @SerialEntry public int gold_color = 0xF0D020;
    @SerialEntry public int diamond_color = 0x40E0FF;
    @SerialEntry public int emerald_color = 0x00C060;
    @SerialEntry public int lapis_color = 0x1A3FBF;
    @SerialEntry public int redstone_color = 0xFF2010;
    @SerialEntry public int copper_color = 0xE07040;
    @SerialEntry public int ancient_debris_color = 0x6B3A2A;
    @SerialEntry public int quartz_color = 0xF0EEE8;
    @SerialEntry public float alpha_max = 0.85f;
    @SerialEntry public float lerp_speed = 0.08f;
    @SerialEntry public float thick = 0.15f;

    // ── Masking, Counter-effect ───────────────────────────────────────────────
    @SerialEntry public List<String> masking_exceptions = names(DEFAULT_MASKING_EXCEPTIONS);
    @SerialEntry public List<String> counter_effect_exceptions = names(DEFAULT_COUNTER_EFFECT_EXCEPTIONS);

    // ── Photosynthesis ────────────────────────────────────────────────────────
    @SerialEntry public int photosynthesis_food = 1;
    @SerialEntry public float photosynthesis_base_saturation = 0.2f;
    @SerialEntry public float photosynthesis_saturation_per_level = 0.1f;

    // ── Resonance ─────────────────────────────────────────────────────────────
    @SerialEntry public int resonance_radius = 4;
    @SerialEntry public int resonance_radius_per_level = 2;
    /** Mélange des effets portés ; sinon, ou sans autre effet, les couleurs choisies. */
    @SerialEntry public boolean pulse_effect_colors = true;
    @SerialEntry public RingStyle pulse_ring = RingStyle.TRAIL;
    @SerialEntry public float pulse_ring_width = 1.0f;
    @SerialEntry public float pulse_ring_speed = 0.0f;
    @SerialEntry public int pulse_ring_color = 0xC29DC7;
    @SerialEntry public int pulse_period = 24;
    /** Le nombre de particules est par tick, comme pour l'orbite et l'onde de choc. */
    @SerialEntry public SparkStyle pulse_particle = SparkStyle.NONE;
    @SerialEntry public int pulse_particles = 10;
    @SerialEntry public float scale_pulse = 0.65f;
    @SerialEntry public int pulse_particle_color = 0xC29DC7;
    @SerialEntry public boolean orbit_effect_colors = true;
    @SerialEntry public RingStyle orbit_ring = RingStyle.RUNES;
    @SerialEntry public float orbit_ring_width = 1.0f;
    @SerialEntry public double orbit_speed_base = 0.08;
    @SerialEntry public int orbit_ring_color = 0xC29DC7;
    @SerialEntry public SparkStyle orbit_particle = SparkStyle.NONE;
    @SerialEntry public int orbit_particles = 4;
    @SerialEntry public float scale_orbit = 0.45f;
    @SerialEntry public int orbit_particle_color = 0xC29DC7;

    // ── Cercle des rituels ────────────────────────────────────────────────────
    /** Il prend la couleur du rituel. */
    @SerialEntry public RingStyle circle_ring = RingStyle.RUNES;
    @SerialEntry public float circle_ring_width = 1.0f;
    @SerialEntry public float circle_ring_speed = 0.01f;
    @SerialEntry public SparkStyle circle_particle = SparkStyle.NONE;
    @SerialEntry public int circle_particles = 4;
    @SerialEntry public float circle_particle_size = 1.0f;

    // ── Onde de choc des rituels ──────────────────────────────────────────────
    @SerialEntry public boolean shockwave_ritual_color = true;
    @SerialEntry public RingStyle shockwave_ring = RingStyle.TRAIL;
    @SerialEntry public float shockwave_ring_width = 1.4f;
    @SerialEntry public float shockwave_ring_speed = 0.0f;
    @SerialEntry public int shockwave_ring_color = 0xFFC83D;
    @SerialEntry public SparkStyle shockwave_particle = SparkStyle.GLOW;
    @SerialEntry public int shockwave_particles = 10;
    @SerialEntry public float shockwave_particle_size = 1.6f;
    @SerialEntry public int shockwave_particle_color = 0xFFC83D;

    // ── Rust ──────────────────────────────────────────────────────────────────
    @SerialEntry public float rust_damage = 0.001f;
    @SerialEntry public int rust_min_damage = 1;

    // ── Saturation ────────────────────────────────────────────────────────────
    @SerialEntry public float base_saturation = 0.005f;
    @SerialEntry public float saturation_per_level = 0.005f;

    // ── Thorns ────────────────────────────────────────────────────────────────
    @SerialEntry public float base_thorns = 0.2f;
    @SerialEntry public float thorns_per_level = 0.1f;
    @SerialEntry public float thorns_stone_damage = 2.0f;
    @SerialEntry public float thorns_stone_damage_per_level = 1.0f;
    @SerialEntry public int thorns_stone_duration = 20 * 3;

    // ── Unstable ──────────────────────────────────────────────────────────────
    @SerialEntry public int unstable_effect_seconds = 8;
    @SerialEntry public int unstable_effect_seconds_per_level = 8;
    @SerialEntry public float unstable_explosion_power = 2.5f;
    @SerialEntry public float unstable_explosion_power_per_level = 1.0f;
    @SerialEntry public float unstable_explosion_chance = 0.30f;
    @SerialEntry public float unstable_explosion_chance_per_level = 0.20f;
    @SerialEntry public int unstable_stone_fuse = 20 * 2;
    /** 4 : la puissance d'une TNT. */
    @SerialEntry public float unstable_stone_power = 4.0f;
    @SerialEntry public float unstable_stone_power_per_level = 2.0f;

    // ── Reactivation ──────────────────────────────────────────────────────────
    @SerialEntry public int reactivation_duration = 2;
    @SerialEntry public int reactivation_duration_per_level = 1;
    @SerialEntry public int reactivation_max_duration = 20 * 60 * 16;

    // ── Infinity ──────────────────────────────────────────────────────────────
    @SerialEntry public double max_health_lost_per_effect = 4.0D;

    // ── Pregnancy ─────────────────────────────────────────────────────────────
    @SerialEntry public int pregnancy_duration = 20 * 60 * 20;
    @SerialEntry public double max_distance_pregnancy = 8.0;

    // ── Clumsiness ────────────────────────────────────────────────────────────
    @SerialEntry public int drop_percentage = 30;

    // ── Hydrophobia ───────────────────────────────────────────────────────────
    @SerialEntry public float hydrophobia_damage = 1.0f;
    @SerialEntry public float hydrophobia_damage_per_level = 0.5f;
    @SerialEntry public float hydrophobia_potion_damage = 4.0f;
    @SerialEntry public float hydrophobia_potion_damage_per_level = 2.0f;

    // ── Magnetism ─────────────────────────────────────────────────────────────
    @SerialEntry public float magnetism_range = 5.0f;
    @SerialEntry public float magnetism_range_per_level = 5.0f;
    @SerialEntry public double magnetism_pull_strength = 0.1D;
    /** Portée du bloc aimanté par la pierre, toujours seul : un niveau de plus attire de plus loin. */
    @SerialEntry public float magnetism_stone_range = 5.0f;
    @SerialEntry public float magnetism_stone_range_per_level = 5.0f;
    @SerialEntry public int magnetism_stone_duration = 20 * 60;

    // ── Bouncing ──────────────────────────────────────────────────────────────
    @SerialEntry public double bouncing_restitution = 0.75D;

    // ── Echolocation ──────────────────────────────────────────────────────────
    @SerialEntry public double echolocation_range = 24.0D;
    @SerialEntry public double echolocation_range_per_level = 8.0D;
    @SerialEntry public int echolocation_interval = 20 * 3;
    @SerialEntry public int echolocation_reveal_duration = 20 * 2;

    // ── Love ──────────────────────────────────────────────────────────────────
    @SerialEntry public double love_follow_range = 16.0D;
    @SerialEntry public double love_follow_speed = 1.2D;

    // ── Weight ────────────────────────────────────────────────────────────────
    @SerialEntry public double weight_water_gravity = 0.03D;

    // ── Zombie Contagion ──────────────────────────────────────────────────────
    @SerialEntry public int zombie_contagion_duration = 20 * 60 * 10;

    // ── Cough ─────────────────────────────────────────────────────────────────
    @SerialEntry public int min_cough_time = 1;
    @SerialEntry public int max_cough_time = 10;

    // ── Reality Check ──────────────────────────────────────────────────────────
    @SerialEntry public double reality_check_max_slowdown = 0.7D;

    // ── Asthma : air perdu à chaque tick, sur 300 ─────────────────────────────
    @SerialEntry public int asthma_air_loss = 3;
    @SerialEntry public int asthma_running_air_loss = 7;
    @SerialEntry public float asthma_damage = 1.0f;

    // ── Berserk ───────────────────────────────────────────────────────────────
    @SerialEntry public double berserk_damage = 1.0D;
    @SerialEntry public double berserk_attack_speed = 1.0D;
    @SerialEntry public double berserk_mining = 1.0D;
    @SerialEntry public double berserk_speed = 0.15D;
    @SerialEntry public double berserk_jump = 0.15D;
    @SerialEntry public int berserk_aftermath_duration = 20 * 10;

    // ── Double Health ─────────────────────────────────────────────────────────
    @SerialEntry public float double_health_bonus = 1.0f;

    // ── Dwarf ─────────────────────────────────────────────────────────────────
    @SerialEntry public double dwarf_size_loss = 0.5D;
    @SerialEntry public double dwarf_reach_loss = 0.4D;
    @SerialEntry public double dwarf_damage_loss = 0.4D;
    @SerialEntry public double dwarf_speed_loss = 0.4D;
    @SerialEntry public double dwarf_jump_loss = 0.35D;
    @SerialEntry public double dwarf_step_loss = 0.4D;
    @SerialEntry public double dwarf_attack_speed = 1.0D;

    // ── Giant ─────────────────────────────────────────────────────────────────
    @SerialEntry public double giant_size = 1.0D;
    @SerialEntry public double giant_reach = 1.0D;
    @SerialEntry public double giant_damage = 1.0D;
    @SerialEntry public double giant_speed = 1.0D;
    @SerialEntry public double giant_jump = 1.0D;
    @SerialEntry public double giant_step = 1.0D;
    @SerialEntry public double giant_attack_speed_loss = 0.5D;
    /** Part de la vitesse d'attaque gardée quel que soit le niveau. */
    @SerialEntry public double giant_attack_speed_min = 0.25D;

    // ── Pierres de Cooldown réduit et allongé, de Mains liées et de Maladresse ──
    @SerialEntry public int short_cooldown_stone_duration = 20 * 60;
    @SerialEntry public int long_cooldown_stone_duration = 20 * 60;
    @SerialEntry public int no_interaction_stone_duration = 20 * 30;
    @SerialEntry public int clumsiness_stone_duration = 20 * 30;

    // ── Long Legs ─────────────────────────────────────────────────────────────
    @SerialEntry public double long_leg_step = 0.4D;
    @SerialEntry public double long_leg_speed = 0.1D;

    // ── Stun ──────────────────────────────────────────────────────────────────
    @SerialEntry public double stun_loss = 0.95D;

    // ── Liquid Walker ─────────────────────────────────────────────────────────
    @SerialEntry public int liquid_walker_lava_level = 2;

    // ── Paranoia ──────────────────────────────────────────────────────────────
    @SerialEntry public float paranoia_chance = 0.2f;
    @SerialEntry public double paranoia_distance = 5.0D;

    // ── Teleportation ─────────────────────────────────────────────────────────
    @SerialEntry public double teleportation_min_distance = 8.0D;
    @SerialEntry public double teleportation_max_distance = 16.0D;
    @SerialEntry public int tp_max_try = 50;

    // ── Rejuvenation : guérison d'un zombie villageois, plus rapide qu'avec la pomme dorée ──
    @SerialEntry public int rejuvenation_cure_duration = 20 * 20;

    // ── XP Boost / XP Reduction / XP Life ─────────────────────────────────────
    @SerialEntry public float xp_boost_multiplier = 2.0f;
    @SerialEntry public float xp_boost_multiplier_per_level = 1.0f;
    @SerialEntry public float xp_reduction_divisor = 2.0f;
    @SerialEntry public float xp_reduction_divisor_per_level = 1.0f;
    /** Minerai touché par la pierre : son XP multipliée, ou son XP divisée et ses objets en plus. */
    @SerialEntry public int xp_boost_stone_multiplier = 2;
    @SerialEntry public int xp_reduction_stone_divisor = 2;
    @SerialEntry public int xp_reduction_stone_items = 1;
    @SerialEntry public float xp_life_health_per_level = 2.0f;
    @SerialEntry public int xp_bottle_points = 100;
    @SerialEntry public float sculk_echo_shard_chance = 0.1f;

    // ── Brainwashing ──────────────────────────────────────────────────────────
    @SerialEntry public double brainwashing_range = 16.0D;
    @SerialEntry public int brainwashing_price_multiplier = 4;

    // ── Activation ────────────────────────────────────────────────────────────
    @SerialEntry public int activation_signal = 15;
    @SerialEntry public int activation_stone_duration = 20 * 10;

    // ── Midas ─────────────────────────────────────────────────────────────────
    @SerialEntry public int midas_interval = 10;

    // ── Active Effect ───────────────────────────────────────────────────────────────
    @SerialEntry public double medusa_range = 20.0;
    @SerialEntry public double medusa_range_per_level = 5.0;
    @SerialEntry public int medusa_short_cooldown = 20 * 5;
    @SerialEntry public int medusa_cooldown = 20 * 10;
    @SerialEntry public int medusa_long_cooldown = 20 * 20;

    /** Rayon de la bulle, autour de celui qui arrête le temps. */
    @SerialEntry public double chronos_range = 8.0;
    @SerialEntry public double chronos_range_per_level = 2.0;
    @SerialEntry public int chronos_duration = 20 * 5;
    @SerialEntry public int chronos_short_cooldown = 20 * 30;
    @SerialEntry public int chronos_cooldown = 20 * 60;
    @SerialEntry public int chronos_long_cooldown = 20 * 120;

    @SerialEntry public double active_teleport_range = 64.0;
    @SerialEntry public double active_teleport_range_per_level = 16.0;
    @SerialEntry public int active_teleport_short_cooldown = 20;
    @SerialEntry public int active_teleport_cooldown = 20 * 5;
    @SerialEntry public int active_teleport_long_cooldown = 20 * 10;

    @SerialEntry public double zeus_range = 64.0;
    @SerialEntry public double zeus_range_per_level = 16.0;
    @SerialEntry public int zeus_short_cooldown = 20;
    @SerialEntry public int zeus_cooldown = 20 * 5;
    @SerialEntry public int zeus_long_cooldown = 20 * 10;
    /** Temps laissé pour reculer avant l'éclair de la pierre. */
    @SerialEntry public int zeus_stone_delay = 20 * 2;

    @SerialEntry public double warden_echo_detection_range = 16.0;
    @SerialEntry public double warden_echo_detection_range_per_level = 4.0;
    /** À peine plus que la détection : ce qu'on entend tout juste reste à portée de tir. */
    @SerialEntry public double warden_echo_attack_range = 18.0;
    @SerialEntry public double warden_echo_attack_range_per_level = 4.0;
    @SerialEntry public float warden_echo_damage = 10.0f;
    @SerialEntry public int warden_echo_short_cooldown = 20 * 3;
    @SerialEntry public int warden_echo_cooldown = 20 * 5;
    @SerialEntry public int warden_echo_long_cooldown = 20 * 10;

    // ── Valeurs d'origine en texte, comme dans le fichier ──────────────────────────────────

    /** Garde l'ordre d'écriture : celui de {@link Map#of} change à chaque lancement, et la liste paraîtrait modifiée. */
    @SafeVarargs
    private static <K, V> Map<K, V> ordered(Map.Entry<K, V>... entries) {
        Map<K, V> map = new LinkedHashMap<>();
        for (Map.Entry<K, V> entry : entries) map.put(entry.getKey(), entry.getValue());
        return Collections.unmodifiableMap(map);
    }

    private static String name(Holder<MobEffect> effect) {
        return ModUtils.writeId(effect.unwrapKey().orElseThrow().identifier());
    }

    private static List<String> names(List<Holder<MobEffect>> effects) {
        return new ArrayList<>(effects.stream().map(ModConfig::name).toList());
    }

    private static List<String> amountLines(Map<Holder<MobEffect>, Integer> amounts) {
        List<String> lines = new ArrayList<>();
        amounts.forEach((effect, amount) -> lines.add(name(effect) + "=" + amount));
        return lines;
    }

    // ── Accès ───────────────────────────────────────────────────────────────────────────

    /** Ne voit que les options marquées {@link SerialEntry}, dans le fichier comme sur le réseau. */
    private static final Gson GSON = new GsonBuilder().setExclusionStrategies(new ExclusionStrategy() {
        @Override
        public boolean shouldSkipField(FieldAttributes field) {
            return field.getAnnotation(SerialEntry.class) == null;
        }

        @Override
        public boolean shouldSkipClass(Class<?> type) {
            return false;
        }
    }).create();

    /** Une option par ligne, pour qu'un joueur puisse modifier le fichier à la main. */
    private static final Gson FILE_GSON = GSON.newBuilder()
            .setFormattingStyle(FormattingStyle.PRETTY.withIndent("\t")).disableHtmlEscaping().create();

    /** Config du serveur distant, {@code null} en solo ou sur le serveur lui-même. */
    private static volatile @Nullable ModConfig remote;

    /** Config en vigueur : celle du serveur quand on joue chez un autre, sinon celle de cette machine. */
    public static ModConfig get() {
        ModConfig fromServer = remote;
        return fromServer != null ? fromServer : local();
    }

    /** Vrai quand on joue chez un autre : ses réglages remplacent ceux de cette machine. */
    public static boolean isRemote() {
        return remote != null;
    }

    /** Config de cette machine, la seule que l'écran d'options modifie et enregistre. */
    public static ModConfig local() {
        return local;
    }

    /** Les valeurs d'origine ; à ne pas modifier. */
    public static ModConfig defaults() {
        return DEFAULTS;
    }

    public String toJson() {
        return GSON.toJson(this);
    }

    /** Côté client : adopte la config du serveur distant. */
    public static void useRemote(String json) {
        try {
            remote = GSON.fromJson(json, ModConfig.class);
        } catch (JsonParseException e) {
            PotionsNRituals.LOGGER.error("Config du serveur illisible, la config locale est gardée", e);
        }
    }

    public static void forgetRemote() {
        remote = null;
    }

    public static void register() {
        load();
    }

    /** Relit le fichier, ou le crée. Faux s'il est illisible : il n'est pas réécrit, le joueur pourra le réparer. */
    public static boolean load() {
        boolean complete = false;
        if (Files.exists(FILE)) {
            ModConfig read;
            try {
                String text = Files.readString(FILE);
                read = parse(text);
                complete = JsonParser.parseString(text).getAsJsonObject().keySet()
                        .containsAll(GSON.toJsonTree(read).getAsJsonObject().keySet());
            } catch (IOException | JsonParseException | IllegalStateException e) {
                PotionsNRituals.LOGGER.error("Config illisible, elle est laissée telle quelle : {}", FILE, e);
                return false;
            }
            local = read;
        }
        // Réécrit seulement pour ajouter les options que le fichier ne connaissait pas encore.
        if (local.upgrade() || !complete) save();
        return true;
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, local.toFile());
        } catch (IOException e) {
            PotionsNRituals.LOGGER.error("Config impossible à enregistrer : {}", FILE, e);
        }
    }

    public String toFile() {
        return FILE_GSON.toJson(this);
    }

    /** Une option absente ou mal écrite garde sa valeur d'origine, sans gêner les autres. */
    public static ModConfig parse(String text) {
        JsonObject json = JsonParser.parseString(text).getAsJsonObject();
        ModConfig config = new ModConfig();
        for (Field field : ModConfig.class.getFields()) {
            JsonElement value = json.get(field.getName());
            if (!field.isAnnotationPresent(SerialEntry.class) || value == null || value.isJsonNull()) continue;
            try {
                Object read = GSON.fromJson(value, field.getGenericType());
                // Un nom inconnu dans une liste de choix se lit « null ».
                if (read != null) field.set(config, read);
                else PotionsNRituals.LOGGER.error("Option de config inconnue, elle reprend sa valeur d'origine : {} = {}", field.getName(), value);
            } catch (JsonParseException | IllegalStateException | NumberFormatException | IllegalAccessException e) {
                PotionsNRituals.LOGGER.error("Option de config illisible, elle reprend sa valeur d'origine : {} = {}", field.getName(), value, e);
            }
        }
        // L'ancien réglage ne valait que pour la Mort.
        if (json.get("death_arrows_per_level") instanceof JsonPrimitive arrows && arrows.isNumber() && !json.has("arrows_per_level"))
            config.arrows_per_level.replaceAll(line -> line.startsWith("death=") ? "death=" + arrows.getAsInt() : line);
        return config;
    }

    /** Ajoute une seule fois à une ancienne config ce qu'elle ne peut pas connaître ; le joueur peut ensuite l'enlever. */
    public boolean upgrade() {
        if (this.config_version >= 3) return false;
        if (this.config_version < 1 && !this.quill_forbidden_commands.contains("aging ageless")) {
            this.quill_forbidden_commands = new ArrayList<>(this.quill_forbidden_commands);
            this.quill_forbidden_commands.add("aging ageless");
        }
        // Un seul nombre valait pour les trois fioles.
        if (this.config_version < 2)
            this.max_splash_potion_stack = this.max_lingering_potion_stack = this.max_potion_stack;
        // Une valeur choisie par le joueur reste ; l'ancienne valeur d'origine suit la nouvelle.
        if (this.xp_boost_stone_multiplier == 5) this.xp_boost_stone_multiplier = DEFAULTS.xp_boost_stone_multiplier;
        this.config_version = 3;
        return true;
    }
}
