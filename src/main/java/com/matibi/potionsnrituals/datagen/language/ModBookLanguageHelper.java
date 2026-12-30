package com.matibi.potionsnrituals.datagen.language;

import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider.TranslationBuilder;

public class ModBookLanguageHelper {

    public static void generateBookFrFrTranslations(TranslationBuilder t) {
        // --- GUIDE DE BASE (BASIC_GUIDE) ---
        t.add("book.potions-n-rituals.basic.toc", "Sommaire");
        t.add("book.potions-n-rituals.basic.toc2", "Touchez un titre, et la page viendra à vous :\n\n");

        t.add("book.potions-n-rituals.basic.opus.chapter", "Le Grand Œuvre");
        t.add("book.potions-n-rituals.basic.opus.title", "La Voie de l'Alchimiste");
        t.add("book.potions-n-rituals.basic.opus.body", "Quatre couleurs mènent au Grand Œuvre : le §8Noir§r, le §7Blanc§r, le §6Jaune§r et le §4Rouge§r.\n\nSuivez-les dans l'ordre. Qui brûle une étape finit en cendres.");

        t.add("book.potions-n-rituals.basic.nigredo.chapter", "I. L'Œuvre au Noir");
        t.add("book.potions-n-rituals.basic.nigredo.title", "♄ I. Nigredo");
        t.add("book.potions-n-rituals.basic.nigredo.body", "Avant de créer, laissez pourrir.\n\nArrachez au monde ses trois Principes : Soufre, Mercure et Sel. Unis, ils forment la §5Materia Prima§r, chair de toute chose.");
        t.add("book.potions-n-rituals.basic.nigredo.sulfur", "🜍 Le Soufre");
        t.add("book.potions-n-rituals.basic.nigredo.mercury", "☿ Le Mercure");
        t.add("book.potions-n-rituals.basic.nigredo.salt", "🜔 Le Sel");
        t.add("book.potions-n-rituals.basic.nigredo.materia", "Materia Prima");

        t.add("book.potions-n-rituals.basic.miasma.chapter", "Le Miasme");
        t.add("book.potions-n-rituals.basic.miasma.residue.title", "Le Dépôt Miasmatique");
        t.add("book.potions-n-rituals.basic.miasma.residue.body", "Tout Art laisse sa crasse. Distiller et mélanger peut couvrir le sol d'un dépôt, qui s'empile en couches. Il empoisonne qui l'approche, stérilise l'herbe et tue les fleurs ; certaines renaissent en roses du Wither.\n\n§4Ne le brisez jamais§r : recueillez chaque couche au §2Seau§r. Versez-la ailleurs, ou jetez-la dans la lave, le feu ou un cactus.");
        t.add("book.potions-n-rituals.basic.miasma.body.title", "Le Sang Noirci");
        t.add("book.potions-n-rituals.basic.miasma.body.body", "Potions, élixirs et dépôts vous emplissent de Miasme. À %s, %s, %s et %s, un mal nouveau s'ajoute.\n\nLoin des dépôts, il se dissipe. §2Lait§r et §2Purification§r le chassent.");
        t.add("book.potions-n-rituals.basic.aging.chapter", "Le Temps qui Passe");
        t.add("book.potions-n-rituals.basic.aging.stages.title", "Le Sablier");
        t.add("book.potions-n-rituals.basic.aging.stages.body", "Chaque aube vous prend un grain. Votre âge se lit au-dessus de l'inventaire.\n\nAprès la §2Jeunesse§r et l'âge adulte, le corps s'use : moins de cœurs, le souffle court... puis la §4mort§r.");
        t.add("book.potions-n-rituals.basic.aging.slow.title", "Tromper le Temps");
        t.add("book.potions-n-rituals.basic.aging.slow.body", "Trop de potions d'affilée, une mort au combat, et le sable fuit d'un coup.\n\nLe §4sang jeune§r d'un bébé mob rend quelques grains, %s. Les vrais remèdes viennent plus tard.");
        t.add("book.potions-n-rituals.nigredo.craft.chapter", "Le Savoir-Faire");
        t.add("book.potions-n-rituals.nigredo.craft.mixing.title", "Les Mélanges");
        t.add("book.potions-n-rituals.nigredo.craft.mixing.body", "Un §2chaudron§r vide accueille jusqu'à trois potions. Leurs âmes s'y mêlent et partagent leur durée.\n\n§4Au-delà de deux effets, équilibrez bien et mal. S'il fume, videz-le vite !§r");
        t.add("book.potions-n-rituals.nigredo.craft.dipping.title", "Tremper");
        t.add("book.potions-n-rituals.nigredo.craft.dipping.body", "Une dose du chaudron imprègne :\n\n• une §2fiole§r vide\n\n• une pile de §2flèches§r\n\n• huit §2Pierres§r Alchimiques, si leur pouvoir existe\n\nLes plus grands pouvoirs en imprègnent moins.");
        t.add("book.potions-n-rituals.nigredo.craft.imbuing.title", "Armes et Repas");
        t.add("book.potions-n-rituals.nigredo.craft.imbuing.body", "À l'établi, une potion peut hanter :\n\n• une §2arme§r non enchantée : ses prochains coups la portent.\n\n• un §2repas§r : qui le mange la reçoit.");
        t.add("book.potions-n-rituals.nigredo.craft.syringe.title", "La Seringue");
        t.add("book.potions-n-rituals.nigredo.craft.syringe.craft", "Une fiole, une pépite de fer, et peu de scrupules.");
        t.add("book.potions-n-rituals.nigredo.craft.blood.title", "Le Sang");
        t.add("book.potions-n-rituals.nigredo.craft.blood.body", "Frappez une créature avec la seringue : elle cède ses effets ou, si elle n'en a pas, son §4sang§r. Un clic droit la tourne contre vous.\n\nVersé au sol, le sang trace les §4rituels§r.");
        t.add("book.potions-n-rituals.nigredo.craft.echo.title", "La Fiole d'Écho");
        t.add("book.potions-n-rituals.nigredo.craft.echo.body", "Un §2éclat d'écho§r à l'alambic change une fiole vide. Le sculk en cache parfois.\n\nPuisez avec elle dans une réserve de §2Vie d'XP§r. Brisée, elle rend tout à qui la lance.");
        t.add("book.potions-n-rituals.citrinitas.how.chapter", "Accomplir un Rituel");
        t.add("book.potions-n-rituals.citrinitas.how.pedestal.title", "Le Piédestal");
        t.add("book.potions-n-rituals.citrinitas.how.pedestal.body", "Son purpur vient de l'§2End§r.\nPosez-y l'offrande. Le §2tapis§r donne sa couleur.");
        t.add("book.potions-n-rituals.citrinitas.how.pattern.title", "Le Tracé");
        t.add("book.potions-n-rituals.citrinitas.how.pattern.body", "Tracez-le à plat, le §2haut de la page au nord§r.\n\nLes offrandes vont sur des piédestaux. Le sang et les blocs reposent à même le sol.");
        t.add("book.potions-n-rituals.citrinitas.how.trigger.title", "L'Étincelle");
        t.add("book.potions-n-rituals.citrinitas.how.trigger.body", "§4Briquet§r : allumez un piédestal du motif.\n\n§4Sacrifice§r : ôtez une vie sur le motif.\n\n§4Foudre§r : que le ciel frappe le motif.");
        t.add("book.potions-n-rituals.citrinitas.how.price.title", "Le Prix");
        t.add("book.potions-n-rituals.citrinitas.how.price.body", "Restez à moins de 10 blocs. Toute offrande est dévorée.\n\nUn rituel qui se refuse souffle un §2indice§r.\n\n§4Troublé avant la fin, il explose.§r");
        t.add("book.potions-n-rituals.sheet.title", "Conditions");
        t.add("book.potions-n-rituals.unit.seconds", "%s s");
        t.add("book.potions-n-rituals.unit.minutes", "%s min");
        t.add("book.potions-n-rituals.unit.minutes_seconds", "%s min %s s");
        t.add("book.potions-n-rituals.unit.every.always", "à volonté");
        t.add("book.potions-n-rituals.unit.every.day", "une fois par jour");
        t.add("book.potions-n-rituals.unit.every.days", "une fois tous les %s jours");
        t.add("book.potions-n-rituals.unit.every.time", "une fois toutes les %s");
        t.add("book.potions-n-rituals.unit.age.hours", "%s h");
        t.add("book.potions-n-rituals.unit.age.day", "1 jour");
        t.add("book.potions-n-rituals.unit.age.days", "%s jours");
        t.add("book.potions-n-rituals.unit.percent", "%s %%");
        t.add("book.potions-n-rituals.sheet.catalyst.ignite", "Au briquet");
        t.add("book.potions-n-rituals.sheet.catalyst.kill", "Par un sacrifice");
        t.add("book.potions-n-rituals.sheet.catalyst.suicide", "Par votre mort");
        t.add("book.potions-n-rituals.sheet.catalyst.thunder_strike", "Par la foudre");
        t.add("book.potions-n-rituals.sheet.catalyst.moonlight", "Au clair de lune");
        t.add("book.potions-n-rituals.sheet.xp.min", "Niveau %s ou plus");
        t.add("book.potions-n-rituals.sheet.xp.max", "Niveau %s au plus");
        t.add("book.potions-n-rituals.sheet.xp.range", "Niveau %s à %s");
        t.add("book.potions-n-rituals.sheet.health.min", "Dès %s cœurs");
        t.add("book.potions-n-rituals.sheet.health.max", "Max. %s cœurs");
        t.add("book.potions-n-rituals.sheet.health.range", "%s à %s cœurs");
        t.add("book.potions-n-rituals.sheet.height.min", "Y = %s ou plus");
        t.add("book.potions-n-rituals.sheet.height.max", "Y = %s au plus");
        t.add("book.potions-n-rituals.sheet.height.range", "Y = %s à %s");
        t.add("book.potions-n-rituals.sheet.brightness.min", "Lumière %s ou plus");
        t.add("book.potions-n-rituals.sheet.brightness.max", "Lumière %s au plus");
        t.add("book.potions-n-rituals.sheet.brightness.range", "Lumière %s à %s");
        t.add("book.potions-n-rituals.sheet.time", "De %s à %s");
        t.add("book.potions-n-rituals.sheet.weather.rain", "Sous la pluie");
        t.add("book.potions-n-rituals.sheet.weather.thunder", "Sous l'orage");
        t.add("book.potions-n-rituals.sheet.weather.clear", "Par temps clair");
        t.add("book.potions-n-rituals.sheet.dimension", "Dans %s");
        t.add("book.potions-n-rituals.sheet.dimension.overworld", "l'Overworld");
        t.add("book.potions-n-rituals.sheet.dimension.the_nether", "le Nether");
        t.add("book.potions-n-rituals.sheet.dimension.the_end", "l'End");
        t.add("book.potions-n-rituals.sheet.biome", "Biome : %s");
        t.add("book.potions-n-rituals.sheet.effect", "Effet : %s %s");
        t.add("book.potions-n-rituals.sheet.offhand", "Main gauche : %s");
        t.add("book.potions-n-rituals.sheet.duration.seconds", "Dure %s s");
        t.add("book.potions-n-rituals.sheet.duration.minutes", "Dure %s min");
        t.add("book.potions-n-rituals.sheet.ages", "Vous vieillit");
        t.add("book.potions-n-rituals.sheet.trial.stay", "Gardez le cercle");
        t.add("book.potions-n-rituals.sheet.trial.rekindle", "Ravivez les feux");
        t.add("book.potions-n-rituals.sheet.trial.defend", "Vagues : %s");

        t.add("book.potions-n-rituals.basic.albedo.chapter", "II. L'Œuvre au Blanc");
        t.add("book.potions-n-rituals.basic.albedo.title", "☽ II. Albedo");
        t.add("book.potions-n-rituals.basic.albedo.body", "Après la nuit, la lune.\n\nLa Materia Prima se dissout et s'unit aux essences volatiles. De ces noces naissent des §2Potions§r aux vertus insoupçonnées.");

        t.add("book.potions-n-rituals.basic.citrinitas.chapter", "III. L'Œuvre au Jaune");
        t.add("book.potions-n-rituals.basic.citrinitas.title", "✶ III. Citrinitas");
        t.add("book.potions-n-rituals.basic.citrinitas.body", "Puis vient l'aube.\n\nCe qui s'évapore peut être retenu. Fixez les effets dans la matière : §2Talismans§r et §2Artefacts§r garderont leur pouvoir.");

        t.add("book.potions-n-rituals.basic.rubedo.chapter", "IV. L'Œuvre au Rouge");
        t.add("book.potions-n-rituals.basic.rubedo.title", "☉ IV. Rubedo");
        t.add("book.potions-n-rituals.basic.rubedo.body", "Enfin, le soleil.\n\nMatière, sang et artefacts ne font plus qu'un. Les §4Rituels§r plient la réalité, et la §4Pierre Philosophale§r arrête le sablier.");

        // --- TRAITÉ NIGREDO (NigredoBookItem) ---
        t.add("book.potions-n-rituals.nigredo.chapter.potions", "Potions");

        // Effets & Potions
        registerPotionLines(t, "levitation",
                "\nLa gravité est un poids sur les épaules, oubliez-la.",
                "Vous tombez lentement, si lentement que vous ne subissez aucun dégât de chute.\n\nC'est comme si vous étiez sur la §3Lune§r.\n\n§4Attention, cela ne dure qu'un instant.§r",
                "Une §3Potion de Chute Lente§r avec une §3plume§r devrait suffire à alléger votre fardeau.");
        registerPotionLines(t, "adhesion",
                "\nMmh c'est un peu...\n\n§2collant§r.",
                "Vous adhérez aux surfaces, ce qui vous permet de marcher sur les murs.\n\nTrès utile pour repousser les araignées.",
                "Trouvez quelque chose de collant, comme de la §2résine§r. Mélangez-la avec une §2potion étrange§r, cela devrait suffire.");
        registerPotionLines(t, "glowing",
                "\nC'est un peu sombre ici...\n\nMais je peux très bien vous §6voir§r.",
                "Rend les entités §6lumineuses§r pour que vous puissiez les voir dans le noir et à travers les murs.",
                "Une §6Potion de Vision Nocturne§r vous permet de voir dans le noir tandis qu'une §6baie lumineuse§r vous fait briller... assez direct.");
        registerPotionLines(t, "alcohol",
                "\n\n§2*hic*§r... Juste une dernière goutte.",
                "Donne à l'entité un sentiment de perte.\n\nVous §2perdez le contrôle§r, pourtant tout semble si §2drôle§r !", "Mélangez des §2baies sucrées§r et une §2potion étrange§r pour obtenir de la liqueur.");
        registerPotionLines(t, "darkness",
                "\nTout disparaît, seul le §7vide§r continue de se montrer.",
                "Vous perdez la vue, tout devient noir.\n\nIl n'y a qu'une seule chose à retenir...\n\n§4FUYEZ§r\n\nIl est proche...", "Une poche d'encre mélangée à une potion étrange est idéale pour imiter l'effet.");
        registerPotionLines(t, "haste",
                "\n\nLe rêve d'un mineur...\n\nC'est tellement §6rapide§r !!",
                "Vous pouvez tout miner plus §6rapidement§r,\n\nvraiment très §6vite§r.",
                "Les chats creusent beaucoup, donc une §6griffe§r avec une §6potion étrange§r pourrait vous donner la formule.");
        registerPotionLines(t, "mining_fatigue",
                "\nWow, c'est une §7pierre dure§r ! \n\nJe ne peux pas la casser.",
                "Vous minez tout plus §4lentement§r,\n\nvraiment très §4lentement§r.",
                "Vous inversez la §4potion de célérité§r avec un §4œil d'araignée fermenté§r.");
        registerPotionLines(t, "acid",
                "Substance hautement §2toxique§r,\n\nÀ utiliser avec précaution.\n\nPeut causer des indigestions.",
                "Inflige des dégâts toutes les secondes.\n\nSes §2vapeurs§r empoisonnent déjà qui la tient en main.",
                "Mélangez de la §2viande putréfiée§r et une §2potion de poison§r pour obtenir un mélange hautement toxique.");
        registerPotionLines(t, "alchemist",
                "\nLe rêve de tout alchimiste,\n\ndu §7charbon§r qui devient de l'§6or§r.",
                "Transforme jusqu'à %s objets en §7Charbon§r de votre main secondaire en leur variante d'§6Or§r.",
                "Prenez un objet d'alchimiste comme la §6boule de mercure§r et une §6potion étrange§r pour réaliser ce rêve.");
        registerPotionLines(t, "giant",
                "\nFaites attention aux plafonds bas...\n\nNe regarder pas le monde de §3haut§r.",
                "Vous grandissez de manière démesurée, ce qui augmente votre allonge mais vous rend plus facile à cibler.",
                "Une simple pincée de §7poudre d'os§r dans une §7potion étrange§r suffit à stimuler une croissance hors norme.");
        registerPotionLines(t, "ignition",
                "\nIl fait §6chaud§r tout d'un coup, non ?",
                "Immole instantanément l'entité, la faisant brûler sans aucune source de chaleur externe.\n\nEffet actif : lance des §6boules de feu§r sur commande.\n\nProtège aussi du gel.",
                "Corrompez une potion de §7résistance au feu§r avec un §7œil d'araignée fermenté§r pour obtenir l'effet inverse.");
        registerPotionLines(t, "petrification",
                "\nImpossible de bouger le petit doigt.\n\nMais elle était si belle...",
                "Transforme vos membres en pierre. Vous ne pouvez plus bouger, mais vous ne ressentez plus rien : aucun dégât ne vous atteint.",
                "Faites fondre de l'§7obsidienne§r dans une potion du §7Maître Tortue§r pour figer définitivement le mouvement.");
        registerPotionLines(t, "resurrection",
                "\nLa mort n'est qu'un contretemps.\n\nIl s'agit de tromper la §dfaucheuse§r.",
                "Si vous subissez un coup fatal sous cet effet, vous êtes instantanément ramené à la vie avec une partie de votre santé.",
                "L'essence d'un §7Totem d'Éternité§r diluée dans une §7potion étrange§r permet de tromper la mort une fois de plus.");
        registerPotionLines(t, "berserk",
                "\nPlus rien d'autre ne compte que le sang.\n\nLe §cValhalla§r ouvrira peut être ces porte.",
                "Votre force physique et vitesse est décuplée, votre adrénaline vous empêche de mourir, mais faite attention au contre-coups.\n\nTant qu'il dure, votre corps refuse une autre rage.",
                "La chaleur d'une §7fleur-torche§r infusée dans une §7potion étrange§r réveillera votre rage intérieure.");
        registerPotionLines(t, "brainwashing",
                "\nIls vous écouteront, sans poser de questions.",
                "Permet de rallier les monstres morts-vivants à votre cause. Ils attaqueront vos ennemis.\n\nLes villagois mélangerons les prix.\n\nEt vous, vous perderez pieds.",
                "Un §7cerveau de zombie§r macéré dans une §7potion étrange§r suffit à prendre le contrôle de leurs esprits dociles.");
        registerPotionLines(t, "death",
                "\nIl n'y a pas d'échappatoire.\n\nC'est §8l'arrêt définitif§r...",
                "Inflige des dégâts massifs et inévitables qui consument la force vitale jusqu'à ce que mort s'ensuive.\n\nMême fermée, la fiole §8flétrit§r la main qui la tient.",
                "Inversez le miracle de la potion de §7résurrection§r en y trempant une cruelle §7rose du Wither§r.");
        registerPotionLines(t, "double_health",
                "\nDeux fois plus dur à tuer.\n\nUn second §csouffle de vie§r.",
                "Double instantanément votre jauge de santé maximale, c'est une vie qui §cabsorbe§r les dégâts mais ne se régenere pas.\n\nTant qu'il en reste, en reboire est impossible.",
                "L'abondance d'une §7pomme dorée§r combinée à un §7soin instantané puissant§r renforce considérablement votre vitalité.");
        registerPotionLines(t, "dwarf",
                "\nAttention où vous mettez les pieds !\n\nVous faites maintenant §33 pommes§r de haut.",
                "Réduit drastiquement votre taille. Vous pouvez vous faufiler partout, mais votre allonge est ridicule.",
                "Il suffit de corrompre une potion de §7géant§r avec un §7œil d'araignée fermenté§r pour inverser la croissance.");
        registerPotionLines(t, "empathy",
                "\nVotre douleur est la mienne...",
                "Vous subissez une partie des dégâts que vous infligez aux autres.\n\n§4L'empathie a un prix.§r",
                "Corrompez une potion d'§7épines§r avec un §7œil d'araignée fermenté§r pour retourner la souffrance contre son auteur.");
        registerPotionLines(t, "freezing",
                "\nVos articulations se figent.\n\nIl fait froid, non ?",
                "Gèle peu à peu la cible : elle ralentit, puis subit des dégâts de froid.\n\nLe §7cuir§r et l'§6ignition§r en protègent.",
                "Plongez une §7boule de neige§r dans une potion de §7rhume§r pour obtenir un froid véritablement mordant.");
        registerPotionLines(t, "ghost_walk",
                "\nLes murs ne sont plus que des suggestions.",
                "Vous permet de traverser les blocs solides comme si vous étiez un véritable spectre, mais vous avez une vision considérablement réduite.\n\nLa main qui la tient s'efface, et ses coups §7faiblissent§r.",
                "La tristesse d'une §7larme de Ghast§r distillée dans une §7potion étrange§r vous dématérialise partiellement.");
        registerPotionLines(t, "liquid_walker",
                "\nPourquoi §3nager§r quand on peut marcher ?",
                "Vous permet de marcher sur l'eau.\n\nPour marcher sur la lave il faudra une version plus forte.",
                "Faites bouillir un §7nénuphar§r dans une §7potion étrange§r pour apprendre à défier la physique des liquides.");
        registerPotionLines(t, "long_cooldown",
                "\nVos bras sont si §8lourds§r...",
                "Augmente drastiquement le temps de recharge pour l'utilisation de potions et l'activation d'effet actif. Ils demandent un effort colossal.",
                "Corrompez une potion de §7cooldown réduit§r avec un §7œil d'araignée fermenté§r pour ralentir vos réflexes.");
        registerPotionLines(t, "long_leg",
                "\nDes pas de géant dans un corps humain.",
                "Vous permet de franchir des blocs sans avoir à sauter, comme si vous étiez monté sur des échasses.",
                "La flexibilité d'un bout de §7bambou§r dans une §7potion étrange§r allongera votre foulée.");
        registerPotionLines(t, "love",
                "\nFaites §dl'amour§r, pas la guerre.",
                "Effet actif qui permet de se §dreproduire§r avec n'importe quelle espèce.\n\nLancée sur un mob hostile, il ne vous attaque plus. Passif ou neutre, il vous suit partout.",
                "Le parfum délicat d'un §7coquelicot§r infusé dans une §7potion étrange§r adoucit les mœurs.");
        registerPotionLines(t, "masking",
                "\n§kqssdqds§r §kq§r §kqssdq§r §kqssd§r",
                "Rend les effets invisibles.",
                "Sublimez une simple potion d'§7invisibilité§r avec un §7œil d'araignée fermenté§r pour tordre votre vision de la réalité.");
        registerPotionLines(t, "no_interaction",
                "\nRegarder sans jamais toucher.",
                "Vous empêche de casser des blocs, d'ouvrir des coffres ou de frapper des entités.",
                "Corrompez une potion de §7lavage de cerveau§r avec une §7patte de lapin§r pour devenir totalement impuissant.");
        registerPotionLines(t, "oblivion",
                "\nOù suis-je ? Qui suis-je ?\n\nC'est le §5grand vide.§r",
                "Vide une partie de votre inventaire.",
                "Plongez une §7Fleur de Broc§r dans une §7potion étrange§r pour créer un puissant amnésique liquide.");
        registerPotionLines(t, "ore_sense",
                "\nLes §6trésors§r de la terre vous appellent.",
                "Vous ressentez les minerais précieux à travers la roche, ça facilite vos sessions de minage.",
                "L'alliance d'un §7minerai de fer§r et d'une potion de §7vision nocturne§r affûtera vos sens souterrains.");
        registerPotionLines(t, "photosynthesis",
                "\nLe soleil est votre meilleur repas.\n\nVous êtes nourri par §2l'astre divin§r.",
                "Restaure lentement votre faim tant que vous vous tenez sous la lumière directe du soleil.",
                "Écrasez du §7feuillage§r dans une §7potion étrange§r pour assimiler la force des plantes.");
        registerPotionLines(t, "purification",
                "\nToute §7souillure§r doit disparaître.",
                "Nettoie instantanément tous les effets négatifs sans toucher à vos bonus actifs.",
                "Un §7seau de lait§r concentré et stabilisé dans une §7potion étrange§r purgera votre organisme.");
        registerPotionLines(t, "reactivation",
                "\nLe §6temps§r est de votre côté.",
                "Multiplie par %s le temps restant de tous les effets actifs, sans dépasser %s.",
                "Le pouvoir solaire d'un §7tournesol§r ajouté à une potion de §7cooldown réduit§r force le destin.");
        registerPotionLines(t, "resonance",
                "\nVous émettez une certaine onde, les entités l'imitent.",
                "Vous transmettez vos effets actifs aux entités qui se trouvent à une certaine distance.",
                "Réduisez un §7éclat d'écho§r en poudre dans une §7potion étrange§r pour réveiller cette capacité.");
        registerPotionLines(t, "infinity",
                "\nLa matière se renouvelle d'elle-même.\n\n§5La source sans limites.§r",
                "Vos effets actifs prennent une durée infinie, mais chacun prend %s de vos cœurs. S'ils n'y suffisent pas, §4vous mourez§r, et rien ne vous sauvera.\n\nÀ la mort, votre nouveau corps retrouve ses cœurs, §cmais perd ces effets§r.\n\nLa tenir en main §8accélère votre temps§r.",
                "Ce pouvoir divin ne s'obtient que par le biais de l'§5alchimie avancée§r.");
        registerPotionLines(t, "rust",
                "\nL'acier se §6détériore§r, le fer se §6brise§r.",
                "Ronge rapidement la durabilité des armures de l'entité affectée.",
                "Faites dissoudre un §7fragment d'oxydation§r dans une §7potion étrange§r pour créer ce fléau du métal.");
        registerPotionLines(t, "saturation",
                "\nUn §cfestin§r digne d'un roi en une gorgée.",
                "Remplit progressivement votre barre de saturation.",
                "Le sucre naturel d'une §7betterave§r concentré dans une §7potion étrange§r vous coupera l'appétit pour de bon.");
        registerPotionLines(t, "short_cooldown",
                "\nVos bras sont si §6lourds§r...",
                "Diminue drastiquement le temps de recharge pour l'utilisation de potions et l'activation d'effet actif. Ils demandent si peu d'effort.",
                "L'énergie d'un §7tournesol§r infusée dans une §7potion étrange§r boostera votre dextérité.");
        registerPotionLines(t, "stun",
                "\nVotre cerveau vient de faire un §8court-circuit§r.",
                "Paralyse partiellement l'entité pendant un court instant, l'empêchant de faire la moindre action.",
                "Le choc électrique d'un bloc de §7cuivre chargé§r libéré dans une §7potion étrange§r assomme à coup sûr.");
        registerPotionLines(t, "teleportation",
                "\nOù allez-vous §5atterrir§r cette fois ?",
                "Vous téléporte de manière aléatoire.\n\nMais si vous avez une version pus forte, vous serez téléporté pour sûr chez vous.",
                "L'instabilité naturelle d'une §7perle de l'Ender§r diluée dans une §7potion étrange§r provoque des bonds dans l'espace.");
        registerPotionLines(t, "thorns",
                "\nQui s'y frotte s'y §2pique§r.",
                "Fait pousser des épines sur votre peau. Les ennemis qui vous frappent au corps-à-corps subissent des dégâts.",
                "Le jus d'un §7cactus§r pressé dans une §7potion étrange§r durcira votre épiderme.");
        registerPotionLines(t, "unstable",
                "\nAttention, ça va §6péter§r !",
                "Effet extrêmement instable, vous avez de forte chances d'exploser, une chose est sur, rien de bon ne vient de cet effet.\n\nLa fiole tremble tant qu'elle peut vous glisser des mains.",
                "Si vous faite n'importe quoi avec vos recettes, vous risquez de créer cette potion.");
        registerPotionLines(t, "vampirism",
                "\nLeur douleur est votre remède.\n\n§cDu sang pour du sang.§r",
                "Une portion des dégâts que vous infligez à vos ennemis vous est rendue sous forme de points de vie, mais vous brûler au soleil.",
                "Une macabre §7poche de sang§r mélangée à une §7potion étrange§r réveille la soif de l'hémoglobine.");
        registerPotionLines(t, "xp_boost",
                "\nChaque leçon est gravée dans le marbre.",
                "Augmente drastiquement la quantité d'expérience que vous récoltez depuis n'importe quelle source.",
                "La sagesse contenue dans le §7Lapis-lazuli§r se libère lorsqu'il est plongé dans une §7potion étrange§r.");
        registerPotionLines(t, "xp_reduction",
                "\nDeux fois plus de travail pour la même expérience.",
                "Diminue drastiquement la quantité d'expérience que vous récoltez depuis n'importe quelle source.",
                "L'amertume d'un §7œil fermenté§r altère les propriétés d'une potion de §7boost d'XP§r.");
        registerPotionLines(t, "xp_life",
                "\nVotre savoir coule dans vos veines.",
                "Votre vie est remplacé par votre bar d'expérience.\n\nLe savoir devient votre chair !\n\nEn main, elle §2boit§r une part de l'expérience que vous gagnez.",
                "Le croisement d'une §7tranche de melon scintillant§r et d'une potion de §7boost d'XP§r convertit l'esprit en chair.");
        registerPotionLines(t, "zeus",
                "\nLa foudre frappe toujours deux fois.",
                "Vos attaques invoque la colère de §3Zeus§r sur la cible, vous pouvez aussi l'invoquer manuellement.\n\nEn main, elle vous charge d'électricité : fuyez §3l'eau§r et la pluie.",
                "Associez de la mystique §7Materia Prima§r à une potion d'§7étourdissement§r pour invoquer la foudre.");
        registerPotionLines(t, "cold",
                "\n§3Brrrr§r... Prévoyez un manteau.",
                "Vous toussez de manière aléatoire, transmettant ainsi votre maladie a d'autre entité.\n\nLa tenir en main §3engourdit§r les doigts : vous minez moins vite.",
                "Une banale §7boule de neige§r fondue dans une §7potion étrange§r refroidira les ardeurs de n'importe qui.");
        registerPotionLines(t, "clumsiness",
                "\n§7Oups§r, je l'ai encore fait tomber.",
                "Force la cible à lâcher aléatoirement les objets qu'elle tient en main.",
                "Corrompez une §7potion d'alcool§r avec un §7œil d'araignée fermenté§r pour obtenir cette mixture chaotique.");
        registerPotionLines(t, "asthma",
                "\nL'air semble si §8épais§r...",
                "Réduit votre barre d'oxygène si vous courez, même à l'air libre. Vous infligeant des dégâts de suffocation si vous manquez d'air.",
                "Un §7poumon de zombie§r macéré dans une §7potion étrange§r obstruera vos voies respiratoires.");
        registerPotionLines(t, "paranoia",
                "\nAvez-vous entendu ce bruit ?",
                "Fait entendre à la cible des bruits de monstres effrayants qui n'existent pas.",
                "Une §7tête de Creeper§r infusée dans une §7potion étrange§r éveille vos peurs les plus sombres.");
        registerPotionLines(t, "medusa",
                "\nNe la regardez pas dans les yeux !\n\nElle a le §2regard§r qui tue...",
                "Pétrifie, si vous le souhaitez, toute entité qui croise votre regard.",
                "Catalysez une puissante potion de §7pétrification§r avec de la §7Materia Prima§r pour transmettre la malédiction.");
        registerPotionLines(t, "chronos",
                "\nLe temps n'attend personne.\n\nSauf §3vous§r...",
                "Arrête le temps autour de vous, si vous le souhaitez : créatures, joueurs, objets et blocs s'y figent. Rien ne peut y être cassé, posé ni blessé, pas même par vous.\n\nLes §3boss§r y échappent.",
                "Mêlez de la §7Materia Prima§r à une §7potion de rappel§r : ce n'est plus vous qui remontez le temps, c'est lui qui s'arrête.");
        registerPotionLines(t, "midas",
                "\nTout ce qui §6brille§r... coûte cher.",
                "Transforme les armures et armes dans leurs version dorée...\n\nL'§6or§r pèse déjà lourd dans la main : impossible de sauter ou de nager.",
                "L'amplification d'une potion d'§7alchimiste§r avec de la §7Materia Prima§r rend la transmutation incontrôlable.");
        registerPotionLines(t, "active_teleport",
                "\nUn §5clignement d'œil§r et vous y êtes.",
                "Vous téléporte instantanément, lorsque vous en avez envie, à l'endroit exact que vous regardez (dans une limite de portée).",
                "Le soufre volatil d'une §7boule de soufre§r stabilise les effets chaotiques d'une potion de §7téléportation§r.");
        registerPotionLines(t, "hydrophobia",
                "\nL'§8eau§r brûle comme de l'acide.",
                "Inflige de lourds dégâts continus si la cible entre en contact avec de l'eau ou la pluie.",
                "Corrompre une potion d'§7apnée§r avec un §7œil d'araignée fermenté§r rendra toute goutte d'eau mortelle.");
        registerPotionLines(t, "zombie_contagion",
                "\nVous avez été mordus...\n\nIl n'existe pas d'échappatoire.",
                "Vous étés infectés par la contagion des zombies, vous vous transformer bientôt en zombie",
                "La corruption d'une §7viande putréfiée§r laissée à pourrir dans une §7potion étrange§r.");
        registerPotionLines(t, "magnetism",
                "\nTout vient à point à qui sait attirer.",
                "Aspire tous les objets au sol situés dans un large rayon autour de vous.",
                "L'attraction d'un lourd §7lingot de fer§r plongé dans une §7potion étrange§r magnétise votre corps.");
        registerPotionLines(t, "reality_check",
                "\nPourquoi tout est si §5lourd§d ??",
                "Dissipe instantanément toutes les illusions, votre inventaire est plein, donc vous êtes lourd.",
                "L'écrasante présence d'une §7enclume§r infusée dans une §7potion étrange§r vous ramène à la réalité.");

        registerPotionLines(t, "bouncing",
                "\nUn, deux, trois...\n\n§2Boing§r !",
                "Vous rebondissez sur le sol et les murs, sans dégâts de chute. La version forte rebondit autant qu'un bloc de slime.\n\nS'accroupir annule le rebond... et sa protection.",
                "Une §7boule de slime§r fondue dans une §7potion étrange§r rend votre corps élastique.");
        registerPotionLines(t, "recall",
                "\nTout ceci n'a peut-être jamais eu lieu.",
                "Quand l'effet se termine, vous revenez à l'endroit où vous l'avez bu, avec votre vie de ce moment-là.\n\n§4Boire du lait ou mourir annule le retour.§r",
                "Réglez une potion de §7téléportation§r avec une §7horloge§r pour qu'elle vous ramène au bon moment.");
        registerPotionLines(t, "activation",
                "\nVous avez un §cbon courant§r.",
                "Vous alimentez tout ce que vous touchez comme un §cbloc de redstone§r : lampes, portes, pistons, rails...\n\n§4Gardez vos distances avec la TNT.§r",
                "Dissolvez un §cbloc de redstone§r dans une §7potion étrange§r pour devenir une source d'énergie.");
        registerPotionLines(t, "echolocation",
                "\nFermez les yeux.\n\nÉcoutez.",
                "Vous émettez régulièrement une onde qui dessine le contour des créatures proches, même invisibles ou derrière un mur.\n\nVous seul les voyez.",
                "Une §7aile de chauve-souris§r macérée dans une §7potion étrange§r vous apprend à voir par le son.");
        registerPotionLines(t, "warden_echo",
                "\nLes profondeurs ont trouvé leur §3voix§r.",
                "Révèle les créatures comme l'écholocalisation.\n\nSur commande, libère l'§3attaque sonique du Warden§r droit devant vous : elle traverse murs et armures et touche tout sur sa ligne.",
                "Amplifiez une potion d'§7écholocalisation§r avec de la §7poudre lumineuse§r.");
        registerPotionLines(t, "weight",
                "\nCe n'est pas vous qui avez grossi, c'est la §8gravité§r.",
                "Trop lourd pour sauter ou nager : dans l'eau, vous coulez et marchez au fond.\n\nL'eau vous porte juste assez pour y sauter. Sur terre, il faut §7Saut amélioré§r.\n\n§4Surveillez votre souffle.§r",
                "Corrompez une potion de §7chute lente§r avec un §7œil d'araignée fermenté§r pour que le sol vous réclame.");
        registerPotionLines(t, "counter_effect",
                "\nRien n'entre. Rien ne change.",
                "Bloque tout nouvel effet, §2bon§r comme §4mauvais§r, sauf s'il est d'un niveau supérieur au sien. La version forte bloque aussi les effets de niveau II.\n\nLes effets déjà présents restent.",
                "Scellez une potion de §7purification§r avec un §7rayon de miel§r, comme on cire le cuivre.");

        // Potions de base Minecraft
        registerPotionLines(t, "fire_resistance",
                "\nUn §6bain de lave§r n'a jamais fait de mal à personne.",
                "Vous immunise totalement contre les dégâts de feu, de lave et d'embrasement.\n\nIdéal pour un séjour dans le Nether.",
                "Faites fondre un §7bloc de magma§r dans une §7potion étrange§r pour ignorer la chaleur de ce monde.");
        registerPotionLines(t, "regeneration",
                "\nVos plaies se referment à vue d'œil.",
                "Restaure progressivement vos points de vie au fil du temps sans avoir besoin de manger.",
                "L'essence d'une §7pomme dorée§r infusée dans une §7potion étrange§r stimule votre guérison naturelle.");
        registerPotionLines(t, "strength",
                "\nVous vous sentez capable de soulever des montagnes.",
                "Augmente considérablement les dégâts infligés par vos attaques de mêlée.",
                "L'énergie explosive d'une §7étoile de feu d'artifice§r infusée dans une §7potion étrange§r décuplera votre force musculaire.");
        registerPotionLines(t, "swiftness",
                "\nLe vent souffle dans vos oreilles.",
                "Augmente votre vitesse de déplacement et élargit légèrement votre champ de vision.",
                "L'énergie d'un simple morceau de §7sucre§r dissous dans une §7potion étrange§r accélère votre rythme cardiaque.");
        registerPotionLines(t, "poison",
                "\nUn goût amer qui vous ronge de l'intérieur.",
                "Vous inflige des dégâts réguliers sur la durée, mais ne peut pas vous achever. L'effet s'arrête à un demi-cœur.",
                "Faites macérer un §7légume empoisonnée§r dans une §7potion étrange§r pour en extraire le venin toxique.");
        registerPotionLines(t, "healing",
                "\nUn soulagement pur et immédiat.",
                "Restaure instantanément une partie de vos points de vie.\n\n§4Blesse§r les créatures mort-vivantes.",
                "Le jus radieux d'une §7tranche de melon scintillant§r infusé dans une §7potion étrange§r referme vos blessures sur-le-champ.");
        registerPotionLines(t, "night_vision",
                "\nLes ténèbres n'ont plus aucun secret pour vous.",
                "Illumine la zone autour de vous, vous permettant de voir parfaitement dans l'obscurité totale et sous l'eau.",
                "Croquez dans le pouvoir d'une §7carotte dorée§r distillée dans une §7potion étrange§r pour percer l'obscurité.");
        registerPotionLines(t, "invisibility",
                "\nOù êtes-vous passé ?",
                "Rend votre corps complètement invisible aux yeux des autres.\n\n§4Attention, vos armures et objets tenus restent visibles.§r",
                "Corrompez une potion de §7vision nocturne§r avec un §7œil fermenté§r pour tromper la lumière elle-même.");
        registerPotionLines(t, "water_breathing",
                "\nVos poumons s'adaptent aux profondeurs.\n\n§3Ouïes éphémères.§r",
                "Empêche votre barre d'oxygène de se vider sous l'eau, vous permettant de rester immergé indéfiniment.",
                "Gonflez une §7potion étrange§r avec un §7poisson-globe§r pour respirer comme un habitant des océans.");
        registerPotionLines(t, "leaping",
                "\nLa gravité a moins d'emprise sur vous.",
                "Augmente la hauteur de vos sauts de manière significative et réduit les dégâts de chute que vous subissez.",
                "La chance d'une §7patte de lapin§r infusée dans une §7potion étrange§r vous donnera des ressorts sous les pieds.");
        t.add("effect.potions-n-rituals.turtle_master", "Maitre Tortue");
        registerPotionLines(t, "turtle_master",
                "\nLent, mais totalement indestructible.",
                "Réduit drastiquement votre vitesse de déplacement, mais vous accorde une résistance inébranlable aux dégâts physiques.",
                "Faites bouillir une §7carapace de tortue§r dans une §7potion étrange§r pour adopter la sagesse et la robustesse du reptile.");
        registerPotionLines(t, "slow_falling",
                "\nPlus léger qu'un flocon de neige.",
                "Ralentit considérablement votre vitesse de chute, vous immunisant totalement contre les dégâts d'atterrissage.",
                "Les restes d'un chasseur nocturne, une §7membrane de Phantom§r, dilués dans une §7potion étrange§r allégeront votre corps.");
        registerPotionLines(t, "weakness",
                "\nVos bras vous abandonnent.",
                "Réduit considérablement les dégâts que vous infligez au corps-à-corps.\n\nUtile pour soigner les villageois zombies.",
                "La moisissure d'un §7œil d'araignée fermenté§r diluée dans une simple fiole d'§7eau§r affaiblit tout organisme.");
        registerPotionLines(t, "slowness",
                "\nComme marcher dans de la mélasse.",
                "Diminue grandement votre vitesse de déplacement et réduit légèrement votre champ de vision.",
                "La corruption d'une potion de §7vitesse§r par un §7œil fermenté§r vous privera de tout votre élan.");
        registerPotionLines(t, "harming",
                "\nUne douleur fulgurante et instantanée.",
                "Inflige des dégâts magiques instantanés qui ignorent la plupart des armures.\n\n§2Soigne les créatures mort-vivantes.§r",
                "Pervertissez une potion de §7soin§r à l'aide d'un §7œil fermenté§r pour transformer le remède en poison mortel.");

        // Élixirs Permanents
        registerPotionLines(t, "perm_health",
                "\nVotre corps change, jusqu'à son dernier souffle.",
                "Augmente votre nombre de cœurs maximum.\n\nCe don est lié à votre enveloppe corporelle : §cla mort l'efface§r.",
                "Ce puissant élixir ne peut être §cobtenu que via des rituels alchimiques§r longs, obscurs et coûteux.");
        registerPotionLines(t, "perm_speed",
                "\nRapide, à chaque instant de votre vie.",
                "Augmente votre vitesse de déplacement de base.\n\nVos jambes ne se fatigueront plus, tant que vous garderez §cce corps§r.",
                "La maîtrise absolue du mouvement est une magie §3obtenue uniquement via des rituels alchimiques§r complexes.");
        registerPotionLines(t, "perm_strength",
                "\nLes dieux vous ont béni.",
                "Augmente la puissance de tous vos coups au corps-à-corps.\n\nRien ne pourra vous résister, §csauf la mort§r : un nouveau corps repart de zéro.",
                "Une telle puissance brute doit être §cobtenue via des rituels alchimiques§r d'une précision et d'une dangerosité absolues.");

        // --- AJOUTS CITRINITAS (CitrinitasBookItem) ---
        t.add("book.potions-n-rituals.citrinitas.chapter.rituals", "Les Rituels");

        t.add("book.potions-n-rituals.page.citrinitas.skeleton_horse", "Cheval Squelette");
        t.add("book.potions-n-rituals.page.citrinitas.skeleton_horse.desc", "Des os blanchis se relèvent, et hennissent.\n\nInvoque un cheval squelette.");
        t.add("book.potions-n-rituals.page.citrinitas.ancient_debris", "Débris Antiques");
        t.add("book.potions-n-rituals.page.citrinitas.ancient_debris.desc", "La terre rend ce que le Nether gardait.\n\nDonne un débris antique, source de Netherite.");
        t.add("book.potions-n-rituals.page.citrinitas.random_effect", "Effet Aléatoire");
        t.add("book.potions-n-rituals.page.citrinitas.random_effect.desc", "Le destin goûte votre potion et rend ce qu'il veut.\n\nEffet aléatoire sur vous. Ni eau, ni potion étrange.");
        t.add("book.potions-n-rituals.page.citrinitas.summon_thunderstorm", "Orage");
        t.add("book.potions-n-rituals.page.citrinitas.summon_thunderstorm.desc", "Le ciel se souvient de sa colère.\n\nDéclenche un violent orage.");
        t.add("book.potions-n-rituals.page.citrinitas.echo_shard", "Éclat d'Écho");
        t.add("book.potions-n-rituals.page.citrinitas.echo_shard.desc", "Un cri ancien se fige en cristal.\n\nDonne un éclat d'écho.");
        t.add("book.potions-n-rituals.page.citrinitas.summon_night", "Nuit");
        t.add("book.potions-n-rituals.page.citrinitas.summon_night.desc", "Le jour cède avant son heure.\n\nFait tomber la nuit.");
        t.add("book.potions-n-rituals.page.citrinitas.nether_gate", "Portail du Nether");
        t.add("book.potions-n-rituals.page.citrinitas.nether_gate.desc", "Le sang ouvre la voie.\n\nVous mène au Nether, contre presque toute votre vie.");
        t.add("book.potions-n-rituals.page.citrinitas.seal_nether", "Sceau du Nether");
        t.add("book.potions-n-rituals.page.citrinitas.seal_nether.desc", "Ce qui fut ouvert se referme.\n\nScelle le Nether et en interdit l'accès.");
        t.add("book.potions-n-rituals.page.citrinitas.phoenix_quill", "Plume de Phénix");
        t.add("book.potions-n-rituals.page.citrinitas.phoenix_quill.desc", "Elle commande, et vous payez.");
        t.add("book.potions-n-rituals.page.citrinitas.perm_health", "Élixir de Vie Permanent");
        t.add("book.potions-n-rituals.page.citrinitas.perm_health.desc", "Plus de cœurs, jusqu'à la tombe.");
        t.add("book.potions-n-rituals.page.citrinitas.perm_strength", "Élixir de Force Permanent");
        t.add("book.potions-n-rituals.page.citrinitas.perm_strength.desc", "Des coups de titan, jusqu'à la tombe.");
        t.add("book.potions-n-rituals.page.citrinitas.perm_speed", "Élixir de Vitesse Permanent");
        t.add("book.potions-n-rituals.page.citrinitas.perm_speed.desc", "Le pas du vent, jusqu'à la tombe.");
        t.add("book.potions-n-rituals.page.citrinitas.infinity", "Infini");
        t.add("book.potions-n-rituals.page.citrinitas.infinity.desc", "Le flacon oublie de se vider.\n\nDonne une potion d'Infinité.");

        // --- AJOUTS ALBEDO (AlbedoBookItem) ---
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.path", "Chemin vers le Citrinitas");
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.rituals", "Rituel");
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.talisman", "Talisman");
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.artifacts", "Les Artefacts");

        // Textes des pages
        t.add("book.potions-n-rituals.page.nether_gate.text", "Le Nether dort sous un seuil de sang. Tracez-le, puis tuez une créature en son sein.\n\n§4Il prendra presque toute votre vie.§r\n\nPartez en pleine santé.");
        t.add("book.potions-n-rituals.page.nether_gate.warning.title", "Sans Retour");
        t.add("book.potions-n-rituals.page.nether_gate.warning.open", "Ce seuil ne se franchit que dans un sens. Emportez de quoi bâtir et allumer un portail, ou l'enfer vous gardera longtemps.");
        t.add("book.potions-n-rituals.page.nether_gate.warning", "Ce seuil ne se franchit que dans un sens : le Nether est scellé, et aucun portail ne s'y allumera. Sans talisman, l'enfer vous gardera longtemps.");
        t.add("book.potions-n-rituals.page.how_to_obtain", "Sa Confection");
        t.add("book.potions-n-rituals.page.how_it_works", "Ses Vertus");
        t.add("book.potions-n-rituals.page.ritual_pattern", "Le Tracé");
        t.add("book.potions-n-rituals.page.talisman_recipe", "Recette du Talisman");
        t.add("book.potions-n-rituals.page.talisman.desc", "Une coquille avide d'âmes. Tout grand artefact naît d'elle.");
        t.add("book.potions-n-rituals.page.talisman.more", "Tuez : chaque vie ôtée nourrit le talisman. Repu, il devient un §2Talisman Chargé§r.");

        // --- AJOUTS ARTEFACTS (Chapitre : Les Artefacts) ---
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.artifact_page", "Les Artefacts");
        t.add("book.potions-n-rituals.page.artifact.alchemical_bag.desc", "Son fond s'ouvre sur un lieu qui n'est pas ici. Vos objets y dorment.");
        t.add("book.potions-n-rituals.page.artifact.alchemical_bag.craft", "Nourrissez un sac d'un talisman : il n'aura plus de fond.");
        t.add("book.potions-n-rituals.page.artifact.spirit_mirror.desc", "L'autre côté vous regarde.\n\nMène à une autre dimension.");
        t.add("book.potions-n-rituals.page.artifact.nether_seal_breaker.desc", "Brise le sceau du Nether et ouvre un portail. Rien n'est éternel.");
        t.add("book.potions-n-rituals.page.artifact.nether_seal_breaker.craft", "Chaque contrée du Nether garde un bloc de cette clé.");
        t.add("book.potions-n-rituals.page.artifact.decoy.desc", "Un double sans âme. Les monstres s'y acharnent, et vous oublient.");
        t.add("book.potions-n-rituals.page.artifact.alchemical_stone.desc", "Infusée d'une potion, elle en offre l'effet au sol. Main ou distributeur, peu lui importe.");
        t.add("book.potions-n-rituals.page.artifact.breakable_potion.desc", "Elle guette votre douleur : gardée sur vous, un §4coup§r la brise.");
        t.add("book.potions-n-rituals.page.artifact.breakable_potion.more", "Éclat d'améthyste et potion jetable, à l'alambic.\n\nUne seule fiole par coup, puis %s d'attente.\n\n%s de la durée, et aucun secours contre un coup mortel.");
        t.add("book.potions-n-rituals.page.artifact.gauntlet.desc", "Cinq pierres, un poing. Il ne les use pas, mais certaines le rongent.");
        t.add("book.potions-n-rituals.page.artifact.gauntlet.craft", "À l'établi, offrez-lui des pierres alchimiques. Il refuse la §7Résurrection§r.");
        t.add("book.potions-n-rituals.page.artifact.invisibility_ring.desc", "Au doigt, il efface jusqu'à votre ombre : vous êtes invisible.");
        t.add("book.potions-n-rituals.page.artifact.invisibility_cloak.desc", "Tissée de brume et d'oubli, elle vous rend invisible.");
        t.add("book.potions-n-rituals.page.artifact.phoenix_quill.desc", "Vos §4commandes§r s'accomplissent, et votre chair paie.");
        t.add("book.potions-n-rituals.page.artifact.lock.desc", "Un serment de fer. Vos coffres ne s'ouvriront plus qu'à sa clé.");
        t.add("book.potions-n-rituals.page.artifact.key.desc", "Sœur du cadenas. Elle seule défait ce qu'il a scellé.");
        t.add("book.potions-n-rituals.page.artifact.key.craft", "Posez le cadenas : sa clé naîtra.");

        // --- VIEILLISSEMENT (potions) ---
        registerPotionLines(t, "rejuvenation",
                "\nLe temps recule, le temps d'une gorgée.",
                "Rajeunit celui qui la boit, peu à peu. Elle rajeunit aussi les créatures (même adultes) et guérit les zombies villageois.",
                "Une §6fleur dorée§r, qui fige la croissance des petits, dans une §6potion étrange§r.");
        registerPotionLines(t, "senescence",
                "\nCe qui est neuf finit toujours par s'user.",
                "Fait vieillir celui qui la boit. Les jeunes créatures grandissent d'un coup, les adultes deviennent stériles, les autres s'épuisent.\n\nUtilisée avec une pierre alchimique, elle §8oxyde le cuivre§r et §8effrite la pierre§r.",
                "Corrompez une potion de §7Rajeunissement§r avec un §7œil d'araignée fermenté§r.");

        // --- AJOUTS RUBEDO (RubedoBookItem) ---
        t.add("book.potions-n-rituals.rubedo.chapter.aging", "Le Vieillissement");
        t.add("book.potions-n-rituals.rubedo.aging.stages.title", "Les Quatre Âges");
        t.add("book.potions-n-rituals.rubedo.aging.stages.body", "Quatre âges traversent la chair.\n\n§2Jeunesse§r : vous vieillissez vite et apprenez peu.\n§2Âge adulte§r : le sable coule sans hâte.\n§2Âge mûr§r : il ralentit, mais le corps s'use. Asthme, moins de vie, plus d'expérience et des potions plus durables.\n§2Sénescence§r : tout cela, en pire.");
        t.add("book.potions-n-rituals.rubedo.aging.accelerators.title", "Ce qui Précipite le Temps");
        t.add("book.potions-n-rituals.rubedo.aging.accelerators.body", "Trop de potions d'affilée, une mort au combat, une commande gravée à la Plume de Phénix, un grand rituel : chacun renverse une poignée de votre sable.");
        t.add("book.potions-n-rituals.rubedo.aging.death.title", "La Mort de Vieillesse");
        t.add("book.potions-n-rituals.rubedo.aging.death.body", "La Sénescence achevée, la mort frappe à votre porte %s. Vous renaîtrez jeune, au spawn du monde, et votre corps laissera des §7Cendres d'Alchimiste§r.\n\nUn §7Totem d'Éternité§r en main change cette mort en renaissance : vous rajeunissez sur place, et vos cendres restent.");
        t.add("book.potions-n-rituals.rubedo.aging.slow.title", "Ralentir le Temps");
        t.add("book.potions-n-rituals.rubedo.aging.slow.body", "Le §4sang jeune§r d'un bébé mob, tiré à la Seringue, vous rend %s de jeunesse, %s, au prix de la Paranoïa.\n\nLa potion de §2Rajeunissement§r en rend %s ; celle de §4Sénescence§r en vole %s.\n\nDans la Dimension Spirituelle, le sable ne coule plus.");
        t.add("book.potions-n-rituals.rubedo.chapter.stone", "La Pierre Philosophale");
        t.add("book.potions-n-rituals.rubedo.stone.ritual", "Le Grand Rituel");
        t.add("book.potions-n-rituals.rubedo.stone.ritual.desc", "Les trois Principes, la Materia Prima et des Cendres d'Alchimiste, par une nuit noire.");
        t.add("book.potions-n-rituals.rubedo.stone.effect", "Son Pouvoir");
        t.add("book.potions-n-rituals.rubedo.stone.effect.body", "Avalée, elle vous ramène à l'Âge Adulte et brise le sablier : vous devenez §6Éternel§r.");
        t.add("book.potions-n-rituals.rubedo.stone.limit", "Sa Limite");
        t.add("book.potions-n-rituals.rubedo.stone.limit.body", "Éternel n'est pas invincible. Mourez une seule fois (hors Résurrection, Totem ou Horcruxe) et le charme se rompt : le temps reprend son dû.");
        t.add("book.potions-n-rituals.rubedo.chapter.horcrux", "Les Horcruxes");
        t.add("book.potions-n-rituals.rubedo.horcrux.nail", "Le Clou Alchimique");
        t.add("book.potions-n-rituals.rubedo.horcrux.nail.desc", "Du fer, et une Pierre Philosophale sacrifiée : de quoi forger trois clous.");
        t.add("book.potions-n-rituals.rubedo.horcrux.bind", "La Liaison");
        t.add("book.potions-n-rituals.rubedo.horcrux.bind.body", "Clouez-y un éclat de votre âme : clic droit sur un §2mob§r, ou à l'établi avec un §2objet§r ou un §2bloc§r. Le bloc devient Horcruxe une fois posé.");
        t.add("book.potions-n-rituals.rubedo.horcrux.protection", "La Protection");
        t.add("book.potions-n-rituals.rubedo.horcrux.protection.body", "Quand vient la mort, un Horcruxe la reçoit à votre place : le mob meurt, l'objet disparaît, le bloc se brise.\n\nVous restez Éternel et gardez vos effets, mais à un demi-cœur, sans aucune aide. Un §7Totem§r en main passe en premier.");
        t.add("book.potions-n-rituals.rubedo.horcrux.backlash", "Le Contrecoup");
        t.add("book.potions-n-rituals.rubedo.horcrux.backlash.body", "Un Horcruxe détruit avant son heure (mob tué, objet brûlé ou cassé, bloc miné ou soufflé) déchire votre âme : d'énormes dégâts, où que vous soyez.");
    }

    public static void generateBookEnUsTranslations(TranslationBuilder t) {
        // --- GUIDE DE BASE (BASIC_GUIDE) ---
        t.add("book.potions-n-rituals.basic.toc", "Contents");
        t.add("book.potions-n-rituals.basic.toc2", "Touch a title, and the page will come to you:\n\n");

        t.add("book.potions-n-rituals.basic.opus.chapter", "The Great Work");
        t.add("book.potions-n-rituals.basic.opus.title", "The Way of the Alchemist");
        t.add("book.potions-n-rituals.basic.opus.body", "Four colors lead to the Great Work: §8Black§r, §7White§r, §6Yellow§r and §4Red§r.\n\nFollow them in order. Those who skip a step end as ashes.");

        t.add("book.potions-n-rituals.basic.nigredo.chapter", "I. The Work in Black");
        t.add("book.potions-n-rituals.basic.nigredo.title", "♄ I. Nigredo");
        t.add("book.potions-n-rituals.basic.nigredo.body", "Before creating, let things rot.\n\nTear from the world its three Principles: Sulfur, Mercury and Salt. United, they form the §5Materia Prima§r, flesh of all things.");
        t.add("book.potions-n-rituals.basic.nigredo.sulfur", "🜍 Sulfur");
        t.add("book.potions-n-rituals.basic.nigredo.mercury", "☿ Mercury");
        t.add("book.potions-n-rituals.basic.nigredo.salt", "🜔 Salt");
        t.add("book.potions-n-rituals.basic.nigredo.materia", "Materia Prima");

        t.add("book.potions-n-rituals.basic.miasma.chapter", "The Miasma");
        t.add("book.potions-n-rituals.basic.miasma.residue.title", "Miasmatic Residue");
        t.add("book.potions-n-rituals.basic.miasma.residue.body", "Every Art leaves its filth. Brewing and mixing can cover the ground with a residue that piles up in layers. It poisons whoever comes near, turns grass barren and kills flowers; some are reborn as Wither Roses.\n\n§4Never break it§r: gather each layer with a §2Bucket§r. Pour it elsewhere, or throw it into lava, fire or a cactus.");
        t.add("book.potions-n-rituals.basic.miasma.body.title", "Blackened Blood");
        t.add("book.potions-n-rituals.basic.miasma.body.body", "Potions, elixirs and residues fill you with Miasma. At %s, %s, %s and %s, a new ill is added.\n\nAway from residues, it fades. §2Milk§r and §2Purification§r drive it out.");
        t.add("book.potions-n-rituals.basic.aging.chapter", "The Passing of Time");
        t.add("book.potions-n-rituals.basic.aging.stages.title", "The Hourglass");
        t.add("book.potions-n-rituals.basic.aging.stages.body", "Each dawn steals a grain from you. Your age is written above your inventory.\n\nAfter §2Youth§r and adulthood, the body wears out: fewer hearts, short breath... then §4death§r.");
        t.add("book.potions-n-rituals.basic.aging.slow.title", "Cheating Time");
        t.add("book.potions-n-rituals.basic.aging.slow.body", "Too many potions in a row, a death in combat, and the sand rushes out.\n\nThe §4young blood§r of a baby mob returns a few grains, %s. The true remedies come later.");
        t.add("book.potions-n-rituals.nigredo.craft.chapter", "Know-How");
        t.add("book.potions-n-rituals.nigredo.craft.mixing.title", "Mixing");
        t.add("book.potions-n-rituals.nigredo.craft.mixing.body", "An empty §2cauldron§r welcomes up to three potions. Their souls blend and share their duration.\n\n§4Beyond two effects, balance good and evil. If it smokes, empty it fast!§r");
        t.add("book.potions-n-rituals.nigredo.craft.dipping.title", "Dipping");
        t.add("book.potions-n-rituals.nigredo.craft.dipping.body", "One dose from the cauldron seeps into:\n\n• an empty §2bottle§r\n\n• a stack of §2arrows§r\n\n• eight Alchemical §2Stones§r, if their power exists\n\nThe greatest powers seep into fewer.");
        t.add("book.potions-n-rituals.nigredo.craft.imbuing.title", "Weapons and Meals");
        t.add("book.potions-n-rituals.nigredo.craft.imbuing.body", "At a crafting table, a potion can haunt:\n\n• an unenchanted §2weapon§r: its next hits carry it.\n\n• a §2meal§r: whoever eats it receives it.");
        t.add("book.potions-n-rituals.nigredo.craft.syringe.title", "The Syringe");
        t.add("book.potions-n-rituals.nigredo.craft.syringe.craft", "A glass bottle, an iron nugget, and few scruples.");
        t.add("book.potions-n-rituals.nigredo.craft.blood.title", "Blood");
        t.add("book.potions-n-rituals.nigredo.craft.blood.body", "Hit a creature with the syringe: it yields its effects or, if it has none, its §4blood§r. Right-click to turn it on yourself.\n\nPoured on the ground, blood draws §4rituals§r.");
        t.add("book.potions-n-rituals.nigredo.craft.echo.title", "The Echo Bottle");
        t.add("book.potions-n-rituals.nigredo.craft.echo.body", "In a brewing stand, an §2echo shard§r changes an empty bottle. Sculk sometimes hides one.\n\nDraw with it from an §2XP Life§r store. Shattered, it returns everything to its thrower.");
        t.add("book.potions-n-rituals.citrinitas.how.chapter", "Performing a Ritual");
        t.add("book.potions-n-rituals.citrinitas.how.pedestal.title", "The Pedestal");
        t.add("book.potions-n-rituals.citrinitas.how.pedestal.body", "Its purpur comes from the §2End§r.\nPlace the offering. The §2carpet§r gives its color.");
        t.add("book.potions-n-rituals.citrinitas.how.pattern.title", "The Tracing");
        t.add("book.potions-n-rituals.citrinitas.how.pattern.body", "Trace it flat, the §2top of the page facing north§r.\n\nOfferings go on pedestals. Blood and blocks rest on the bare ground.");
        t.add("book.potions-n-rituals.citrinitas.how.trigger.title", "The Spark");
        t.add("book.potions-n-rituals.citrinitas.how.trigger.body", "§4Flint and steel§r: light a pedestal of the pattern.\n\n§4Sacrifice§r: take a life on the pattern.\n\n§4Lightning§r: let the sky strike the pattern.");
        t.add("book.potions-n-rituals.citrinitas.how.price.title", "The Price");
        t.add("book.potions-n-rituals.citrinitas.how.price.body", "Stay within 10 blocks. Every offering is devoured.\n\nA ritual that refuses you whispers a §2hint§r.\n\n§4Disturbed before the end, it explodes.§r");
        t.add("book.potions-n-rituals.sheet.title", "Conditions");
        t.add("book.potions-n-rituals.unit.seconds", "%s s");
        t.add("book.potions-n-rituals.unit.minutes", "%s min");
        t.add("book.potions-n-rituals.unit.minutes_seconds", "%s min %s s");
        t.add("book.potions-n-rituals.unit.every.always", "at will");
        t.add("book.potions-n-rituals.unit.every.day", "once a day");
        t.add("book.potions-n-rituals.unit.every.days", "once every %s days");
        t.add("book.potions-n-rituals.unit.every.time", "once every %s");
        t.add("book.potions-n-rituals.unit.age.hours", "%s h");
        t.add("book.potions-n-rituals.unit.age.day", "1 day");
        t.add("book.potions-n-rituals.unit.age.days", "%s days");
        t.add("book.potions-n-rituals.unit.percent", "%s%%");
        t.add("book.potions-n-rituals.sheet.catalyst.ignite", "Flint and steel");
        t.add("book.potions-n-rituals.sheet.catalyst.kill", "By sacrifice");
        t.add("book.potions-n-rituals.sheet.catalyst.suicide", "By your death");
        t.add("book.potions-n-rituals.sheet.catalyst.thunder_strike", "By lightning");
        t.add("book.potions-n-rituals.sheet.catalyst.moonlight", "By moonlight");
        t.add("book.potions-n-rituals.sheet.xp.min", "Level %s or more");
        t.add("book.potions-n-rituals.sheet.xp.max", "Level %s at most");
        t.add("book.potions-n-rituals.sheet.xp.range", "Level %s to %s");
        t.add("book.potions-n-rituals.sheet.health.min", "From %s hearts");
        t.add("book.potions-n-rituals.sheet.health.max", "Max. %s hearts");
        t.add("book.potions-n-rituals.sheet.health.range", "%s to %s hearts");
        t.add("book.potions-n-rituals.sheet.height.min", "Y = %s or more");
        t.add("book.potions-n-rituals.sheet.height.max", "Y = %s at most");
        t.add("book.potions-n-rituals.sheet.height.range", "Y = %s to %s");
        t.add("book.potions-n-rituals.sheet.brightness.min", "Light %s or more");
        t.add("book.potions-n-rituals.sheet.brightness.max", "Light %s at most");
        t.add("book.potions-n-rituals.sheet.brightness.range", "Light %s to %s");
        t.add("book.potions-n-rituals.sheet.time", "%s to %s");
        t.add("book.potions-n-rituals.sheet.weather.rain", "In the rain");
        t.add("book.potions-n-rituals.sheet.weather.thunder", "In a thunderstorm");
        t.add("book.potions-n-rituals.sheet.weather.clear", "In clear weather");
        t.add("book.potions-n-rituals.sheet.dimension", "In %s");
        t.add("book.potions-n-rituals.sheet.dimension.overworld", "the Overworld");
        t.add("book.potions-n-rituals.sheet.dimension.the_nether", "the Nether");
        t.add("book.potions-n-rituals.sheet.dimension.the_end", "the End");
        t.add("book.potions-n-rituals.sheet.biome", "Biome: %s");
        t.add("book.potions-n-rituals.sheet.effect", "Effect: %s %s");
        t.add("book.potions-n-rituals.sheet.offhand", "Offhand: %s");
        t.add("book.potions-n-rituals.sheet.duration.seconds", "Lasts %s s");
        t.add("book.potions-n-rituals.sheet.duration.minutes", "Lasts %s min");
        t.add("book.potions-n-rituals.sheet.ages", "Ages you");
        t.add("book.potions-n-rituals.sheet.trial.stay", "Hold the circle");
        t.add("book.potions-n-rituals.sheet.trial.rekindle", "Relight the fires");
        t.add("book.potions-n-rituals.sheet.trial.defend", "Waves: %s");

        t.add("book.potions-n-rituals.basic.albedo.chapter", "II. The Work in White");
        t.add("book.potions-n-rituals.basic.albedo.title", "☽ II. Albedo");
        t.add("book.potions-n-rituals.basic.albedo.body", "After the night, the moon.\n\nThe Materia Prima dissolves and weds the volatile essences. From this union come §2Potions§r of unsuspected virtues.");

        t.add("book.potions-n-rituals.basic.citrinitas.chapter", "III. The Work in Yellow");
        t.add("book.potions-n-rituals.basic.citrinitas.title", "✶ III. Citrinitas");
        t.add("book.potions-n-rituals.basic.citrinitas.body", "Then comes the dawn.\n\nWhat evaporates can be held. Bind effects into matter: §2Talismans§r and §2Artifacts§r will keep their power.");

        t.add("book.potions-n-rituals.basic.rubedo.chapter", "IV. The Work in Red");
        t.add("book.potions-n-rituals.basic.rubedo.title", "☉ IV. Rubedo");
        t.add("book.potions-n-rituals.basic.rubedo.body", "At last, the sun.\n\nMatter, blood and artifacts become one. §4Rituals§r bend reality, and the §4Philosopher's Stone§r stops the hourglass.");

        // --- TRAITÉ NIGREDO (NigredoBookItem) ---
        t.add("book.potions-n-rituals.nigredo.chapter.potions", "Potions");

        // Effets & Potions (Textes d'origine conservés)
        registerPotionLines(t, "levitation",
                "\nGravity is a weight on the shoulders, forget it",
                "You fall slowly, so slowly that you don't take fall damage.\n\nIt's like you are on the §3Moon§r.\n\n§4Be careful, it only last a moment.§r",
                "A §3Slow Falling potion§r with a §3feather§r should be good enough to lighten your burden.");
        registerPotionLines(t, "adhesion",
                "\nMmh that's a bit...\n\n§2sticky§r.",
                "You stick to surfaces, allowing you to walk on walls.\n\nVery useful for repelling away spiders.",
                "Find something sticky, maybe like §2resin§r. Mix it with an §2awkward potion§r, it should be sufficient.");
        registerPotionLines(t, "glowing",
                "\nIt's a bit dark in here...\n\nBut I can §6see§r you very well",
                "Make entity §6glow§r so that you can see them in the dark and behind walls.",
                "A §6Night Vision Potion§r allow you to see in the dark while a §6glow berry§r make you glow... pretty straight forward.");
        registerPotionLines(t, "alcohol",
                "\n\n§2*hic*§r... Just one last drop.",
                "Gives entity a feeling of loss.\n\nYou §2lose control§r, yet everything seems so §2funny§r !", "Mix §2sweet berries§r and an §2awkward potion§r, to get some liquor.");
        registerPotionLines(t, "darkness",
                "\nEverything disappear, only the §7void§r keep showing itself.",
                "You lose your sight, everything turn black.\n\nThere is just one thing to remember...\n\n§4RUN§r\n\nHe's close...",
                "An ink sac mixed with an awkward potion is great to mimic the effect.");
        registerPotionLines(t, "haste",
                "\n\nA miner's dream...\n\nIt's so §6fast§r !!",
                "You can mine everything §6faster§r,\n\nreally really §6fast§r.",
                "Cat dig a lot, so a §6claw§r with an §6awkward potion§r might give you the potion");
        registerPotionLines(t, "mining_fatigue",
                "\nWow, it's a §7hard stone§r ! \n\nI can't break it.",
                "You mine everything §4slower§r,\n\nreally really §4slow§r.",
                "You reverse the §4potion of haste§r with a §4fermented spider eye§r");
        registerPotionLines(t, "acid",
                "Substance highly §2toxic§r,\n\nUse with precaution.\n\nCan cause indigestion.",
                "Damages you every second.\n\nIts §2fumes§r already poison whoever holds it.",
                "Mix a §2rotten flesh§r and a §2poison potion§r to get a highly toxic mixture.");
        registerPotionLines(t, "alchemist",
                "\nThe dream of every alchemist,\n\n§7coal§r that become §6gold§r.",
                "Turns up to %s §7Coal§r items in your off hand into their §6Gold§r variant.",
                "Take an alchemist item like the §6mercury ball§r and an §6awkward potion§r to achieve that dream.");
        registerPotionLines(t, "giant",
                "\nWatch out for low ceilings...\n\nDo not look down upon the world from §3above§r.",
                "You grow disproportionately, which increases your reach but makes you an easier target.",
                "A simple pinch of §7bone meal§r in an §7awkward potion§r is enough to stimulate unnatural growth.");
        registerPotionLines(t, "ignition",
                "\nIt's getting §6hot§r all of a sudden, isn't it?",
                "Instantly immolates the entity, causing it to burn without any external heat source.\n\nActive effect: throws §6fireballs§r on command.\n\nAlso protects from freezing.",
                "Corrupt a §7fire resistance potion§r with a §7fermented spider eye§r to obtain the opposite effect.");
        registerPotionLines(t, "petrification",
                "\nImpossible to move a single finger.\n\nBut she was so beautiful...",
                "Turns your limbs into stone. You can no longer move, but you feel nothing anymore: no damage can reach you.",
                "Melt some §7obsidian§r in a §7Turtle Master potion§r to permanently freeze movement.");
        registerPotionLines(t, "resurrection",
                "\nDeath is but a setback.\n\nIt is all about tricking the §dreaper§r.",
                "If you take a fatal blow under this effect, you are instantly brought back to life with a portion of your health.",
                "The essence of a §7Totem of Undying§r diluted in an §7awkward potion§r allows you to cheat death once more.");
        registerPotionLines(t, "berserk",
                "\nNothing else matters but blood.\n\n§cValhalla§r might open its doors.",
                "Your physical strength and speed are multiplied, your adrenaline prevents you from dying, but beware of the backlash.\n\nUntil it fades, your body refuses another rage.",
                "The heat of a §7torchflower§r infused in an §7awkward potion§r will awaken your inner rage.");
        registerPotionLines(t, "brainwashing",
                "\nThey will listen to you, no questions asked.",
                "Allows you to rally undead monsters to your cause. They will attack your enemies.\n\nVillagers will mix up their prices.\n\nAnd you, you will lose your footing.",
                "A §7zombie brain§r macerated in an §7awkward potion§r is enough to take control of their docile minds.");
        registerPotionLines(t, "death",
                "\nThere is no escape.\n\nIt is §8the definitive stop§r...",
                "Inflicts massive and unavoidable damage that consumes life force until death ensues.\n\nEven sealed, the vial §8withers§r the hand that holds it.",
                "Reverse the miracle of the §7resurrection potion§r by dipping a cruel §7Wither rose§r into it.");
        registerPotionLines(t, "double_health",
                "\nTwice as hard to kill.\n\nA second §csurge of life§r.",
                "Instantly doubles your maximum health bar; it is a life that §cabsorbs§r damage but does not regenerate.\n\nWhile any of it remains, you cannot drink more.",
                "The abundance of a §7golden apple§r combined with a §7strong healing potion§r considerably strengthens your vitality.");
        registerPotionLines(t, "dwarf",
                "\nWatch where you step!\n\nYou are now §3three apples§r tall.",
                "Drastically reduces your size. You can sneak in anywhere, but your reach is ridiculous.",
                "It is enough to corrupt a §7giant potion§r with a §7fermented spider eye§r to reverse the growth.");
        registerPotionLines(t, "empathy",
                "\nYour pain is mine...",
                "You take a portion of the damage you deal to others.\n\n§4Empathy comes at a cost.§r",
                "Corrupt a §7thorns potion§r with a §7fermented spider eye§r to turn suffering back on its author.");
        registerPotionLines(t, "freezing",
                "\nYour joints freeze up.\n\nIt's cold, isn't it?",
                "Gradually freezes the target: it slows down, then takes cold damage.\n\n§7Leather§r and §6ignition§r protect from it.",
                "Plunge a §7snowball§r into a §7cold potion§r to obtain a truly biting cold.");
        registerPotionLines(t, "ghost_walk",
                "\nWalls are merely suggestions now.",
                "Allows you to pass through solid blocks as if you were a true specter, but you have considerably reduced vision.\n\nThe hand that holds it fades, and its blows §7weaken§r.",
                "The sadness of a §7Ghast tear§r distilled in an §7awkward potion§r partially dematerializes you.");
        registerPotionLines(t, "liquid_walker",
                "\nWhy §3swim§r when you can walk?",
                "Allows you to walk on water.\n\nTo walk on lava, you will need a stronger version.",
                "Boil a §7lily pad§r in an §7awkward potion§r to learn how to defy the physics of liquids.");
        registerPotionLines(t, "long_cooldown",
                "\nYour arms are so §8heavy§r...",
                "Drastically increases the cooldown time for using potions and activating active effects. They require a colossal effort.",
                "Corrupt a §7short cooldown potion§r with a §7fermented spider eye§r to slow down your reflexes.");
        registerPotionLines(t, "long_leg",
                "\nGiant steps in a human body.",
                "Allows you to step over blocks without having to jump, as if you were on stilts.",
                "The flexibility of a piece of §7bamboo§r in an §7awkward potion§r will lengthen your stride.");
        registerPotionLines(t, "love",
                "\nMake §dlove§r, not war.",
                "Active effect that allows you to §dbreed§r with any species.\n\nThrown at a hostile mob, it stops attacking you. Passive or neutral, it follows you around.",
                "The delicate scent of a §7poppy§r infused in an §7awkward potion§r softens tempers.");
        registerPotionLines(t, "masking",
                "\n§kqssdqds§r §kq§r §kqssdq§r §kqssd§r",
                "Makes effects invisible.",
                "Sublimate a simple §7invisibility potion§r with a §7fermented spider eye§r to twist your vision of reality.");
        registerPotionLines(t, "no_interaction",
                "\nLook but never touch.",
                "Prevents you from breaking blocks, opening chests, or hitting entities.",
                "Corrupt a §7brainwashing potion§r with a §7rabbit foot§r to become completely powerless.");
        registerPotionLines(t, "oblivion",
                "\nWhere am I? Who am I?\n\nIt is the §5great void.§r",
                "Empties a part of your inventory.",
                "Plunge a §7pitcher plant§r into an §7awkward potion§r to create a powerful liquid amnesic.");
        registerPotionLines(t, "ore_sense",
                "\nThe earth's §6treasures§r are calling you.",
                "You can sense precious ores through the rock, which facilitates your mining sessions.",
                "The alliance of an §7iron ore§r and a §7night vision potion§r will sharpen your underground senses.");
        registerPotionLines(t, "photosynthesis",
                "\nThe sun is your best meal.\n\nYou are fed by the §2divine star§r.",
                "Slowly restores your hunger as long as you stand in direct sunlight.",
                "Crush some §7leaves§r in an §7awkward potion§r to assimilate the strength of plants.");
        registerPotionLines(t, "purification",
                "\nAll §7defilement§r must disappear.",
                "Instantly cleanses all negative effects without touching your active bonuses.",
                "A §7milk bucket§r concentrated and stabilized in an §7awkward potion§r will purge your organism.");
        registerPotionLines(t, "reactivation",
                "\n§6Time§r is on your side.",
                "Multiplies by %s the time left on all active effects, up to %s.",
                "The solar power of a §7sunflower§r added to a §7short cooldown potion§r forces destiny.");
        registerPotionLines(t, "resonance",
                "\nYou emit a certain wave; entities imitate it.",
                "You transmit your active effects to entities that are within a certain distance.",
                "Grind an §7echo shard§r into powder in an §7awkward potion§r to awaken this ability.");
        registerPotionLines(t, "infinity",
                "\nMatter renews itself.\n\n§5The boundless source.§r",
                "Your active effects take on an infinite duration, but each takes %s of your hearts. If they are not enough, §4you die§r, and nothing will save you.\n\nUpon death, your new body regains its hearts, §cbut loses these effects§r.\n\nHolding it §8speeds up your time§r.",
                "This divine power can only be obtained through §5advanced alchemy§r.");
        registerPotionLines(t, "rust",
                "\nSteel §6deteriorates§r, iron §6breaks§r.",
                "Rapidly eats away the durability of the affected entity's armor.",
                "Dissolve an §7oxidation fragment§r in an §7awkward potion§r to create this scourge of metal.");
        registerPotionLines(t, "saturation",
                "\nA §cfeast§r fit for a king in one gulp.",
                "Progressively fills your saturation bar.",
                "The natural sugar of a §7beetroot§r concentrated in an §7awkward potion§r will curb your appetite for good.");
        registerPotionLines(t, "short_cooldown",
                "\nYour arms feel so §6light§r...",
                "Drastically decreases the cooldown time for using potions and activating active effects. They require so little effort.",
                "The energy of a §7sunflower§r infused in an §7awkward potion§r will boost your dexterity.");
        registerPotionLines(t, "stun",
                "\nYour brain just §8short-circuited§r.",
                "Partially paralyzes the entity for a short moment, preventing it from taking any action.",
                "The electric shock of a §7charged copper§r block released into an §7awkward potion§r stuns for sure.");
        registerPotionLines(t, "teleportation",
                "\nWhere will you §5land§r this time?",
                "Teleports you randomly.\n\nBut if you have a stronger version, you will be teleported home for sure.",
                "The natural instability of an §7Ender pearl§r diluted in an §7awkward potion§r causes leaps in space.");
        registerPotionLines(t, "thorns",
                "\nTouch me and you'll get §2pricked§r.",
                "Grows thorns on your skin. Enemies who strike you in melee take damage.",
                "The juice of a §7cactus§r squeezed into an §7awkward potion§r will harden your epidermis.");
        registerPotionLines(t, "unstable",
                "\nWatch out, it's going to §6blow§r!",
                "Extremely unstable effect, you have a high chance of exploding. One thing is certain: nothing good comes from this effect.\n\nThe vial shakes so much that it may slip from your hands.",
                "If you mess around with your recipes, you risk creating this potion.");
        registerPotionLines(t, "vampirism",
                "\nTheir pain is your cure.\n\n§cBlood for blood.§r",
                "A portion of the damage you inflict on your enemies is returned to you as health points, but you burn in the sun.",
                "A macabre §7blood bag§r mixed with an §7awkward potion§r awakens the thirst for hemoglobin.");
        registerPotionLines(t, "xp_boost",
                "\nEvery lesson is carved in stone.",
                "Drastically increases the amount of experience you harvest from any source.",
                "The wisdom contained in §7Lapis Lazuli§r is released when plunged into an §7awkward potion§r.");
        registerPotionLines(t, "xp_reduction",
                "\nTwice the work for the same experience.",
                "Drastically decreases the amount of experience you harvest from any source.",
                "The bitterness of a §7fermented spider eye§r alters the properties of an §7XP boost potion§r.");
        registerPotionLines(t, "xp_life",
                "\nYour knowledge flows in your veins.",
                "Your life is replaced by your experience bar.\n\nKnowledge becomes your flesh!\n\nIn your hand, it §2drinks§r part of the experience you gain.",
                "The crossing of a §7glistering melon slice§r and an §7XP boost potion§r converts mind into flesh.");
        registerPotionLines(t, "zeus",
                "\nLightning always strikes twice.",
                "Your attacks invoke the wrath of §3Zeus§r upon the target, you can also invoke it manually.\n\nIn your hand, it charges you with electricity: stay away from §3water§r and rain.",
                "Combine mystical §7Materia Prima§r with a §7stun potion§r to summon lightning.");
        registerPotionLines(t, "cold",
                "\n§3Brrrr§r... Bring a coat.",
                "You cough randomly, transmitting your disease to other entities.\n\nHolding it §3numbs§r your fingers: you mine slower.",
                "A mundane §7snowball§r melted in an §7awkward potion§r will cool anyone's ardor.");
        registerPotionLines(t, "clumsiness",
                "\n§7Oops§r, I dropped it again.",
                "Forces the target to randomly drop the items they are holding in their hands.",
                "Corrupt an §7alcohol potion§r with a §7fermented spider eye§r to obtain this chaotic mixture.");
        registerPotionLines(t, "asthma",
                "\nThe air feels so §8thick§r...",
                "Reduces your oxygen bar if you run, even in the open air. Inflicting suffocation damage if you run out of air.",
                "A §7zombie lung§r macerated in an §7awkward potion§r will clog your airways.");
        registerPotionLines(t, "paranoia",
                "\nDid you hear that noise?",
                "Makes the target hear terrifying monster sounds that do not exist.",
                "A §7Creeper head§r infused in an §7awkward potion§r awakens your darkest fears.");
        registerPotionLines(t, "medusa",
                "\nDo not look her in the eyes!\n\nShe has looks that §2kill§r...",
                "Petrifies, if you wish, any entity that meets your gaze.",
                "Catalyze a strong §7petrification potion§r with §7Materia Prima§r to transmit the curse.");
        registerPotionLines(t, "chronos",
                "\nTime waits for no one.\n\nExcept §3you§r...",
                "Stops time around you, if you wish: creatures, players, items and blocks freeze. Nothing there can be broken, placed or hurt, not even by you.\n\n§3Bosses§r are not affected.",
                "Blend §7Materia Prima§r into a §7recall potion§r: you no longer go back in time, time itself stops.");
        registerPotionLines(t, "midas",
                "\nAll that §6glitters§r... is expensive.",
                "Transforms armors and weapons into their golden versions...\n\n§6Gold§r already weighs on your hand: you cannot jump or swim.",
                "Amplifying an §7alchemist potion§r with §7Materia Prima§r makes transmutation uncontrollable.");
        registerPotionLines(t, "active_teleport",
                "\nA §5blink of an eye§r and you're there.",
                "Instantly teleports you, whenever you want, to the exact spot you are looking at (within range).",
                "The volatile sulfur of a §7sulfur ball§r stabilizes the chaotic effects of a §7teleportation potion§r.");
        registerPotionLines(t, "hydrophobia",
                "\n§8Water§r burns like acid.",
                "Inflicts heavy continuous damage if the target comes into contact with water or rain.",
                "Corrupting a §7water breathing potion§r with a §7fermented spider eye§r will make every drop of water deadly.");
        registerPotionLines(t, "zombie_contagion",
                "\nYou have been bitten...\n\nThere is no escape.",
                "You are infected by the zombie contagion, you will soon turn into a zombie.",
                "The corruption of §7rotten flesh§r left to rot in an §7awkward potion§r.");
        registerPotionLines(t, "magnetism",
                "\nEverything comes to those who know how to attract.",
                "Sucks up all dropped items located in a wide radius around you.",
                "The attraction of a heavy §7iron ingot§r plunged into an §7awkward potion§r magnetizes your body.");
        registerPotionLines(t, "reality_check",
                "\nWhy is everything so §5heavy§d??",
                "Instantly dispels all illusions. Your inventory is full, so you are heavy.",
                "The crushing presence of an §7anvil§r infused in an §7awkward potion§r brings you back to reality.");

        registerPotionLines(t, "bouncing",
                "\nOne, two, three...\n\n§2Boing§r!",
                "You bounce off floors and walls without taking fall damage. The strong version bounces as much as a slime block.\n\nSneaking cancels the bounce... and its protection.",
                "A §7slimeball§r melted into an §7awkward potion§r makes your body elastic.");
        registerPotionLines(t, "recall",
                "\nMaybe none of this ever happened.",
                "When the effect ends, you return to where you drank it, with the health you had back then.\n\n§4Drinking milk or dying cancels the return.§r",
                "Set a §7teleportation potion§r with a §7clock§r so that it brings you back at the right time.");
        registerPotionLines(t, "activation",
                "\nYou are quite the §clive wire§r.",
                "You power everything you touch like a §cblock of redstone§r: lamps, doors, pistons, rails...\n\n§4Keep your distance from TNT.§r",
                "Dissolve a §cblock of redstone§r in an §7awkward potion§r to become a power source.");
        registerPotionLines(t, "echolocation",
                "\nClose your eyes.\n\nListen.",
                "You regularly emit a wave that outlines nearby creatures, even invisible ones or behind a wall.\n\nOnly you can see them.",
                "A §7bat wing§r steeped in an §7awkward potion§r teaches you to see through sound.");
        registerPotionLines(t, "warden_echo",
                "\nThe depths have found their §3voice§r.",
                "Reveals creatures like echolocation.\n\nOn command, unleashes the §3Warden's sonic boom§r straight ahead: it goes through walls and armor and hits everything in line.",
                "Amplify a potion of §7echolocation§r with §7glowstone dust§r.");
        registerPotionLines(t, "weight",
                "\nYou haven't put on weight. §8Gravity§r has.",
                "Too heavy to jump or swim: in water, you sink and walk on the bottom.\n\nWater carries you just enough to jump there. On land, you need §7Jump Boost§r.\n\n§4Watch your breath.§r",
                "Corrupt a §7slow falling potion§r with a §7fermented spider eye§r so that the ground claims you.");
        registerPotionLines(t, "counter_effect",
                "\nNothing gets in. Nothing changes.",
                "Blocks any new effect, §2good§r or §4bad§r, unless its level is higher than its own. The strong version also blocks level II effects.\n\nEffects you already have remain.",
                "Seal a §7purification potion§r with §7honeycomb§r, the way copper is waxed.");

        // Minecraft Base Potions
        registerPotionLines(t, "fire_resistance",
                "\nA §6lava bath§r never hurt anyone.",
                "Completely immunizes you against fire, lava, and burning damage.\n\nIdeal for a trip to the Nether.",
                "Melt a §7magma block§r in an §7awkward potion§r to ignore the heat of this world.");
        registerPotionLines(t, "regeneration",
                "\nYour wounds close up before your eyes.",
                "Progressively restores your health points over time without needing to eat.",
                "The essence of a §7golden apple§r infused in an §7awkward potion§r stimulates your natural healing.");
        registerPotionLines(t, "strength",
                "\nYou feel capable of moving mountains.",
                "Considerably increases the damage dealt by your melee attacks.",
                "The explosive energy of a §7firework star§r infused in an §7awkward potion§r will multiply your muscular strength.");
        registerPotionLines(t, "swiftness",
                "\nThe wind blows in your ears.",
                "Increases your movement speed and slightly widens your field of vision.",
                "The energy of a simple piece of §7sugar§r dissolved in an §7awkward potion§r accelerates your heart rate.");
        registerPotionLines(t, "poison",
                "\nA bitter taste that eats away at you from the inside.",
                "Inflicts regular damage over time, but cannot kill you. The effect stops at half a heart.",
                "Macerate any §7poisonous vegetables§r in an §7awkward potion§r to extract the toxic venom.");
        registerPotionLines(t, "healing",
                "\nA pure and immediate relief.",
                "Instantly restores a portion of your health points.\n\n§4Hurts§r undead creatures.",
                "The radiant juice of a §7glistering melon slice§r infused in an §7awkward potion§r closes your wounds on the spot.");
        registerPotionLines(t, "night_vision",
                "\nThe darkness no longer holds any secrets from you.",
                "Illuminates the area around you, allowing you to see perfectly in total darkness and underwater.",
                "Bite into the power of a §7golden carrot§r distilled in an §7awkward potion§r to pierce the darkness.");
        registerPotionLines(t, "invisibility",
                "\nWhere did you go?",
                "Makes your body completely invisible to the eyes of others.\n\n§4Be careful, your armors and held items remain visible.§r",
                "Corrupt a §7night vision potion§r with a §7fermented spider eye§r to trick light itself.");
        registerPotionLines(t, "water_breathing",
                "\nYour lungs adapt to the depths.\n\n§3Ephemeral gills.§r",
                "Prevents your oxygen bar from depleting underwater, allowing you to stay submerged indefinitely.",
                "Inflate an §7awkward potion§r with a §7pufferfish§r to breathe like an inhabitant of the oceans.");
        registerPotionLines(t, "leaping",
                "\nGravity has less grip on you.",
                "Significantly increases your jump height and reduces the fall damage you take.",
                "The luck of a §7rabbit foot§r infused in an §7awkward potion§r will put springs under your feet.");
        t.add("effect.potions-n-rituals.turtle_master", "Turtle Master");
        registerPotionLines(t, "turtle_master",
                "\nSlow, but completely indestructible.",
                "Drastically reduces your movement speed, but grants you unwavering resistance to physical damage.",
                "Boil a §7turtle shell§r in an §7awkward potion§r to adopt the wisdom and sturdiness of the reptile.");
        registerPotionLines(t, "slow_falling",
                "\nLighter than a snowflake.",
                "Significantly slows your falling speed, making you completely immune to landing damage.",
                "The remains of a nocturnal hunter, a §7Phantom membrane§r, diluted in an §7awkward potion§r will lighten your body.");
        registerPotionLines(t, "weakness",
                "\nYour arms abandon you.",
                "Considerably reduces the damage you inflict in melee.\n\nUseful for curing zombie villagers.",
                "The mold of a §7fermented spider eye§r diluted in a simple vial of §7water§r weakens any organism.");
        registerPotionLines(t, "slowness",
                "\nLike walking through molasses.",
                "Greatly decreases your movement speed and slightly reduces your field of vision.",
                "The corruption of a §7swiftness potion§r by a §7fermented spider eye§r will deprive you of all your momentum.");
        registerPotionLines(t, "harming",
                "\nA sudden and blazing pain.",
                "Inflicts instant magical damage that ignores most armors.\n\n§2Heals undead creatures.§r",
                "Pervert a §7healing potion§r using a §7fermented spider eye§r to turn the cure into a deadly poison.");

        // Elixirs
        registerPotionLines(t, "perm_health",
                "\nYour body changes, until its last breath.",
                "Increases your maximum number of hearts.\n\nThis gift is bound to your bodily shell: §cdeath erases it§r.",
                "This powerful elixir can only be §cobtained through alchemical rituals§r that are long, obscure, and costly.");
        registerPotionLines(t, "perm_speed",
                "\nFast, in every moment of your life.",
                "Increases your base movement speed.\n\nYour legs will never tire, as long as you keep §cthis body§r.",
                "The absolute mastery of movement is a magic §3obtained only through complex alchemical rituals§r.");
        registerPotionLines(t, "perm_strength",
                "\nThe gods have blessed you.",
                "Increases the power of all your melee strikes.\n\nNothing will resist you, §cexcept death§r: a new body starts from scratch.",
                "Such raw power must be §cobtained through alchemical rituals§r of absolute precision and danger.");

        // --- AJOUTS CITRINITAS (CitrinitasBookItem) ---
        t.add("book.potions-n-rituals.citrinitas.chapter.rituals", "Rituals");

        t.add("book.potions-n-rituals.page.citrinitas.skeleton_horse", "Skeleton Horse");
        t.add("book.potions-n-rituals.page.citrinitas.skeleton_horse.desc", "Bleached bones rise, and neigh.\n\nSummons a skeleton horse.");
        t.add("book.potions-n-rituals.page.citrinitas.ancient_debris", "Ancient Debris");
        t.add("book.potions-n-rituals.page.citrinitas.ancient_debris.desc", "The earth returns what the Nether kept.\n\nGives one ancient debris, the source of Netherite.");
        t.add("book.potions-n-rituals.page.citrinitas.random_effect", "Random Effect");
        t.add("book.potions-n-rituals.page.citrinitas.random_effect.desc", "Fate tastes your potion and returns what it likes.\n\nRandom effect on you. No water, no awkward potion.");
        t.add("book.potions-n-rituals.page.citrinitas.summon_thunderstorm", "Thunderstorm");
        t.add("book.potions-n-rituals.page.citrinitas.summon_thunderstorm.desc", "The sky remembers its wrath.\n\nTriggers a violent thunderstorm.");
        t.add("book.potions-n-rituals.page.citrinitas.echo_shard", "Echo Shard");
        t.add("book.potions-n-rituals.page.citrinitas.echo_shard.desc", "An ancient cry freezes into crystal.\n\nGives an echo shard.");
        t.add("book.potions-n-rituals.page.citrinitas.summon_night", "Nightfall");
        t.add("book.potions-n-rituals.page.citrinitas.summon_night.desc", "The day yields before its time.\n\nBrings the night.");
        t.add("book.potions-n-rituals.page.citrinitas.nether_gate", "Nether Portal");
        t.add("book.potions-n-rituals.page.citrinitas.nether_gate.desc", "Blood opens the way.\n\nTakes you to the Nether, for almost all your life.");
        t.add("book.potions-n-rituals.page.citrinitas.seal_nether", "Seal the Nether");
        t.add("book.potions-n-rituals.page.citrinitas.seal_nether.desc", "What was opened closes again.\n\nSeals the Nether and bars all access.");
        t.add("book.potions-n-rituals.page.citrinitas.phoenix_quill", "Phoenix Quill");
        t.add("book.potions-n-rituals.page.citrinitas.phoenix_quill.desc", "It writes commands, and you pay.");
        t.add("book.potions-n-rituals.page.citrinitas.perm_health", "Permanent Health Elixir");
        t.add("book.potions-n-rituals.page.citrinitas.perm_health.desc", "More hearts, until the grave.");
        t.add("book.potions-n-rituals.page.citrinitas.perm_strength", "Permanent Strength Elixir");
        t.add("book.potions-n-rituals.page.citrinitas.perm_strength.desc", "A titan's blows, until the grave.");
        t.add("book.potions-n-rituals.page.citrinitas.perm_speed", "Permanent Speed Elixir");
        t.add("book.potions-n-rituals.page.citrinitas.perm_speed.desc", "The wind's stride, until the grave.");
        t.add("book.potions-n-rituals.page.citrinitas.infinity", "Infinity");
        t.add("book.potions-n-rituals.page.citrinitas.infinity.desc", "The vial forgets to run dry.\n\nGives a potion of Infinity.");

        // --- AJOUTS ALBEDO (AlbedoBookItem) ---
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.path", "Path to Citrinitas");
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.rituals", "Ritual");
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.talisman", "Talisman");
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.artifacts", "Artifacts");

        // Textes des pages
        t.add("book.potions-n-rituals.page.nether_gate.text", "The Nether sleeps under a threshold of blood. Trace it, then kill a creature within.\n\n§4It will take almost all your life.§r\n\nLeave in full health.");
        t.add("book.potions-n-rituals.page.nether_gate.warning.title", "No Return");
        t.add("book.potions-n-rituals.page.nether_gate.warning.open", "This threshold is crossed one way only. Bring what it takes to build and light a portal, or hell will keep you long.");
        t.add("book.potions-n-rituals.page.nether_gate.warning", "This threshold is crossed one way only: the Nether is sealed, and no portal will light there. Without a talisman, hell will keep you long.");
        t.add("book.potions-n-rituals.page.how_to_obtain", "The Making");
        t.add("book.potions-n-rituals.page.how_it_works", "Its Virtues");
        t.add("book.potions-n-rituals.page.ritual_pattern", "The Tracing");
        t.add("book.potions-n-rituals.page.talisman_recipe", "Talisman Recipe");
        t.add("book.potions-n-rituals.page.talisman.desc", "A shell hungry for souls. Every great artifact is born of it.");
        t.add("book.potions-n-rituals.page.talisman.more", "Kill: each life taken feeds the talisman. Once sated, it becomes a §2Charged Talisman§r.");

        // --- AJOUTS ARTEFACTS (Chapter: Artifacts) ---
        t.add("book.potions-n-rituals.page.alchemy_guide_albedo.artifact_page", "Artifacts");
        t.add("book.potions-n-rituals.page.artifact.alchemical_bag.desc", "Its bottom opens onto a place that is not here. Your items sleep there.");
        t.add("book.potions-n-rituals.page.artifact.alchemical_bag.craft", "Feed a talisman to a bundle: it will have no bottom.");
        t.add("book.potions-n-rituals.page.artifact.spirit_mirror.desc", "The other side looks back.\n\nLeads to another dimension.");
        t.add("book.potions-n-rituals.page.artifact.nether_seal_breaker.desc", "Breaks the Nether's seal and opens a portal. Nothing is eternal.");
        t.add("book.potions-n-rituals.page.artifact.nether_seal_breaker.craft", "Each region of the Nether guards one block of this key.");
        t.add("book.potions-n-rituals.page.artifact.decoy.desc", "A soulless double. Monsters hound it, and forget you.");
        t.add("book.potions-n-rituals.page.artifact.alchemical_stone.desc", "Potion-infused, it offers its effect to the ground. Hand or dispenser, it cares not.");
        t.add("book.potions-n-rituals.page.artifact.breakable_potion.desc", "It waits for your pain: kept on you, a §4hit§r breaks it.");
        t.add("book.potions-n-rituals.page.artifact.breakable_potion.more", "Amethyst Shard and splash potion, in the brewing stand.\n\nOne vial per hit, then a wait of %s.\n\n%s of the duration, and no help against a deadly hit.");
        t.add("book.potions-n-rituals.page.artifact.gauntlet.desc", "Five stones, one fist. It never drains them, but some gnaw at it.");
        t.add("book.potions-n-rituals.page.artifact.gauntlet.craft", "At a crafting table, offer it alchemical stones. It refuses §7Resurrection§r.");
        t.add("book.potions-n-rituals.page.artifact.invisibility_ring.desc", "On your finger, it erases even your shadow: you are invisible.");
        t.add("book.potions-n-rituals.page.artifact.invisibility_cloak.desc", "Woven from mist and oblivion, it makes you invisible.");
        t.add("book.potions-n-rituals.page.artifact.phoenix_quill.desc", "Your §4commands§r come true, and your flesh pays.");
        t.add("book.potions-n-rituals.page.artifact.lock.desc", "An iron oath. Your chests will open only to its key.");
        t.add("book.potions-n-rituals.page.artifact.key.desc", "Sister of the lock. It alone undoes what was sealed.");
        t.add("book.potions-n-rituals.page.artifact.key.craft", "Use the lock: its key will be born.");

        // --- AGING (potions) ---
        registerPotionLines(t, "rejuvenation",
                "\nTime runs backwards, for the span of a sip.",
                "Gradually makes the drinker younger. It also rejuvenates creatures (even adult ones) and cures zombie villagers.",
                "A §6golden flower§r, which keeps the young from growing up, in an §6awkward potion§r.");
        registerPotionLines(t, "senescence",
                "\nWhat is new always ends up worn out.",
                "Ages the drinker. Young creatures grow up at once, adults become sterile, everything else wastes away.\n\nUsed with an alchemical stone, it §8oxidizes copper§r and §8crumbles stone§r.",
                "Corrupt a potion of §7Rejuvenation§r with a §7fermented spider eye§r.");

        // --- RUBEDO ADDITIONS (RubedoBookItem) ---
        t.add("book.potions-n-rituals.rubedo.chapter.aging", "Aging");
        t.add("book.potions-n-rituals.rubedo.aging.stages.title", "The Four Ages");
        t.add("book.potions-n-rituals.rubedo.aging.stages.body", "Four ages pass through the flesh.\n\n§2Youth§r: you age fast and learn little.\n§2Adulthood§r: the sand flows unhurried.\n§2Maturity§r: it slows, but the body wears out. Asthma, less health, more experience and longer-lasting potions.\n§2Senescence§r: all of that, only worse.");
        t.add("book.potions-n-rituals.rubedo.aging.accelerators.title", "What Hastens Time");
        t.add("book.potions-n-rituals.rubedo.aging.accelerators.body", "Too many potions in a row, a death in combat, a command engraved with a Phoenix Quill, a great ritual: each spills a handful of your sand.");
        t.add("book.potions-n-rituals.rubedo.aging.death.title", "Death of Old Age");
        t.add("book.potions-n-rituals.rubedo.aging.death.body", "Once Senescence is over, death knocks at your door %s. You will be reborn young, at the world spawn, and your body will leave §7Alchemist's Ashes§r.\n\nA §7Totem of Undying§r in hand turns this death into a rebirth: you grow young on the spot, and your ashes remain.");
        t.add("book.potions-n-rituals.rubedo.aging.slow.title", "Slowing Time");
        t.add("book.potions-n-rituals.rubedo.aging.slow.body", "The §4young blood§r of a baby mob, drawn with a Syringe, returns %s of youth, %s, at the cost of Paranoia.\n\nThe potion of §2Rejuvenation§r returns %s; that of §4Senescence§r steals %s.\n\nIn the Spirit Dimension, the sand no longer flows.");
        t.add("book.potions-n-rituals.rubedo.chapter.stone", "The Philosopher's Stone");
        t.add("book.potions-n-rituals.rubedo.stone.ritual", "The Great Ritual");
        t.add("book.potions-n-rituals.rubedo.stone.ritual.desc", "The three Principles, Materia Prima and Alchemist's Ashes, on a dark night.");
        t.add("book.potions-n-rituals.rubedo.stone.effect", "Its Power");
        t.add("book.potions-n-rituals.rubedo.stone.effect.body", "Swallowed, it brings you back to Adulthood and shatters the hourglass: you become §6Ageless§r.");
        t.add("book.potions-n-rituals.rubedo.stone.limit", "Its Limit");
        t.add("book.potions-n-rituals.rubedo.stone.limit.body", "Ageless is not invincible. Die even once (not counting Resurrection, a Totem or a Horcrux) and the charm breaks: time reclaims its due.");
        t.add("book.potions-n-rituals.rubedo.chapter.horcrux", "Horcruxes");
        t.add("book.potions-n-rituals.rubedo.horcrux.nail", "The Alchemical Nail");
        t.add("book.potions-n-rituals.rubedo.horcrux.nail.desc", "Iron, and a sacrificed Philosopher's Stone: enough to forge three nails.");
        t.add("book.potions-n-rituals.rubedo.horcrux.bind", "Binding");
        t.add("book.potions-n-rituals.rubedo.horcrux.bind.body", "Nail a shard of your soul to it: right-click a §2mob§r, or use a crafting table with an §2item§r or a §2block§r. The block becomes a Horcrux once placed.");
        t.add("book.potions-n-rituals.rubedo.horcrux.protection", "Protection");
        t.add("book.potions-n-rituals.rubedo.horcrux.protection.body", "When death comes, a Horcrux receives it in your place: the mob dies, the item vanishes, the block shatters.\n\nYou stay Ageless and keep your effects, but at half a heart and with no help. A §7Totem§r in hand goes first.");
        t.add("book.potions-n-rituals.rubedo.horcrux.backlash", "Backlash");
        t.add("book.potions-n-rituals.rubedo.horcrux.backlash.body", "A Horcrux destroyed before its hour (mob killed, item burned or broken, block mined or blown up) tears your soul: enormous damage, wherever you are.");

    }

    private static void registerPotionLines(TranslationBuilder t, String id, String resume, String explanation, String brew) {
        t.add("book.potions-n-rituals.page." + id + ".resume", resume);
        t.add("book.potions-n-rituals.page." + id + ".explanation", explanation);
        t.add("book.potions-n-rituals.page." + id + ".brew", brew);
    }
}
