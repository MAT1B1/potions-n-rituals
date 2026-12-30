package com.matibi.potionsnrituals.datagen.language;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModFrenchLanguageProvider extends FabricLanguageProvider {

    private final Map<String, String> additionalTranslations;
    private TranslationBuilder t;

    public ModFrenchLanguageProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        this(dataOutput, registryLookup, Map.of());
    }

    public ModFrenchLanguageProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup, Map<String, String> additionalTranslations) {
        super(dataOutput, "fr_fr", registryLookup);
        this.additionalTranslations = additionalTranslations;
    }

    @Override
    public void generateTranslations(HolderLookup.@NonNull Provider wrapperLookup, @NonNull TranslationBuilder t_p) {
        t = t_p;
        generateVanillaEffects();
        generateModEffects();
        generateItems();
        generateBlocks();
        generateAdvancements();
        generateMisc();

        ModBookLanguageHelper.generateBookFrFrTranslations(t);
        ModConfigLanguageHelper.generate(t, true);

        this.additionalTranslations.forEach(t::add);
    }

    private void generateVanillaEffects() {
        registerVanilla("levitation", "de Lévitation");
        registerVanilla("glowing", "de Surbrillance");
        registerVanilla("darkness", "de Obscurité");
        registerVanilla("haste", "de Célérité");
        registerVanilla("mining_fatigue", "de Fatigue de minage");

        t.add("item.minecraft.potion.effect.alcohol", "Alcool");
        t.add("item.minecraft.splash_potion.effect.alcohol", "Alcool jetable");
        t.add("item.minecraft.lingering_potion.effect.alcohol", "Alcool persistant");
        t.add("item.minecraft.tipped_arrow.effect.alcohol", "Flèche d'Alcool");
    }

    private void generateModEffects() {
        register("saturation", "Saturation");
        register("long_leg", "Grandes jambes");
        register("liquid_walker", "Marche sur liquide");
        register("ore_sense", "Détection de minerais");
        register("resonance", "Résonance");
        register("reactivation", "Réactivation");
        register("purification", "Purification");
        register("teleportation", "Téléportation");
        register("thorns", "Épines", "d'Épines");
        register("brainwashing", "Lavage de cerveau");
        register("death", "Mort");
        register("double_health", "Double vie");
        register("infinity", "Infinité", "d'Infinité");
        register("long_cooldown", "Cooldown allongé");
        register("short_cooldown", "Cooldown réduit");
        register("love", "Amour", "d'Amour");
        register("masking", "Voile d'oubli");
        register("unstable", "Instable", "Instable");
        register("vampirism", "Vampirisme");
        register("stun", "Étourdissement", "d'Étourdissement");
        register("no_interaction", "Mains liées");
        register("aftermath", "Contrecoup");
        register("berserk", "Berserk");
        register("ghost_walk", "Marche spectrale");
        register("dwarf", "Nanisme");
        registerWithAlchemicalStone("photosynthesis", "Photosynthèse");
        register("pregnant", "Enceinte", "d'Enceinte");
        t.add("effect.potions-n-rituals.pregnant.childless", "Fausse couche");
        register("oblivion", "Oubli", "d'Oubli");
        register("adhesion", "Adhésion", "d'Adhésion");
        register("rust", "Rouille");
        register("xp_boost", "Boost d'XP");
        register("xp_life", "Vie d'XP");
        register("zeus", "Bénédiction de Zeus");
        register("medusa", "Bénédiction de Méduse");
        register("chronos", "Bénédiction de Chronos");
        register("midas", "Bénédiction de Midas");
        register("xp_reduction", "Réduction d'XP");
        register("clumsiness", "Maladresse");
        register("cold", "Rhume");
        register("asthma", "Asthme", "d'Asthme");
        register("paranoia", "Paranoïa");
        register("hydrophobia", "Hydrophobie", "d'Hydrophobie");
        register("zombie_contagion", "Contagion de Zombie");
        register("empathy", "Empathie", "d'Empathie");
        register("magnetism", "Magnétisme");
        register("reality_check", "Retour à la Réalité");
        register("active_tp", "Téléportation Active");
        register("bouncing", "Rebond");
        register("recall", "Rappel");
        register("activation", "Activation", "d'Activation");
        register("echolocation", "Écholocalisation", "d'Écholocalisation");
        register("warden_echo", "Écho du Warden", "d'Écho du Warden");
        register("weight", "Poids");
        register("counter_effect", "Contre-effet");
        register("rejuvenation", "Rajeunissement");
        t.add("effect.potions-n-rituals.ageless", "Éternel");

        registerWithAlchemicalStone("resurrection", "Résurrection");
        registerWithAlchemicalStone("giant", "Géant");
        registerWithAlchemicalStone("petrification", "Pétrification");
        registerWithAlchemicalStone("acid", "Acidité", "d'Acidité");
        registerWithAlchemicalStone("ignition", "Ignition", "d'Ignition");
        registerWithAlchemicalStone("alchemist", "Alchimiste", "de l'Alchimiste");
        addItem("alchemical_stone.effect.freezing", "Pierre de Gel");
        addItem("alchemical_stone.effect.levitation", "Pierre de Lévitation");
        addItem("alchemical_stone.effect.glowing", "Pierre de Surbrillance");
        addItem("alchemical_stone.effect.purification", "Pierre de Purification");
        addItem("alchemical_stone.effect.rejuvenation", "Pierre de Rajeunissement");
        addItem("alchemical_stone.effect.ghost_walk", "Pierre de Marche spectrale");
        addItem("alchemical_stone.effect.activation", "Pierre d'Activation");
        addItem("alchemical_stone.effect.magnetism", "Pierre de Magnétisme");
        addItem("alchemical_stone.effect.zeus", "Pierre de Zeus");
        addItem("alchemical_stone.effect.thorns", "Pierre d'Épines");
        addItem("alchemical_stone.effect.unstable", "Pierre Instable");
        addItem("alchemical_stone.effect.hydrophobia", "Pierre d'Hydrophobie");
        addItem("alchemical_stone.effect.dwarf", "Pierre de Nanisme");
        addItem("alchemical_stone.effect.oblivion", "Pierre d'Oubli");
        addItem("alchemical_stone.effect.masking", "Pierre du Voile d'oubli");
        addItem("alchemical_stone.effect.reality_check", "Pierre de Retour à la Réalité");
        addItem("alchemical_stone.effect.clumsiness", "Pierre de Maladresse");
        addItem("alchemical_stone.effect.xp_life", "Pierre de Vie d'XP");
        addItem("alchemical_stone.effect.xp_boost", "Pierre de Boost d'XP");
        addItem("alchemical_stone.effect.xp_reduction", "Pierre de Réduction d'XP");
        addItem("alchemical_stone.effect.short_cooldown", "Pierre de Cooldown réduit");
        addItem("alchemical_stone.effect.long_cooldown", "Pierre de Cooldown allongé");
        addItem("alchemical_stone.effect.reactivation", "Pierre de Réactivation");
        addItem("alchemical_stone.effect.empathy", "Pierre d'Empathie");
        addItem("alchemical_stone.effect.no_interaction", "Pierre des Mains liées");
        addItem("alchemical_stone.effect.asthma", "Pierre d'Asthme");
        addItem("alchemical_stone.effect.brainwashing", "Pierre de Lavage de cerveau");
        addItem("alchemical_stone.effect.zombie_contagion", "Pierre de Contagion de Zombie");
        registerWithAlchemicalStone("senescence", "Sénescence", "de Sénescence");

        registerElixir("perm_health", "Vie");
        registerElixir("perm_speed", "Vitesse");
        registerElixir("perm_strength", "Force");
    }

    private void generateItems() {
        addItem("poisonous_carrot", "Carotte Empoisonnée");
        addItem("poisonous_beetroot", "Betterave Empoisonnée");
        addItem("materia_prima", "Materia Prima");
        addItem("claw", "Griffe");
        addItem("bat_wing", "Aile de Chauve-souris");
        addItem("zombie_brain", "Cerveau de Zombie");
        addItem("zombie_lung", "Poumons de Zombie");
        addItem("witch_finger", "Doigt de Sorcière");
        addItem("blood_bag", "Poche de Sang");
        addItem("young_blood_bag", "Poche de Sang Jeune");
        addItem("miasmatic_bucket", "Seau Miasmatique");
        addItem("echo_bottle", "Fiole d'Écho");
        addItem("alchemist_ashes", "Cendres d'Alchimiste");
        addItem("philosophers_stone", "Pierre Philosophale");
        addItem("alchemical_nail", "Clou Alchimique");
        addItem("oxydation", "Fragment d'Oxydation");
        addItem("charged_copper", "Cuivre Chargé");
        addItem("sulfur_ball", "Boule de Sulfure");
        addItem("mercury_ball", "Boule de Mercure");
        addItem("salt", "Sel");
        addItem("talisman", "Talisman Vide");
        addItem("talisman_charged", "Talisman Chargé");
        addItem("alchemical_bag", "Dimension de Poche");
        addItem("nether_seal_breaker", "Descelleur de Portail");
        addItem("spirit_mirror", "Miroir spirituel");
        addItem("decoy", "Leurre");
        addItem("gauntlet", "Gantelet de l'Absolu");
        addItem("alchemical_gauntlet.empty", "Le gantelet ne contient aucune pierre alchimique");
        t.add("message.potions-n-rituals.gauntlet.effect_changed", "Effet actif : %s");
        t.add("message.potions-n-rituals.empathy.first", "Bloc retenu. Touchez le second avec une autre pierre.");
        t.add("message.potions-n-rituals.empathy.linked", "Les deux blocs sont liés.");
        t.add("message.potions-n-rituals.no_interaction.sealed", "Ce bloc ne répond plus");
        addItem("invisibility_ring", "Bague d'Invisibilité");
        addItem("invisibility_cloak", "Cape d'Invisibilité");
        addItem("phoenix_quill", "Plumes de Phoenix");
        addItem("lock", "Cadenas");
        addItem("key", "Clé");
        addItem("capture_sphere", "Sphère de Capture");
        addItem("alchemy_guide_basic", "Magnus Opus: Les Fondements de l'Alchimie");
        addItem("alchemy_guide_nigredo", "Nigredo: Chroniques du Chaos");
        addItem("alchemy_guide_albedo", "Albedo: Vaisseau de l'Ordre");
        addItem("alchemy_guide_citrinitas", "Citrinitas: Ancre de l'Éveil");
        addItem("alchemy_guide_rubedo", "Rubedo: Apogée de la Maîtrise");
        addItem("alchemical_stone", "Pierre alchimique");
        addItem("alchemical_stone.effect.empty", "Pierre alchimique");
        addItem("alchemical_stone.effect.mixed", "Pierre alchimique multi-effets");
        registerVanilla("mixed", "multi-effets");

        addItem("syringe", "Seringue");
        addItem("breakable_potion", "Potion cassable");
        addItem("breakable_potion.named", "%s cassable");
        addItem("breakable_potion.tooltip", "Se casse quand vous êtes blessé");
        addItem("breakable_potion.blocked", "Bloquée : elle ne se cassera pas");
        addItem("syringe.effect.isEmpty", "Seringue");

        BuiltInRegistries.MOB_EFFECT.entrySet().forEach(entry -> {
            Identifier id = BuiltInRegistries.MOB_EFFECT.getKey(entry.getValue());
            if (id == null || !id.getNamespace().equals("minecraft")) return;
            String key = "item.potions-n-rituals.syringe." + entry.getValue().getDescriptionId();
            t.add(key, "Seringue de %s");
        });
    }

    private void addItem(String id, String name) {
        t.add("item.potions-n-rituals." + id, name);
    }

    private void generateBlocks() {
        t.add("block.potions-n-rituals.pedestal", "Piédestal");
        t.add("block.potions-n-rituals.torch_stick", "Bâton de torche");
        t.add("block.potions-n-rituals.unlit_torch", "Torche éteinte");
        t.add("block.potions-n-rituals.unlit_lantern", "Lanterne éteinte");
        t.add("block.potions-n-rituals.unlit_copper_lantern", "Lanterne de cuivre éteinte");
        t.add("block.potions-n-rituals.unlit_exposed_copper_lantern", "Lanterne de cuivre exposé éteinte");
        t.add("block.potions-n-rituals.unlit_weathered_copper_lantern", "Lanterne de cuivre érodé éteinte");
        t.add("block.potions-n-rituals.unlit_oxidized_copper_lantern", "Lanterne de cuivre oxydé éteinte");
        t.add("block.potions-n-rituals.unlit_waxed_copper_lantern", "Lanterne de cuivre ciré éteinte");
        t.add("block.potions-n-rituals.unlit_waxed_exposed_copper_lantern", "Lanterne de cuivre exposé ciré éteinte");
        t.add("block.potions-n-rituals.unlit_waxed_weathered_copper_lantern", "Lanterne de cuivre érodé ciré éteinte");
        t.add("block.potions-n-rituals.unlit_waxed_oxidized_copper_lantern", "Lanterne de cuivre oxydé ciré éteinte");
        t.add("block.potions-n-rituals.brewing_cauldron", "Chaudron alchimique");
        t.add("block.potions-n-rituals.miasmatic_residue", "Dépôt Miasmatique");
        t.add("block.potions-n-rituals.stalagmite", "Stalagmite");
        t.add("block.potions-n-rituals.stone_glow", "Lueur");
        t.add("block.potions-n-rituals.spectral_block", "Bloc spectral");
    }

    private void generateAdvancements() {
        t.add("advancements.potions-n-rituals.root.title", "Potions & Rituels");
        t.add("advancements.potions-n-rituals.root.description", "L'art de l'alchimie");
        t.add("advancements.potions-n-rituals.nigredo.title", "Nigredo");
        t.add("advancements.potions-n-rituals.nigredo.description", "Plongez dans le chaos et créez la Matière Première");
        t.add("advancements.potions-n-rituals.albedo.title", "Albedo");
        t.add("advancements.potions-n-rituals.albedo.description", "Lavez l'impureté et distillez vos premières potions");
        t.add("advancements.potions-n-rituals.citrinitas.title", "Citrinitas");
        t.add("advancements.potions-n-rituals.citrinitas.description", "Canalisez l'énergie du Nether pour forger talismans et artefacts");
        t.add("advancements.potions-n-rituals.rubedo.title", "Rubedo");
        t.add("advancements.potions-n-rituals.rubedo.description", "Atteignez la perfection absolue en accomplissant les grands rituels");
        t.add("advancements.potions-n-rituals.tria_prima.title", "Tria Prima");
        t.add("advancements.potions-n-rituals.tria_prima.description", "Réunissez le soufre, le mercure et le sel, les trois principes de toute chose");
        t.add("advancements.potions-n-rituals.first_blood.title", "Le prix du sang");
        t.add("advancements.potions-n-rituals.first_blood.description", "Remplissez une Poche de Sang avec une Seringue");
        t.add("advancements.potions-n-rituals.transfusion.title", "Sang neuf");
        t.add("advancements.potions-n-rituals.transfusion.description", "Rajeunissez grâce à une transfusion de sang jeune");
        t.add("advancements.potions-n-rituals.ritual_failed.title", "Le cercle est rompu");
        t.add("advancements.potions-n-rituals.ritual_failed.description", "Laissez un rituel échouer et vous exploser au visage");
        t.add("advancements.potions-n-rituals.seal_broken.title", "Que la porte s'ouvre");
        t.add("advancements.potions-n-rituals.seal_broken.description", "Brisez le sceau du Nether");
        t.add("advancements.potions-n-rituals.mix.title", "Solve et coagula");
        t.add("advancements.potions-n-rituals.mix.description", "Mélangez deux potions différentes dans un chaudron");
        t.add("advancements.potions-n-rituals.cauldron_explosion.title", "Mauvais dosage");
        t.add("advancements.potions-n-rituals.cauldron_explosion.description", "Faites exploser un Chaudron alchimique");
        t.add("advancements.potions-n-rituals.breakable_potion.title", "Sauvé par le verre");
        t.add("advancements.potions-n-rituals.breakable_potion.description", "Prenez un coup qui brise une Potion cassable dans votre inventaire");
        t.add("advancements.potions-n-rituals.miasma_cloud.title", "Ne pas respirer");
        t.add("advancements.potions-n-rituals.miasma_cloud.description", "Brisez un Dépôt Miasmatique et libérez son nuage");
        t.add("advancements.potions-n-rituals.miasma_bucket.title", "Travail propre");
        t.add("advancements.potions-n-rituals.miasma_bucket.description", "Ramassez un Dépôt Miasmatique avec un seau, sans le briser");
        t.add("advancements.potions-n-rituals.miasma_overdose.title", "La dose fait le poison");
        t.add("advancements.potions-n-rituals.miasma_overdose.description", "Laissez le Miasme saturer votre corps");
        t.add("advancements.potions-n-rituals.senescence.title", "Memento mori");
        t.add("advancements.potions-n-rituals.senescence.description", "Vivez jusqu'à la Sénescence");
        t.add("advancements.potions-n-rituals.old_age_death.title", "Tu redeviendras poussière");
        t.add("advancements.potions-n-rituals.old_age_death.description", "Mourez de vieillesse");
        t.add("advancements.potions-n-rituals.rebirth.title", "Renaître de ses cendres");
        t.add("advancements.potions-n-rituals.rebirth.description", "Échappez à la mort de vieillesse grâce à un Totem d'immortalité");
        t.add("advancements.potions-n-rituals.talisman.title", "Moisson d'âmes");
        t.add("advancements.potions-n-rituals.talisman.description", "Chargez un Talisman");
        t.add("advancements.potions-n-rituals.capture.title", "Dans la boîte");
        t.add("advancements.potions-n-rituals.capture.description", "Enfermez une créature dans une Sphère de Capture");
        t.add("advancements.potions-n-rituals.pocket_dimension.title", "Plus grand à l'intérieur");
        t.add("advancements.potions-n-rituals.pocket_dimension.description", "Entrez dans votre Dimension de Poche");
        t.add("advancements.potions-n-rituals.spirit_dimension.title", "De l'autre côté du miroir");
        t.add("advancements.potions-n-rituals.spirit_dimension.description", "Entrez dans le monde des esprits");
        t.add("advancements.potions-n-rituals.full_gauntlet.title", "Cinq doigts, cinq pierres");
        t.add("advancements.potions-n-rituals.full_gauntlet.description", "Sertissez cinq effets sur un même Gantelet de l'Absolu");
        t.add("advancements.potions-n-rituals.elixirs.title", "Le corps parfait");
        t.add("advancements.potions-n-rituals.elixirs.description", "Obtenez les trois élixirs permanents par des rituels");
        t.add("advancements.potions-n-rituals.infinity.title", "Ouroboros");
        t.add("advancements.potions-n-rituals.infinity.description", "Accomplissez le rituel de la Potion d'Infinité");
        t.add("advancements.potions-n-rituals.quill.title", "Écrire sa propre loi");
        t.add("advancements.potions-n-rituals.quill.description", "Pliez le monde à vos ordres avec une Plume de Phoenix");
        t.add("advancements.potions-n-rituals.philosophers_stone.title", "Magnum opus");
        t.add("advancements.potions-n-rituals.philosophers_stone.description", "Obtenez la Pierre Philosophale");
        t.add("advancements.potions-n-rituals.ageless.title", "Hors du temps");
        t.add("advancements.potions-n-rituals.ageless.description", "Consommez la Pierre Philosophale et cessez de vieillir");
        t.add("advancements.potions-n-rituals.horcrux.title", "Une âme en morceaux");
        t.add("advancements.potions-n-rituals.horcrux.description", "Liez un Horcruxe avec un Clou Alchimique");
        t.add("advancements.potions-n-rituals.horcrux_sacrificed.title", "Pas aujourd'hui");
        t.add("advancements.potions-n-rituals.horcrux_sacrificed.description", "Survivez à un coup mortel en sacrifiant un Horcruxe");
        t.add("advancements.potions-n-rituals.seven_horcruxes.title", "Sept fragments");
        t.add("advancements.potions-n-rituals.seven_horcruxes.description", "Gardez sept Horcruxes liés en même temps");
    }

    private void generateMisc() {
        // parameter
        t.add("key.potions-n-rituals.show_effect_icons", "Montrer les effets");
        t.add("key.potions-n-rituals.effect_button", "Bouton d'effet");
        t.add("key.category.potions-n-rituals.main", "Potions & Rituals");

        // Mod Text
        addItem("alchemical_stone.desc.empty", "À charger dans un chaudron de potion");
        addItem("alchemical_stone.desc.acid", "Dissout un bloc, sauf les plus durs");
        addItem("alchemical_stone.desc.acid.strong", "Dissout aussi les blocs autour, même l'obsidienne");
        addItem("alchemical_stone.desc.petrification", "Change un bloc en pierres, ou le sable en grès");
        addItem("alchemical_stone.desc.petrification.strong", "Change un bloc en bedrock");
        addItem("alchemical_stone.desc.alchemist", "Change un bloc ou un minerai de charbon en or");
        addItem("alchemical_stone.desc.ignition", "Cuit un bloc, et change une bûche en bloc de charbon");
        addItem("alchemical_stone.desc.photosynthesis", "Fait pousser une plante, à ciel ouvert");
        addItem("alchemical_stone.desc.photosynthesis.strong", "Et les plantes autour");
        addItem("alchemical_stone.desc.levitation", "Soulève un bloc, et ceux qui s'y tiennent");
        addItem("alchemical_stone.desc.resurrection", "Vous fait renaître sur le bloc touché");
        addItem("alchemical_stone.desc.freezing", "Gèle l'eau proche, plus dense au centre");
        addItem("alchemical_stone.desc.freezing.strong", "Gèle l'eau de plus loin");
        addItem("alchemical_stone.desc.senescence", "Oxyde un bloc de cuivre, ou effrite la pierre");
        addItem("alchemical_stone.desc.rejuvenation", "Désoxyde un bloc de cuivre, ou répare la pierre");
        addItem("alchemical_stone.desc.purification", "Efface un dépôt de Miasme, ou fait reverdir la terre stérile");
        addItem("alchemical_stone.desc.glowing", "Un bloc éclaire jusqu'à ce qu'on le casse");
        addItem("alchemical_stone.desc.ghost_walk", "Un bloc garde son aspect, mais se laisse traverser");
        addItem("alchemical_stone.desc.activation", "Un bloc alimente la redstone un moment");
        addItem("alchemical_stone.desc.magnetism", "Un bloc attire les objets au sol, un moment");
        addItem("alchemical_stone.desc.magnetism.strong", "Attire les objets de plus loin");
        addItem("alchemical_stone.desc.zeus", "Appelle la foudre sur un bloc. Reculez vite");
        addItem("alchemical_stone.desc.thorns", "Fait surgir une stalagmite, un court instant");
        addItem("alchemical_stone.desc.thorns.strong", "En fait surgir aussi autour, toutes plus blessantes");
        addItem("alchemical_stone.desc.unstable", "Change un bloc en TNT allumée, sans changer son aspect");
        addItem("alchemical_stone.desc.unstable.strong", "L'explosion est bien plus forte");
        addItem("alchemical_stone.desc.hydrophobia", "Absorbe l'eau autour, comme une éponge");
        addItem("alchemical_stone.desc.hydrophobia.strong", "Absorbe l'eau de plus loin");
        addItem("alchemical_stone.desc.dwarf", "Réduit un bloc plein à sa dalle");
        addItem("alchemical_stone.desc.dwarf.strong", "Réduit aussi tous les blocs autour");
        addItem("alchemical_stone.desc.giant", "Une dalle, un escalier ou un muret devient un bloc plein");
        addItem("alchemical_stone.desc.giant.strong", "Agrandit aussi les blocs autour");
        addItem("alchemical_stone.desc.oblivion", "Un bloc teint oublie sa couleur");
        addItem("alchemical_stone.desc.masking", "Un bloc s'efface un moment et laisse passer");
        addItem("alchemical_stone.desc.reality_check", "Rend solide un bloc traversable, ou sûr un sol glissant");
        addItem("alchemical_stone.desc.clumsiness", "Un bloc glisse comme la glace, un moment");
        addItem("alchemical_stone.desc.xp_life", "Range votre XP dans un bloc. Tout joueur qui le casse la prend");
        addItem("alchemical_stone.desc.xp_boost", "Un minerai donne bien plus d'XP, mais aucun objet");
        addItem("alchemical_stone.desc.xp_boost.strong", "Touche aussi les minerais autour");
        addItem("alchemical_stone.desc.xp_reduction", "Un minerai donne un objet de plus, mais aucune XP");
        addItem("alchemical_stone.desc.xp_reduction.strong", "Touche aussi les minerais autour");
        addItem("alchemical_stone.desc.short_cooldown", "Un four ou un alambic va deux fois plus vite, un moment");
        addItem("alchemical_stone.desc.long_cooldown", "Fige un moment un four, un alambic ou un entonnoir");
        addItem("alchemical_stone.desc.reactivation", "Relance aussitôt un générateur d'épreuve au repos");
        addItem("alchemical_stone.desc.empathy", "Une par bloc : deux portes, leviers ou lampes agissent ensemble");
        addItem("alchemical_stone.desc.no_interaction", "Une porte, un coffre ou un levier ne répond plus, un moment");
        addItem("alchemical_stone.desc.asthma", "Éteint feu, feu de camp, bougie, torche ou lanterne");
        addItem("alchemical_stone.desc.brainwashing", "Le villageois qui travaille à ce bloc change ses échanges");
        addItem("alchemical_stone.desc.zombie_contagion", "Un zombie sort de terre");
        addItem("alchemical_stone.block_only", "Les pierres alchimiques ne peuvent être utilisées que sur des blocs");
        addItem("alchemical_stone.block_not_good", "Le bloc n'est pas compatible");
        t.add("itemGroup.potions-n-rituals.alchemy", "Alchimie");
        t.add("splash.potionsnrituals.magic", "L'Alchimie c'est le pouvoir !!!");
        t.add("splash.potionsnrituals.thanks", "Merci de me supporter LivelyBadGood");
        t.add("message.potions-n-rituals.alchemical_bag.forbidden", "Les lois de l'alchimie interdisent d'ouvrir une dimension de poche à l'intérieur d'une autre...");
        t.add("message.potions-n-rituals.alchemical_bag.no_bag", "Vous devez porter le sac de cette pièce pour en sortir.");

        // tooltip
        t.add("tooltip.potions-n-rituals.talisman_charge_line", "Capture %s Âmes");
        t.add("tooltip.potions-n-rituals.talisman_charged_line", "Le talisman déborde d'énergie spirituelle.");
        t.add("tooltip.potions-n-rituals.bookmarks_count_line", "%s Marque-pages");
        t.add("tooltip.potions-n-rituals.imbued_line", "%s (%s coups restants)");
        t.add("tooltip.potions-n-rituals.stored_xp", "%s points d'XP");
        t.add("tooltip.potions-n-rituals.capture_sphere.contains", "Contient: %s");
        t.add("tooltip.potions-n-rituals.horcrux", "Un fragment d'âme est lié à cet objet");

        // message
        t.add("message.potions-n-rituals.locked", "Fermé");
        t.add("message.potions-n-rituals.unlocked", "Ouvert");
        t.add("message.potions-n-rituals.spirit.return", "Retour dans le monde matériel...");
        t.add("message.potions-n-rituals.spirit.enter", "Entrée dans le monde des esprits...");
        t.add("message.potions-n-rituals.nether_seal.broken", "§4§lLe sceau de la dimension de feu a été brisé...");

        // vieillissement
        t.add("gui.potions-n-rituals.aging", "Âge : %s");
        t.add("gui.potions-n-rituals.aging.ageless", "Âge : %s (éternel)");
        t.add("message.potions-n-rituals.aging.stage.youth", "Jeunesse");
        t.add("message.potions-n-rituals.aging.stage.adult", "Âge adulte");
        t.add("message.potions-n-rituals.aging.stage.mature", "Âge mûr");
        t.add("message.potions-n-rituals.aging.stage.senescence", "Sénescence");
        t.add("message.potions-n-rituals.aging.older", "Vous vous sentez plus vieux... (%s)");
        t.add("message.potions-n-rituals.aging.younger", "Vous vous sentez plus jeune... (%s)");
        t.add("message.potions-n-rituals.aging.beyond", "Vous avez dépassé votre temps. La mort peut venir vous chercher n'importe quel jour...");
        t.add("message.potions-n-rituals.mix.refused", "Ces essences refusent de se mélanger.");
        t.add("message.potions-n-rituals.aging.overdose", "Trop de potions... votre corps en paie le prix et vieillit.");
        t.add("message.potions-n-rituals.aging.old_age_death", "%s est mort de vieillesse");
        t.add("message.potions-n-rituals.aging.rebirth", "%s renaît de ses cendres");
        t.add("message.potions-n-rituals.aging.ageless_kept", "Un Horcruxe a été sacrifié à votre place. Vous restez éternel.");
        t.add("message.potions-n-rituals.aging.ageless_lost", "Le pouvoir de la Pierre Philosophale s'éteint. Vous recommencez à vieillir.");
        t.add("message.potions-n-rituals.philosophers_stone.consumed", "Le temps n'a plus aucune emprise sur vous.");
        t.add("message.potions-n-rituals.philosophers_stone.already", "Vous êtes déjà éternel.");
        t.add("message.potions-n-rituals.horcrux.bound", "%s est désormais lié à votre âme.");
        t.add("message.potions-n-rituals.horcrux.already_bound", "Cette créature est déjà un Horcruxe.");
        t.add("message.potions-n-rituals.horcrux.backlash", "Un fragment de votre âme vient d'être détruit !");
        t.add("message.potions-n-rituals.transfusion.done", "Du sang jeune circule dans vos veines...");
        t.add("message.potions-n-rituals.transfusion.too_soon", "Votre corps refuse encore le sang jeune : attendez %s min.");
        t.add("message.potions-n-rituals.banned", "C'est interdit dans ce monde.");
        t.add("tooltip.potions-n-rituals.banned", "Interdit");
        t.add("message.potions-n-rituals.ritual.hint.banned", "Ce rituel est interdit dans ce monde...");
        t.add("message.potions-n-rituals.double_health.refused", "Il vous reste une seconde vie à perdre.");
        t.add("message.potions-n-rituals.arrow.refused", "Cette essence n'imprègne pas les flèches.");
        t.add("message.potions-n-rituals.berserk.refused", "Votre corps ne supporterait pas une autre rage.");
        t.add("message.potions-n-rituals.gauntlet.refused", "Le gantelet refuse le pouvoir de cette pierre.");
        t.add("message.potions-n-rituals.ritual.hint.no_match", "Ce motif ne répond à aucun rituel...");
        t.add("message.potions-n-rituals.ritual.hint.broken", "Le motif a été rompu !");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.ignite", "Ce motif attend une flamme...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.kill", "Ce motif réclame un sacrifice, pas une flamme...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.suicide", "Ce motif réclame votre propre vie...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.thunder_strike", "Ce motif attend le feu du ciel, pas le vôtre...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.moonlight", "Ce motif attend la lune...");
        t.add("message.potions-n-rituals.ritual.hint.weather.rain", "Le ciel est trop sec...");
        t.add("message.potions-n-rituals.ritual.hint.weather.thunder", "Le ciel est trop calme...");
        t.add("message.potions-n-rituals.ritual.hint.weather.clear", "Le ciel est trop agité...");
        t.add("message.potions-n-rituals.ritual.hint.xp.low", "Vous manquez d'expérience...");
        t.add("message.potions-n-rituals.ritual.hint.xp.high", "Vous avez trop d'expérience...");
        t.add("message.potions-n-rituals.ritual.hint.health.low", "Vous êtes trop faible...");
        t.add("message.potions-n-rituals.ritual.hint.health.high", "Vous êtes trop loin de la mort...");
        t.add("message.potions-n-rituals.ritual.hint.height.low", "Le ciel est trop loin...");
        t.add("message.potions-n-rituals.ritual.hint.height.high", "La terre est trop loin...");
        t.add("message.potions-n-rituals.ritual.hint.brightness.low", "Il fait trop sombre...");
        t.add("message.potions-n-rituals.ritual.hint.brightness.high", "Il y a trop de lumière...");
        t.add("message.potions-n-rituals.ritual.hint.time", "Ce n'est pas la bonne heure...");
        t.add("message.potions-n-rituals.ritual.hint.dimension", "Ce monde n'entend pas votre appel...");
        t.add("message.potions-n-rituals.ritual.hint.biome", "Cette terre ne convient pas...");
        t.add("message.potions-n-rituals.ritual.hint.effect", "Il manque un pouvoir dans vos veines...");
        t.add("message.potions-n-rituals.ritual.hint.offhand", "Votre autre main ne tient pas ce qu'il faut...");
        t.add("message.potions-n-rituals.ritual.trial.stay.warn", "Revenez dans le cercle ! %s s");
        t.add("message.potions-n-rituals.ritual.trial.stay.failed", "Le cercle est resté vide...");
        t.add("message.potions-n-rituals.ritual.trial.rekindle.warn", "Un piédestal vacille, rallumez-le ! %s s");
        t.add("message.potions-n-rituals.ritual.trial.rekindle.failed", "La flamme s'est éteinte...");
        t.add("message.potions-n-rituals.ritual.trial.defend.warn", "Ils viennent pour les piédestaux !");
        t.add("message.potions-n-rituals.ritual.trial.defend.failed", "Un piédestal a cédé...");
        t.add("message.potions-n-rituals.transfusion.need_syringe", "Il vous faut une Seringue pour effectuer une transfusion.");
        t.add("message.potions-n-rituals.transfusion.ageless", "Vous ne vieillissez plus, ce sang serait gaspillé.");
        t.add("commands.potions-n-rituals.aging.info", "%1$s : âge %2$s/%5$s (%3$s, %4$s)");
        t.add("commands.potions-n-rituals.aging.ageless", "éternel");
        t.add("commands.potions-n-rituals.aging.mortal", "mortel");

        // miasme
        t.add("gui.potions-n-rituals.miasma", "Miasme : %s %% (%s)");
        t.add("message.potions-n-rituals.miasma.stage.healthy", "Sain");
        t.add("message.potions-n-rituals.miasma.stage.irritation", "Irritation");
        t.add("message.potions-n-rituals.miasma.stage.intoxication", "Intoxication");
        t.add("message.potions-n-rituals.miasma.stage.poisoning", "Empoisonnement");
        t.add("message.potions-n-rituals.miasma.stage.overdose", "Overdose");
        t.add("message.potions-n-rituals.miasma.worse", "Le miasme vous ronge... (%s)");
        t.add("message.potions-n-rituals.miasma.better", "Le miasme se dissipe... (%s)");
        t.add("commands.potions-n-rituals.miasma.info", "%1$s : Miasme %2$s %% (%3$s)");

        // screen
        t.add("screen.potions-n-rituals.command_write.title", "Graver une commande");
        t.add("screen.potions-n-rituals.command_write.placeholder", "Commande");
        t.add("screen.potions-n-rituals.command_write.lack_of_xp", "Niveaux d'XP insuffisants");
        t.add("screen.potions-n-rituals.command_write.invalid", "Commande invalide");
        t.add("screen.potions-n-rituals.command_write.forbidden", "La Plume refuse d'écrire cette commande");
        t.add("screen.potions-n-rituals.command_write.cost", "COÛT");
        t.add("screen.potions-n-rituals.command_write.danger", "DANGER : ce prix vous tuera");
        t.add("screen.potions-n-rituals.command_write.unsure", "Le contenu copié s'ajoutera à ce prix");
        t.add("screen.potions-n-rituals.command_write.execute", "Payer le Prix");
    }

    private void registerWithAlchemicalStone(String id, String name) {
        registerWithAlchemicalStone(id, name, "de " + name);
    }

    private void registerWithAlchemicalStone(String id, String effectName, String name) {
        register(id, effectName, name);
        addItem("alchemical_stone.effect." + id, "Pierre " + name);
    }

    private void registerVanilla(String id, String name) {
        t.add("item.minecraft.potion.effect." + id, "Potion " + name);
        t.add("item.minecraft.splash_potion.effect." + id, "Potion jetable " + name);
        t.add("item.minecraft.lingering_potion.effect." + id, "Potion persistante " + name);
        t.add("item.minecraft.tipped_arrow.effect." + id, "Flèche " + name);
    }

    private void register(String id, String name) {
        register(id, name, "de " + name);
    }

    private void register(String id, String effectName, String name) {
        registerVanilla(id, name);
        t.add("effect.potions-n-rituals." + id, effectName);
        addItem("syringe.effect.potions-n-rituals." + id, "Seringue " + name);
    }

    private void registerElixir(String id, String name) {
        t.add("effect.potions-n-rituals." + id, name + " Permanente");
        t.add("item.minecraft.potion.effect." + id, "Elixir de " + name + " Permanente");
        t.add("item.minecraft.splash_potion.effect." + id, "Elixir jetable de " + name + " Permanente");
        t.add("item.minecraft.lingering_potion.effect." + id, "Elixir persistante de " + name + " Permanente");
        t.add("item.minecraft.tipped_arrow.effect." + id, "Flèche de " + name + " Permanente");
    }
}