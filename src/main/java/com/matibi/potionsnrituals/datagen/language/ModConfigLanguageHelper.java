package com.matibi.potionsnrituals.datagen.language;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

public class ModConfigLanguageHelper {

    public static void generateConfigFrFrTranslations(TranslationBuilder t) {
        // Écran ModConfig — Titre & Onglets
        t.add("title.potions-n-rituals.config", "Configuration de Potions & Rituals");
        t.add("category.potions-n-rituals.potions_and_items", "Potions & Objets");
        t.add("category.potions-n-rituals.mob_effects", "Effets de statut");
        t.add("category.potions-n-rituals.active_effects", "Effets Actifs");

        // Écran ModConfig — Groupes d'options
        t.add("group.potions-n-rituals.lingering_potion_cooldown", "Cooldown des potions persistantes");
        t.add("group.potions-n-rituals.splash_potion_cooldown", "Cooldown des potions jetables");
        t.add("group.potions-n-rituals.breakable_potion", "Potions cassables");
        t.add("group.potions-n-rituals.breakable_blocked_effects", "Potions cassables : effets bloqués");
        t.add("option.potions-n-rituals.breakable_potion.cooldown", "Recharge entre deux casses (ticks)");
        t.add("option.potions-n-rituals.breakable_potion.short_cooldown", "Recharge avec Cooldown réduit (ticks)");
        t.add("option.potions-n-rituals.breakable_potion.long_cooldown", "Recharge avec Cooldown allongé (ticks)");
        t.add("option.potions-n-rituals.breakable_potion.stack", "Taille max d'une pile (redémarrage requis)");
        t.add("option.potions-n-rituals.breakable_potion.duration_scale", "Part de la durée conservée (redémarrage requis)");
        t.add("option.potions-n-rituals.breakable_potion.min_damage", "Dégâts minimum pour casser (points de vie)");
        t.add("group.potions-n-rituals.brewing_stand_alternative_fuel", "Carburant alternatif d'alambic");
        t.add("group.potions-n-rituals.quill_forbidden_commands", "Plume de Phénix : commandes interdites");
        t.add("group.potions-n-rituals.quill_forbidden_words", "Plume de Phénix : mots interdits");
        t.add("group.potions-n-rituals.potion_stacks", "Piles de potions");
        t.add("group.potions-n-rituals.potion_duration", "Durée des potions");
        t.add("group.potions-n-rituals.imbued_effect_hit", "Nombre de coups imprégnés");
        t.add("group.potions-n-rituals.effect_combination", "Combinaison d'effets");
        t.add("group.potions-n-rituals.permanent_potion", "Potions permanentes");

        t.add("group.potions-n-rituals.misc", "Divers");
        t.add("option.potions-n-rituals.misc.pocket_dimension_width", "Largeur de la dimension de poche");
        t.add("option.potions-n-rituals.misc.pocket_dimension_length", "Longueur de la dimension de poche");
        t.add("option.potions-n-rituals.misc.pocket_dimension_height", "Hauteur de la dimension de poche");
        t.add("option.potions-n-rituals.misc.xp_command_price", "Prix en niveaux de la Plume de Phénix");
        t.add("option.potions-n-rituals.misc.gauntlet_cooldown", "Cooldown du Gantelet (ticks)");
        t.add("option.potions-n-rituals.misc.gauntlet_durability", "Durabilité du Gantelet");
        t.add("group.potions-n-rituals.gauntlet_effect_wear", "Gantelet : usure par effet");
        t.add("group.potions-n-rituals.gauntlet_effect_wear.desc", "Une ligne par effet, sous la forme effet=usure. Exemple : alchemist=8. Un effet de Minecraft s'écrit en entier : minecraft:freezing=3. Les effets absents de la liste usent le Gantelet de 1, et 0 le rend gratuit.");
        t.add("option.potions-n-rituals.misc.lightning_attractor_min_threshold", "Seuil min d'attraction de foudre (ticks)");
        t.add("option.potions-n-rituals.misc.lightning_attractor_max_threshold", "Seuil max d'attraction de foudre (ticks)");

        t.add("group.potions-n-rituals.lightning_attractor", "Attracteur de foudre");

        // Écran ModConfig — Options (ONGLET 1)
        t.add("option.potions-n-rituals.syringe.damage", "Dégâts");
        t.add("option.potions-n-rituals.syringe.durability_loss", "Perte de durabilité");
        t.add("option.potions-n-rituals.syringe.max_transfer_duration", "Durée max de transfert (ticks)");
        t.add("option.potions-n-rituals.syringe.durability", "Durabilité max");

        t.add("option.potions-n-rituals.lingering_potion_cooldown.cooldown", "Cooldown de base (ticks)");
        t.add("option.potions-n-rituals.lingering_potion_cooldown.short_cooldown", "Cooldown court (ticks)");
        t.add("option.potions-n-rituals.lingering_potion_cooldown.long_cooldown", "Cooldown long (ticks)");

        t.add("option.potions-n-rituals.splash_potion_cooldown.cooldown", "Cooldown de base (ticks)");
        t.add("option.potions-n-rituals.splash_potion_cooldown.short_cooldown", "Cooldown court (ticks)");
        t.add("option.potions-n-rituals.splash_potion_cooldown.long_cooldown", "Cooldown long (ticks)");

        t.add("option.potions-n-rituals.brewing_stand_alternative_fuel.fuel", "Unités de carburant");
        t.add("option.potions-n-rituals.potion_stacks.max_stack_size", "Taille max des piles");

        t.add("option.potions-n-rituals.potion_duration.instant", "Instantanée (ticks)");
        t.add("option.potions-n-rituals.potion_duration.very_short", "Très courte (ticks)");
        t.add("option.potions-n-rituals.potion_duration.short", "Courte (ticks)");
        t.add("option.potions-n-rituals.potion_duration.basic", "Normale (ticks)");
        t.add("option.potions-n-rituals.potion_duration.long", "Longue (ticks)");
        t.add("option.potions-n-rituals.potion_duration.infinite", "Infinie (-1 = infini)");

        t.add("option.potions-n-rituals.imbued_effect_hit.default_hit", "Coups par défaut");
        t.add("option.potions-n-rituals.imbued_effect_hit.instant_hit", "Coups pour un effet instantané");
        t.add("option.potions-n-rituals.effect_combination.max_diff", "Différence max de niveau");

        t.add("option.potions-n-rituals.permanent_potion.perm_heal", "Soin permanent");
        t.add("option.potions-n-rituals.permanent_potion.perm_speed", "Vitesse permanente");
        t.add("option.potions-n-rituals.permanent_potion.perm_strength", "Force permanente");

        // Écran ModConfig — Options (ONGLET 2)
        t.add("option.potions-n-rituals.ghost_walk.y_movement", "Mouvement vertical (Y)");
        t.add("option.potions-n-rituals.ghost_walk.movement_absorber", "Amortisseur de mouvement");
        t.add("option.potions-n-rituals.ignition.fireball_speed", "Vitesse des boules de feu");
        t.add("option.potions-n-rituals.ignition.fireball_short_cooldown", "Cooldown court des boules de feu (ticks)");
        t.add("option.potions-n-rituals.ignition.fireball_cooldown", "Cooldown des boules de feu (ticks)");
        t.add("option.potions-n-rituals.ignition.fireball_long_cooldown", "Cooldown long des boules de feu (ticks)");

        t.add("option.potions-n-rituals.vampirism.heal", "Soin de base");
        t.add("option.potions-n-rituals.vampirism.heal_per_level", "Soin par niveau");

        t.add("option.potions-n-rituals.acid.radius", "Rayon");
        t.add("option.potions-n-rituals.acid.depth", "Profondeur");
        t.add("option.potions-n-rituals.acid.radius_per_level", "Rayon par niveau");
        t.add("option.potions-n-rituals.acid.depth_per_level", "Profondeur par niveau");

        t.add("option.potions-n-rituals.freezing.radius", "Rayon");
        t.add("option.potions-n-rituals.freezing.radius_per_level", "Rayon par niveau");

        t.add("option.potions-n-rituals.giant.max_tries", "Essais max");
        t.add("option.potions-n-rituals.giant.max_tries_per_level", "Essais max par niveau");
        t.add("option.potions-n-rituals.resurrection.max_resurrections", "Nombre max de résurrections");

        t.add("option.potions-n-rituals.adhesion.horizontal_damping", "Amortissement horizontal");
        t.add("option.potions-n-rituals.adhesion.base_climb", "Vitesse d'escalade de base");
        t.add("option.potions-n-rituals.adhesion.climb_per_level", "Vitesse d'escalade par niveau");

        t.add("option.potions-n-rituals.aftermath.health_required_after", "Santé requise après coup (0-1)");

        t.add("option.potions-n-rituals.death.boss_death_damage", "Dégâts à la mort d'un boss");
        t.add("option.potions-n-rituals.death.undead_death_heal", "Soin à la mort d'un mort-vivant");
        t.add("option.potions-n-rituals.death.boss_death_backlash", "Dégats renvoyés par les boss (%)");
        t.add("option.potions-n-rituals.death.undead_death_backlash", "Dégats renvoyés par les mort-vivants (%)");
        t.add("option.potions-n-rituals.death.arrows_per_level", "Flèches trempées par niveau de chaudron");
        t.add("option.potions-n-rituals.alchemist.max_items", "Objets transformés par potion");

        t.add("option.potions-n-rituals.oblivion.inventory_forgotten_chance", "Chance de perte d'inventaire");
        t.add("option.potions-n-rituals.oblivion.teleport_max_tries", "Essais max de téléportation");

        t.add("option.potions-n-rituals.ore_sense.scan_range", "Portée du scan");
        t.add("option.potions-n-rituals.ore_sense.scan_range_per_level", "Portée du scan par niveau");
        t.add("option.potions-n-rituals.ore_sense.scan_interval", "Intervalle du scan (ticks)");
        t.add("option.potions-n-rituals.ore_sense.coal_color", "Couleur du charbon");
        t.add("option.potions-n-rituals.ore_sense.iron_color", "Couleur du fer");
        t.add("option.potions-n-rituals.ore_sense.gold_color", "Couleur de l'or");
        t.add("option.potions-n-rituals.ore_sense.diamond_color", "Couleur du diamant");
        t.add("option.potions-n-rituals.ore_sense.emerald_color", "Couleur de l'émeraude");
        t.add("option.potions-n-rituals.ore_sense.lapis_color", "Couleur du lapis-lazuli");
        t.add("option.potions-n-rituals.ore_sense.redstone_color", "Couleur de la redstone");
        t.add("option.potions-n-rituals.ore_sense.copper_color", "Couleur du cuivre");
        t.add("option.potions-n-rituals.ore_sense.ancient_debris_color", "Couleur des débris antiques");
        t.add("option.potions-n-rituals.ore_sense.quartz_color", "Couleur du quartz");
        t.add("option.potions-n-rituals.ore_sense.generic_ore_color", "Couleur des autres minerais");
        t.add("option.potions-n-rituals.ore_sense.alpha_max", "Opacité maximale (Alpha)");
        t.add("option.potions-n-rituals.ore_sense.lerp_speed", "Vitesse de transition (Lerp)");
        t.add("option.potions-n-rituals.ore_sense.thickness", "Épaisseur du contour");

        t.add("option.potions-n-rituals.photosynthesis.food", "Nourriture fournie");
        t.add("option.potions-n-rituals.photosynthesis.base_saturation", "Saturation de base");
        t.add("option.potions-n-rituals.photosynthesis.saturation_per_level", "Saturation par niveau");

        t.add("option.potions-n-rituals.resonance.radius", "Rayon");
        t.add("option.potions-n-rituals.resonance.radius_per_level", "Rayon par niveau");
        t.add("option.potions-n-rituals.resonance.orbit_points", "Points d'orbite");
        t.add("option.potions-n-rituals.resonance.pulse_points", "Points d'impulsion");
        t.add("option.potions-n-rituals.resonance.scale_orbit", "Échelle de l'orbite");
        t.add("option.potions-n-rituals.resonance.scale_pulse", "Échelle de l'impulsion");
        t.add("option.potions-n-rituals.resonance.pulse_period", "Période d'impulsion");
        t.add("option.potions-n-rituals.resonance.orbit_speed_base", "Vitesse d'orbite de base");

        t.add("option.potions-n-rituals.rust.damage", "Dégâts de rouille");
        t.add("option.potions-n-rituals.rust.min_damage", "Dégâts minimums");

        t.add("option.potions-n-rituals.saturation.base", "Saturation de base");
        t.add("option.potions-n-rituals.saturation.per_level", "Saturation par niveau");

        t.add("option.potions-n-rituals.thorns.base", "Dégâts d'épines de base");
        t.add("option.potions-n-rituals.thorns.per_level", "Dégâts d'épines par niveau");

        t.add("option.potions-n-rituals.unstable.effect_seconds", "Durée de l'effet (secondes)");
        t.add("option.potions-n-rituals.unstable.effect_seconds_per_level", "Durée de l'effet par niveau");
        t.add("option.potions-n-rituals.unstable.explosion_power", "Puissance de l'explosion");
        t.add("option.potions-n-rituals.unstable.explosion_power_per_level", "Puissance de l'explosion par niveau");
        t.add("option.potions-n-rituals.unstable.explosion_chance", "Chance d'explosion");
        t.add("option.potions-n-rituals.unstable.explosion_chance_per_level", "Chance d'explosion par niveau");

        t.add("option.potions-n-rituals.reactivation.duration", "Multiplicateur de durée");
        t.add("option.potions-n-rituals.reactivation.duration_per_level", "Multiplicateur ajouté par niveau");
        t.add("option.potions-n-rituals.reactivation.max_duration", "Durée maximale atteinte (ticks)");
        t.add("option.potions-n-rituals.infinity.max_health_lost", "Vie max perdue par effet");

        t.add("option.potions-n-rituals.pregnancy.duration", "Durée de grossesse (ticks)");
        t.add("option.potions-n-rituals.pregnancy.max_distance", "Distance maximale");

        t.add("option.potions-n-rituals.clumsiness.drop_percentage", "Pourcentage de chance de lâcher");

        t.add("option.potions-n-rituals.cold.min_cough_time", "Temps de toux minimum");
        t.add("option.potions-n-rituals.cold.max_cough_time", "Temps de toux maximum");

        t.add("option.potions-n-rituals.empathy.damage", "Dégâts");
        t.add("option.potions-n-rituals.empathy.damage_per_level", "Dégâts par niveau");

        t.add("option.potions-n-rituals.hydrophobia.damage", "Dégâts");
        t.add("option.potions-n-rituals.hydrophobia.damage_per_level", "Dégâts par niveau");
        t.add("option.potions-n-rituals.hydrophobia.potion_damage", "Dégâts des potions");
        t.add("option.potions-n-rituals.hydrophobia.potion_damage_per_level", "Dégâts des potions par niveau");

        t.add("option.potions-n-rituals.magnetism.range", "Portée");
        t.add("option.potions-n-rituals.magnetism.range_per_level", "Portée par niveau");
        t.add("option.potions-n-rituals.magnetism.pull_strength", "Force d'attraction");

        t.add("option.potions-n-rituals.bouncing.restitution", "Force du rebond");
        t.add("option.potions-n-rituals.love.follow_range", "Distance à laquelle un mob vous suit");
        t.add("option.potions-n-rituals.love.follow_speed", "Vitesse du mob qui vous suit");
        t.add("option.potions-n-rituals.weight.water_gravity", "Gravité ajoutée dans l'eau");
        t.add("option.potions-n-rituals.echolocation.range", "Portée");
        t.add("option.potions-n-rituals.echolocation.range_per_level", "Portée par niveau");
        t.add("option.potions-n-rituals.echolocation.interval", "Intervalle entre les ondes (ticks)");
        t.add("option.potions-n-rituals.echolocation.reveal_duration", "Durée de révélation (ticks)");

        t.add("option.potions-n-rituals.zombie_contagion.duration", "Durée (ticks)");
        t.add("option.potions-n-rituals.reality_check.max_slowdown", "Ralentissement max");

        // Écran ModConfig — Options des effets actifs (ONGLET 3)
        t.add("option.potions-n-rituals.active_effect.medusa_range", "Portée de Méduse");
        t.add("option.potions-n-rituals.active_effect.medusa_range_per_level", "Portée de Méduse par niveau");
        t.add("option.potions-n-rituals.active_effect.medusa_short_cooldown", "Cooldown court de Méduse (ticks)");
        t.add("option.potions-n-rituals.active_effect.medusa_cooldown", "Cooldown de Méduse (ticks)");
        t.add("option.potions-n-rituals.active_effect.medusa_long_cooldown", "Cooldown long de Méduse (ticks)");
        t.add("option.potions-n-rituals.active_effect.teleport_range", "Portée de téléportation");
        t.add("option.potions-n-rituals.active_effect.teleport_range_per_level", "Portée de téléportation par niveau");
        t.add("option.potions-n-rituals.active_effect.teleport_short_cooldown", "Cooldown court téléportation (ticks)");
        t.add("option.potions-n-rituals.active_effect.teleport_cooldown", "Cooldown téléportation (ticks)");
        t.add("option.potions-n-rituals.active_effect.teleport_long_cooldown", "Cooldown long téléportation (ticks)");
        t.add("option.potions-n-rituals.active_effect.zeus_range", "Portée de Zeus");
        t.add("option.potions-n-rituals.active_effect.zeus_range_per_level", "Portée de Zeus par niveau");
        t.add("option.potions-n-rituals.active_effect.zeus_short_cooldown", "Cooldown court de Zeus (ticks)");
        t.add("option.potions-n-rituals.active_effect.zeus_cooldown", "Cooldown de Zeus (ticks)");
        t.add("option.potions-n-rituals.active_effect.zeus_long_cooldown", "Cooldown long de Zeus (ticks)");
        t.add("option.potions-n-rituals.active_effect.warden_echo_range", "Portée horizontale de l'attaque sonique");
        t.add("option.potions-n-rituals.active_effect.warden_echo_vertical_range", "Portée verticale de l'attaque sonique");
        t.add("option.potions-n-rituals.active_effect.warden_echo_damage", "Dégâts de l'attaque sonique");
        t.add("option.potions-n-rituals.active_effect.warden_echo_short_cooldown", "Cooldown court de l'attaque sonique (ticks)");
        t.add("option.potions-n-rituals.active_effect.warden_echo_cooldown", "Cooldown de l'attaque sonique (ticks)");
        t.add("option.potions-n-rituals.active_effect.warden_echo_long_cooldown", "Cooldown long de l'attaque sonique (ticks)");
        generateAgingConfig(t, true);
        generateMiasmaConfig(t, true);
    }

    public static void generateConfigEnUsTranslations(TranslationBuilder t) {
        // ModConfig Screen — Title & Tabs
        t.add("title.potions-n-rituals.config", "Potions & Rituals");
        t.add("category.potions-n-rituals.potions_and_items", "Potions & Items");
        t.add("category.potions-n-rituals.mob_effects", "Mob Effects");
        t.add("category.potions-n-rituals.active_effects", "Active Effects");

        // ModConfig Screen — Option Groups
        t.add("group.potions-n-rituals.lingering_potion_cooldown", "Lingering Potion Cooldown");
        t.add("group.potions-n-rituals.splash_potion_cooldown", "Splash Potion Cooldown");
        t.add("group.potions-n-rituals.breakable_potion", "Breakable Potions");
        t.add("group.potions-n-rituals.breakable_blocked_effects", "Breakable Potions: blocked effects");
        t.add("option.potions-n-rituals.breakable_potion.cooldown", "Cooldown Between Breaks (ticks)");
        t.add("option.potions-n-rituals.breakable_potion.short_cooldown", "Cooldown With Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.breakable_potion.long_cooldown", "Cooldown With Long Cooldown (ticks)");
        t.add("option.potions-n-rituals.breakable_potion.stack", "Max Stack Size (restart required)");
        t.add("option.potions-n-rituals.breakable_potion.duration_scale", "Share Of Duration Kept (restart required)");
        t.add("option.potions-n-rituals.breakable_potion.min_damage", "Minimum Damage To Break (health points)");
        t.add("group.potions-n-rituals.brewing_stand_alternative_fuel", "Brewing Stand Alternative Fuel");
        t.add("group.potions-n-rituals.quill_forbidden_commands", "Phoenix Quill: forbidden commands");
        t.add("group.potions-n-rituals.quill_forbidden_words", "Phoenix Quill: forbidden words");
        t.add("group.potions-n-rituals.potion_stacks", "Potion Stacks");
        t.add("group.potions-n-rituals.potion_duration", "Potion duration");
        t.add("group.potions-n-rituals.imbued_effect_hit", "Imbued Effect Hit");
        t.add("group.potions-n-rituals.effect_combination", "Effect Combination");
        t.add("group.potions-n-rituals.permanent_potion", "Permanent Potion");

        t.add("group.potions-n-rituals.misc", "Miscellaneous");
        t.add("option.potions-n-rituals.misc.pocket_dimension_width", "Pocket Dimension Width");
        t.add("option.potions-n-rituals.misc.pocket_dimension_length", "Pocket Dimension Length");
        t.add("option.potions-n-rituals.misc.pocket_dimension_height", "Pocket Dimension Height");
        t.add("option.potions-n-rituals.misc.xp_command_price", "Phoenix Quill Price (levels)");
        t.add("option.potions-n-rituals.misc.gauntlet_cooldown", "Gauntlet Cooldown (ticks)");
        t.add("option.potions-n-rituals.misc.gauntlet_durability", "Gauntlet Durability");
        t.add("group.potions-n-rituals.gauntlet_effect_wear", "Gauntlet: wear per effect");
        t.add("group.potions-n-rituals.gauntlet_effect_wear.desc", "One line per effect, written as effect=wear. Example: alchemist=8. Write Minecraft effects in full: minecraft:freezing=3. Effects missing from the list wear the Gauntlet by 1, and 0 makes them free.");
        t.add("option.potions-n-rituals.misc.lightning_attractor_min_threshold", "Min Lightning Attractor Threshold (ticks)");
        t.add("option.potions-n-rituals.misc.lightning_attractor_max_threshold", "Max Lightning Attractor Threshold (ticks)");

        t.add("group.potions-n-rituals.lightning_attractor", "Lightning Attractor");

        // ModConfig Screen — Options (TAB 1)
        t.add("option.potions-n-rituals.syringe.damage", "Damage");
        t.add("option.potions-n-rituals.syringe.durability_loss", "Durability Loss");
        t.add("option.potions-n-rituals.syringe.max_transfer_duration", "Max Transfer Duration (ticks)");
        t.add("option.potions-n-rituals.syringe.durability", "Durability");

        t.add("option.potions-n-rituals.lingering_potion_cooldown.cooldown", "Cooldown (ticks)");
        t.add("option.potions-n-rituals.lingering_potion_cooldown.short_cooldown", "Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.lingering_potion_cooldown.long_cooldown", "Long Cooldown (ticks)");

        t.add("option.potions-n-rituals.splash_potion_cooldown.cooldown", "Cooldown (ticks)");
        t.add("option.potions-n-rituals.splash_potion_cooldown.short_cooldown", "Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.splash_potion_cooldown.long_cooldown", "Long Cooldown (ticks)");

        t.add("option.potions-n-rituals.brewing_stand_alternative_fuel.fuel", "Fuel");
        t.add("option.potions-n-rituals.potion_stacks.max_stack_size", "Max Stack Size");

        t.add("option.potions-n-rituals.potion_duration.instant", "Instant (ticks)");
        t.add("option.potions-n-rituals.potion_duration.very_short", "Very Short (ticks)");
        t.add("option.potions-n-rituals.potion_duration.short", "Short (ticks)");
        t.add("option.potions-n-rituals.potion_duration.basic", "Basic (ticks)");
        t.add("option.potions-n-rituals.potion_duration.long", "Long (ticks)");
        t.add("option.potions-n-rituals.potion_duration.infinite", "Infinite (-1 = inf)");

        t.add("option.potions-n-rituals.imbued_effect_hit.default_hit", "Default Hit");
        t.add("option.potions-n-rituals.imbued_effect_hit.instant_hit", "Hits For Instant Effects");
        t.add("option.potions-n-rituals.effect_combination.max_diff", "Max Diff");

        t.add("option.potions-n-rituals.permanent_potion.perm_heal", "Perm Heal");
        t.add("option.potions-n-rituals.permanent_potion.perm_speed", "Perm Speed");
        t.add("option.potions-n-rituals.permanent_potion.perm_strength", "Perm Strength");

        // ModConfig Screen — Options (TAB 2)
        t.add("option.potions-n-rituals.ghost_walk.y_movement", "Y Movement");
        t.add("option.potions-n-rituals.ghost_walk.movement_absorber", "Movement Absorber");
        t.add("option.potions-n-rituals.ignition.fireball_speed", "Fireball Speed");
        t.add("option.potions-n-rituals.ignition.fireball_short_cooldown", "Fireball Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.ignition.fireball_cooldown", "Fireball Cooldown (ticks)");
        t.add("option.potions-n-rituals.ignition.fireball_long_cooldown", "Fireball Long Cooldown (ticks)");

        t.add("option.potions-n-rituals.vampirism.heal", "Heal");
        t.add("option.potions-n-rituals.vampirism.heal_per_level", "Heal Per Level");

        t.add("option.potions-n-rituals.acid.radius", "Radius");
        t.add("option.potions-n-rituals.acid.depth", "Depth");
        t.add("option.potions-n-rituals.acid.radius_per_level", "Radius Per Level");
        t.add("option.potions-n-rituals.acid.depth_per_level", "Depth Per Level");

        t.add("option.potions-n-rituals.freezing.radius", "Radius");
        t.add("option.potions-n-rituals.freezing.radius_per_level", "Radius Per Level");

        t.add("option.potions-n-rituals.giant.max_tries", "Max Tries");
        t.add("option.potions-n-rituals.giant.max_tries_per_level", "Max Tries Per Level");
        t.add("option.potions-n-rituals.resurrection.max_resurrections", "Max Resurrections");

        t.add("option.potions-n-rituals.adhesion.horizontal_damping", "Horizontal Damping");
        t.add("option.potions-n-rituals.adhesion.base_climb", "Base Climb");
        t.add("option.potions-n-rituals.adhesion.climb_per_level", "Climb Per Level");

        t.add("option.potions-n-rituals.aftermath.health_required_after", "Health Required After (0-1)");

        t.add("option.potions-n-rituals.death.boss_death_damage", "Boss Death Damage");
        t.add("option.potions-n-rituals.death.undead_death_heal", "Undead Death Heal");
        t.add("option.potions-n-rituals.death.boss_death_backlash", "Boss Death Backlash");
        t.add("option.potions-n-rituals.death.undead_death_backlash", "Undead Death Backlash");
        t.add("option.potions-n-rituals.death.arrows_per_level", "Arrows Dipped Per Cauldron Level");
        t.add("option.potions-n-rituals.alchemist.max_items", "Items Turned Per Potion");

        t.add("option.potions-n-rituals.oblivion.inventory_forgotten_chance", "Inventory Forgotten Chance");
        t.add("option.potions-n-rituals.oblivion.teleport_max_tries", "Teleport Max Tries");

        t.add("option.potions-n-rituals.ore_sense.scan_range", "Scan Range");
        t.add("option.potions-n-rituals.ore_sense.scan_range_per_level", "Scan Range Per Level");
        t.add("option.potions-n-rituals.ore_sense.scan_interval", "Scan Interval (ticks)");
        t.add("option.potions-n-rituals.ore_sense.coal_color", "Coal Color");
        t.add("option.potions-n-rituals.ore_sense.iron_color", "Iron Color");
        t.add("option.potions-n-rituals.ore_sense.gold_color", "Gold Color");
        t.add("option.potions-n-rituals.ore_sense.diamond_color", "Diamond Color");
        t.add("option.potions-n-rituals.ore_sense.emerald_color", "Emerald Color");
        t.add("option.potions-n-rituals.ore_sense.lapis_color", "Lapis Color");
        t.add("option.potions-n-rituals.ore_sense.redstone_color", "Redstone Color");
        t.add("option.potions-n-rituals.ore_sense.copper_color", "Copper Color");
        t.add("option.potions-n-rituals.ore_sense.ancient_debris_color", "Ancient Debris Color");
        t.add("option.potions-n-rituals.ore_sense.quartz_color", "Quartz Color");
        t.add("option.potions-n-rituals.ore_sense.generic_ore_color", "Generic Ore Color");
        t.add("option.potions-n-rituals.ore_sense.alpha_max", "Alpha Max");
        t.add("option.potions-n-rituals.ore_sense.lerp_speed", "Lerp Speed");
        t.add("option.potions-n-rituals.ore_sense.thickness", "Thickness");

        t.add("option.potions-n-rituals.photosynthesis.food", "Food");
        t.add("option.potions-n-rituals.photosynthesis.base_saturation", "Base Saturation");
        t.add("option.potions-n-rituals.photosynthesis.saturation_per_level", "Saturation Per Level");

        t.add("option.potions-n-rituals.resonance.radius", "Radius");
        t.add("option.potions-n-rituals.resonance.radius_per_level", "Radius Per Level");
        t.add("option.potions-n-rituals.resonance.orbit_points", "Orbit Points");
        t.add("option.potions-n-rituals.resonance.pulse_points", "Pulse Points");
        t.add("option.potions-n-rituals.resonance.scale_orbit", "Scale Orbit");
        t.add("option.potions-n-rituals.resonance.scale_pulse", "Scale Pulse");
        t.add("option.potions-n-rituals.resonance.pulse_period", "Pulse Period");
        t.add("option.potions-n-rituals.resonance.orbit_speed_base", "Orbit Speed Base");

        t.add("option.potions-n-rituals.rust.damage", "Damage");
        t.add("option.potions-n-rituals.rust.min_damage", "Min Damage");

        t.add("option.potions-n-rituals.saturation.base", "Base");
        t.add("option.potions-n-rituals.saturation.per_level", "Per Level");

        t.add("option.potions-n-rituals.thorns.base", "Base");
        t.add("option.potions-n-rituals.thorns.per_level", "Per Level");

        t.add("option.potions-n-rituals.unstable.effect_seconds", "Effect Seconds");
        t.add("option.potions-n-rituals.unstable.effect_seconds_per_level", "Effect Seconds Per Level");
        t.add("option.potions-n-rituals.unstable.explosion_power", "Explosion Power");
        t.add("option.potions-n-rituals.unstable.explosion_power_per_level", "Explosion Power Per Level");
        t.add("option.potions-n-rituals.unstable.explosion_chance", "Explosion Chance");
        t.add("option.potions-n-rituals.unstable.explosion_chance_per_level", "Explosion Chance Per Level");

        t.add("option.potions-n-rituals.reactivation.duration", "Duration Multiplier");
        t.add("option.potions-n-rituals.reactivation.duration_per_level", "Multiplier Added Per Level");
        t.add("option.potions-n-rituals.reactivation.max_duration", "Maximum Duration Reached (ticks)");
        t.add("option.potions-n-rituals.infinity.max_health_lost", "Max Health Lost Per Effect");

        t.add("option.potions-n-rituals.pregnancy.duration", "Duration (ticks)");
        t.add("option.potions-n-rituals.pregnancy.max_distance", "Max Distance");

        t.add("option.potions-n-rituals.clumsiness.drop_percentage", "Drop Percentage");

        t.add("option.potions-n-rituals.cold.min_cough_time", "Min Cough Time");
        t.add("option.potions-n-rituals.cold.max_cough_time", "Max Cough Time");

        t.add("option.potions-n-rituals.empathy.damage", "Damage");
        t.add("option.potions-n-rituals.empathy.damage_per_level", "Damage Per Level");

        t.add("option.potions-n-rituals.hydrophobia.damage", "Damage");
        t.add("option.potions-n-rituals.hydrophobia.damage_per_level", "Damage Per Level");
        t.add("option.potions-n-rituals.hydrophobia.potion_damage", "Potion Damage");
        t.add("option.potions-n-rituals.hydrophobia.potion_damage_per_level", "Potion Damage Per Level");

        t.add("option.potions-n-rituals.magnetism.range", "Range");
        t.add("option.potions-n-rituals.magnetism.range_per_level", "Range Per Level");
        t.add("option.potions-n-rituals.magnetism.pull_strength", "Pull Strength");

        t.add("option.potions-n-rituals.bouncing.restitution", "Bounce Strength");
        t.add("option.potions-n-rituals.love.follow_range", "Mob Follow Range");
        t.add("option.potions-n-rituals.love.follow_speed", "Mob Follow Speed");
        t.add("option.potions-n-rituals.weight.water_gravity", "Added Gravity in Water");
        t.add("option.potions-n-rituals.echolocation.range", "Range");
        t.add("option.potions-n-rituals.echolocation.range_per_level", "Range Per Level");
        t.add("option.potions-n-rituals.echolocation.interval", "Pulse Interval (ticks)");
        t.add("option.potions-n-rituals.echolocation.reveal_duration", "Reveal Duration (ticks)");

        t.add("option.potions-n-rituals.zombie_contagion.duration", "Duration (ticks)");
        t.add("option.potions-n-rituals.reality_check.max_slowdown", "Max Slowdown");

        // ModConfig Screen — Active Effect Options (TAB 3)
        t.add("option.potions-n-rituals.active_effect.medusa_range", "Medusa Range");
        t.add("option.potions-n-rituals.active_effect.medusa_range_per_level", "Medusa Range Per Level");
        t.add("option.potions-n-rituals.active_effect.medusa_short_cooldown", "Medusa Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.medusa_cooldown", "Medusa Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.medusa_long_cooldown", "Medusa Long Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.teleport_range", "Teleport Range");
        t.add("option.potions-n-rituals.active_effect.teleport_range_per_level", "Teleport Range Per Level");
        t.add("option.potions-n-rituals.active_effect.teleport_short_cooldown", "Teleport Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.teleport_cooldown", "Teleport Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.teleport_long_cooldown", "Teleport Long Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.zeus_range", "Zeus Range");
        t.add("option.potions-n-rituals.active_effect.zeus_range_per_level", "Zeus Range Per Level");
        t.add("option.potions-n-rituals.active_effect.zeus_short_cooldown", "Zeus Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.zeus_cooldown", "Zeus Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.zeus_long_cooldown", "Zeus Long Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.warden_echo_range", "Sonic Boom Horizontal Range");
        t.add("option.potions-n-rituals.active_effect.warden_echo_vertical_range", "Sonic Boom Vertical Range");
        t.add("option.potions-n-rituals.active_effect.warden_echo_damage", "Sonic Boom Damage");
        t.add("option.potions-n-rituals.active_effect.warden_echo_short_cooldown", "Sonic Boom Short Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.warden_echo_cooldown", "Sonic Boom Cooldown (ticks)");
        t.add("option.potions-n-rituals.active_effect.warden_echo_long_cooldown", "Sonic Boom Long Cooldown (ticks)");
        generateAgingConfig(t, false);
        generateMiasmaConfig(t, false);
    }

    /** Textes de l'onglet « Miasme » : {français, anglais} pour chaque clé. */
    private static void generateMiasmaConfig(TranslationBuilder t, boolean french) {
        String[][] entries = {
                {"category.potions-n-rituals.miasma", "Miasme", "Miasma"},

                {"group.potions-n-rituals.miasma.general", "Général", "General"},
                {"group.potions-n-rituals.miasma.deposit", "Dépôt Miasmatique", "Miasmatic Residue"},
                {"group.potions-n-rituals.miasma.potions", "Potions & Élixirs", "Potions & Elixirs"},
                {"group.potions-n-rituals.miasma.stages", "Paliers", "Stages"},
                {"group.potions-n-rituals.miasma.remedies", "Dissipation & Remèdes", "Decay & Remedies"},

                {"option.potions-n-rituals.miasma.enabled", "Miasme activé", "Miasma enabled"},

                {"option.potions-n-rituals.miasma.border_opacity", "Opacité de la bordure d'écran (0 à 1)", "Screen border opacity (0 to 1)"},
                {"option.potions-n-rituals.miasma.deposit_chance", "Chance d'apparition par distillation ou mélange", "Spawn chance per brew or mix"},
                {"option.potions-n-rituals.miasma.deposit_radius", "Rayon d'apparition (blocs)", "Spawn radius (blocks)"},
                {"option.potions-n-rituals.miasma.deposit_max_layers", "Couches maximum par dépôt (1 à 8)", "Max layers per deposit (1 to 8)"},
                {"option.potions-n-rituals.miasma.exposure_per_second", "Miasme par seconde à proximité (%)", "Miasma per second nearby (%)"},
                {"option.potions-n-rituals.miasma.exposure_radius", "Rayon de contamination (blocs)", "Exposure radius (blocks)"},
                {"option.potions-n-rituals.miasma.burst_min", "Miasme minimum en le cassant (%)", "Minimum miasma when broken (%)"},
                {"option.potions-n-rituals.miasma.burst_max", "Miasme maximum en le cassant (%)", "Maximum miasma when broken (%)"},
                {"option.potions-n-rituals.miasma.burst_radius", "Rayon du nuage quand on casse un dépôt (blocs)", "Cloud radius when breaking a deposit (blocks)"},
                {"option.potions-n-rituals.miasma.wither_delay", "Délai avant flétrissement (ticks)", "Delay before withering (ticks)"},
                {"option.potions-n-rituals.miasma.wither_interval", "Intervalle entre deux flétrissements (ticks)", "Interval between witherings (ticks)"},
                {"option.potions-n-rituals.miasma.wither_radius", "Rayon de flétrissement (blocs)", "Withering radius (blocks)"},
                {"option.potions-n-rituals.miasma.wither_rose_chance", "Chance qu'une fleur devienne une rose du Wither", "Chance for a flower to become a Wither Rose"},

                {"option.potions-n-rituals.miasma.potion_per_tick", "Miasme par tick d'effet (%)", "Miasma per effect tick (%)"},
                {"option.potions-n-rituals.miasma.potion_per_level", "Miasme par niveau d'amplification (%)", "Miasma per amplifier level (%)"},
                {"option.potions-n-rituals.miasma.elixir_min", "Miasme minimum d'un élixir permanent (%)", "Minimum miasma of a permanent elixir (%)"},
                {"option.potions-n-rituals.miasma.elixir_max", "Miasme maximum d'un élixir permanent (%)", "Maximum miasma of a permanent elixir (%)"},

                {"option.potions-n-rituals.miasma.irritation_threshold", "Seuil d'Irritation (%)", "Irritation threshold (%)"},
                {"option.potions-n-rituals.miasma.intoxication_threshold", "Seuil d'Intoxication (%)", "Intoxication threshold (%)"},
                {"option.potions-n-rituals.miasma.poisoning_threshold", "Seuil d'Empoisonnement (%)", "Poisoning threshold (%)"},
                {"option.potions-n-rituals.miasma.overdose_threshold", "Seuil d'Overdose (%)", "Overdose threshold (%)"},
                {"option.potions-n-rituals.miasma.regen_multiplier", "Régénération naturelle conservée dès l'Irritation", "Natural regeneration kept from Irritation"},

                {"option.potions-n-rituals.miasma.decay_amount", "Miasme dissipé par intervalle (%)", "Miasma lost per interval (%)"},
                {"option.potions-n-rituals.miasma.decay_interval", "Intervalle de dissipation (ticks)", "Decay interval (ticks)"},
                {"option.potions-n-rituals.miasma.milk_reduction", "Miasme retiré par un Seau de lait (%)", "Miasma removed by a Milk Bucket (%)"},
                {"option.potions-n-rituals.miasma.purification_reduction", "Miasme retiré par Purification (%)", "Miasma removed by Purification (%)"},
                {"option.potions-n-rituals.miasma.purification_threshold", "Purification : taux minimum pour agir (%)", "Purification: minimum level to work (%)"},
        };
        for (String[] entry : entries)
            t.add(entry[0], french ? entry[1] : entry[2]);
    }

    /** Textes de l'onglet « Vieillissement » : {français, anglais} pour chaque clé. */
    private static void generateAgingConfig(TranslationBuilder t, boolean french) {
        String[][] entries = {
                {"category.potions-n-rituals.aging", "Vieillissement", "Aging"},

                {"group.potions-n-rituals.aging.general", "Général", "General"},
                {"group.potions-n-rituals.aging.stages", "Effets des tranches d'âge", "Stage effects"},
                {"group.potions-n-rituals.aging.death", "Mort de vieillesse", "Death of old age"},
                {"group.potions-n-rituals.aging.accelerators", "Accélérateurs", "Accelerators"},
                {"group.potions-n-rituals.aging.transfusion", "Transfusion", "Transfusion"},
                {"group.potions-n-rituals.aging.potions", "Sénescence & Rajeunissement", "Senescence & Rejuvenation"},
                {"group.potions-n-rituals.aging.horcrux", "Horcruxes", "Horcruxes"},

                {"option.potions-n-rituals.aging.enabled", "Vieillissement activé", "Aging enabled"},
                {"option.potions-n-rituals.aging.youth_duration", "Durée de la Jeunesse (ticks d'âge)", "Youth duration (age ticks)"},
                {"option.potions-n-rituals.aging.adult_duration", "Durée de l'Âge adulte (ticks d'âge)", "Adulthood duration (age ticks)"},
                {"option.potions-n-rituals.aging.mature_duration", "Durée de l'Âge mûr (ticks d'âge)", "Maturity duration (age ticks)"},
                {"option.potions-n-rituals.aging.senescence_duration", "Durée de la Sénescence (ticks d'âge)", "Senescence duration (age ticks)"},
                {"option.potions-n-rituals.aging.youth_speed", "Vitesse vieillissement : Jeunesse", "Aging speed: Youth"},
                {"option.potions-n-rituals.aging.adult_speed", "Vitesse vieillissement : Âge adulte", "Aging speed: Adulthood"},
                {"option.potions-n-rituals.aging.mature_speed", "Vitesse vieillissement : Âge mûr", "Aging speed: Maturity"},
                {"option.potions-n-rituals.aging.senescence_speed", "Vitesse vieillissement : Sénescence", "Aging speed: Senescence"},

                {"option.potions-n-rituals.aging.youth_xp_multiplier", "Multiplicateur d'XP : Jeunesse", "XP multiplier: Youth"},
                {"option.potions-n-rituals.aging.mature_xp_multiplier", "Multiplicateur d'XP : Âge mûr", "XP multiplier: Maturity"},
                {"option.potions-n-rituals.aging.senescence_xp_multiplier", "Multiplicateur d'XP : Sénescence", "XP multiplier: Senescence"},
                {"option.potions-n-rituals.aging.mature_potion_multiplier", "Durée des effets bénéfiques : Âge mûr", "Beneficial effect duration: Maturity"},
                {"option.potions-n-rituals.aging.senescence_potion_multiplier", "Durée des effets bénéfiques : Sénescence", "Beneficial effect duration: Senescence"},
                {"option.potions-n-rituals.aging.mature_health_penalty", "Vie perdue : Âge mûr (points)", "Health lost: Maturity (points)"},
                {"option.potions-n-rituals.aging.senescence_health_penalty", "Vie perdue : Sénescence (points)", "Health lost: Senescence (points)"},

                {"option.potions-n-rituals.aging.old_age_death_chance", "Chance de mourir de vieillesse", "Chance of dying of old age"},
                {"option.potions-n-rituals.aging.old_age_check_interval", "Intervalle entre deux jets (ticks)", "Interval between rolls (ticks)"},

                {"option.potions-n-rituals.aging.potion_dose_threshold", "Potions tolérées avant vieillissement", "Potions tolerated before aging"},
                {"option.potions-n-rituals.aging.potion_dose_decay_ticks", "Temps pour éliminer une potion (ticks)", "Time to clear one potion (ticks)"},
                {"option.potions-n-rituals.aging.potion_overdose_penalty", "Vieillissement par potion en trop (ticks d'âge)", "Aging per extra potion (age ticks)"},
                {"option.potions-n-rituals.aging.combat_death_penalty", "Vieillissement par mort au combat (ticks d'âge)", "Aging per combat death (age ticks)"},
                {"option.potions-n-rituals.aging.quill_penalty", "Vieillissement par usage de la Plume (ticks d'âge)", "Aging per Quill use (age ticks)"},
                {"option.potions-n-rituals.aging.ritual_penalty", "Vieillissement par grand rituel (ticks d'âge)", "Aging per great ritual (age ticks)"},

                {"option.potions-n-rituals.aging.transfusion_rejuvenation", "Rajeunissement par transfusion (ticks d'âge)", "Rejuvenation per transfusion (age ticks)"},
                {"option.potions-n-rituals.aging.transfusion_cooldown", "Délai entre deux transfusions (ticks)", "Delay between two transfusions (ticks)"},
                {"option.potions-n-rituals.aging.transfusion_paranoia_duration", "Durée de la Paranoïa (ticks)", "Paranoia duration (ticks)"},
                {"option.potions-n-rituals.aging.transfusion_nausea_chance", "Chance de Nausée", "Nausea chance"},

                {"option.potions-n-rituals.aging.senescence_age_per_second", "Sénescence : vieillissement par seconde", "Senescence: aging per second"},
                {"option.potions-n-rituals.aging.senescence_age_per_level", "Sénescence : vieillissement par niveau", "Senescence: aging per level"},
                {"option.potions-n-rituals.aging.rejuvenation_age_per_second", "Rajeunissement : rajeunissement par seconde", "Rejuvenation: rejuvenation per second"},
                {"option.potions-n-rituals.aging.rejuvenation_age_per_level", "Rajeunissement : rajeunissement par niveau", "Rejuvenation: rejuvenation per level"},
                {"option.potions-n-rituals.aging.senescence_radius", "Rayon de la pierre de Sénescence", "Senescence stone radius"},
                {"option.potions-n-rituals.aging.senescence_radius_per_level", "Rayon de la pierre par niveau", "Stone radius per level"},

                {"option.potions-n-rituals.aging.horcrux_backlash_damage", "Dégâts du contrecoup d'un Horcruxe", "Horcrux backlash damage"},
        };
        for (String[] entry : entries)
            t.add(entry[0], french ? entry[1] : entry[2]);
    }
}
