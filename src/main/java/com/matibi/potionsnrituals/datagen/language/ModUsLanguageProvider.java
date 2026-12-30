package com.matibi.potionsnrituals.datagen.language;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModUsLanguageProvider extends FabricLanguageProvider {

    private final Map<String, String> additionalTranslations;
    private TranslationBuilder t;

    public ModUsLanguageProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup) {
        this(dataOutput, registryLookup, Map.of());
    }

    public ModUsLanguageProvider(FabricPackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registryLookup, Map<String, String> additionalTranslations) {
        super(dataOutput, "en_us", registryLookup);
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

        ModBookLanguageHelper.generateBookEnUsTranslations(t);
        ModConfigLanguageHelper.generate(t, false);

        this.additionalTranslations.forEach(t::add);
    }

    private void generateVanillaEffects() {
        registerVanilla("levitation", "Levitation");
        registerVanilla("glowing", "Glowing");
        registerVanilla("darkness", "Darkness");
        registerVanilla("haste", "Haste");
        registerVanilla("mining_fatigue", "Mining Fatigue");

        t.add("item.minecraft.potion.effect.alcohol", "Alcohol");
        t.add("item.minecraft.splash_potion.effect.alcohol", "Splash Alcohol");
        t.add("item.minecraft.lingering_potion.effect.alcohol", "Lingering Alcohol");
        t.add("item.minecraft.tipped_arrow.effect.alcohol", "Arrow of Alcohol");
    }

    private void generateModEffects() {
        register("saturation", "Saturation");
        register("long_leg", "Long Legs");
        register("liquid_walker", "Liquid Walker");
        register("ore_sense", "Ore Sense");
        register("resonance", "Resonance");
        register("reactivation", "Reactivation");
        register("purification", "Purification");
        register("teleportation", "Teleportation");
        register("thorns", "Thorns");
        register("brainwashing", "Brain Washing");
        register("death", "Death");
        register("double_health", "Double Health");
        register("infinity", "Infinity");
        register("long_cooldown", "Long Cooldown");
        register("short_cooldown", "Short Cooldown");
        register("love", "Love");
        register("masking", "Masking");
        register("vampirism", "Vampirism");
        register("stun", "Stun");
        register("no_interaction", "Hands Bound");
        register("aftermath", "Aftermath");
        register("berserk", "Berserk");
        register("ghost_walk", "Ghost Walk");
        register("dwarf", "Dwarfism");
        registerWithAlchemicalStone("photosynthesis", "Photosynthesis");
        register("pregnant", "Pregnant");
        t.add("effect.potions-n-rituals.pregnant.childless", "Miscarriage");
        register("oblivion", "Oblivion");
        register("adhesion", "Adhesion");
        register("rust", "Rust");
        register("xp_boost", "XP Boost");
        register("xp_life", "XP Life");
        register("zeus", "Zeus Benediction");
        register("medusa", "Medusa Benediction");
        register("chronos", "Chronos Benediction");
        register("midas", "Midas Benediction");
        register("xp_reduction", "XP Reduction");
        register("clumsiness", "Clumsiness");
        register("cold", "Cold");
        register("asthma", "Asthma");
        register("paranoia", "Paranoia");
        register("hydrophobia", "Hydrophobia");
        register("zombie_contagion", "Zombie Contagion");
        register("empathy", "Empathy");
        register("magnetism", "Magnetism");
        register("reality_check", "Reality Check");
        register("active_tp", "Active Teleportation");
        register("bouncing", "Bouncing");
        register("recall", "Recall");
        register("activation", "Activation");
        register("echolocation", "Echolocation");
        register("warden_echo", "Warden's Echo");
        register("weight", "Weight");
        register("counter_effect", "Counter-effect");
        register("rejuvenation", "Rejuvenation");
        t.add("effect.potions-n-rituals.ageless", "Ageless");

        registerVanillaReverse("unstable", "Unstable");
        t.add("effect.potions-n-rituals." + "unstable", "Unstable");
        addItem("syringe.effect.potions-n-rituals.unstable", "Unstable Syringe");

        // La pierre de Géant n'existe plus : son nom sert aux mondes qui en ont encore.
        registerWithAlchemicalStone("giant", "Giant");
        registerWithAlchemicalStone("resurrection", "Resurrection");
        registerWithAlchemicalStone("petrification", "Petrification");
        registerWithAlchemicalStone("acid", "Acidity");
        registerWithAlchemicalStone("ignition", "Ignition");
        registerWithAlchemicalStone("alchemist", "Alchemist");
        addItem("alchemical_stone.effect.freezing", "Freezing Stone");
        addItem("alchemical_stone.effect.levitation", "Levitation Stone");
        addItem("alchemical_stone.effect.glowing", "Glowing Stone");
        addItem("alchemical_stone.effect.purification", "Purification Stone");
        addItem("alchemical_stone.effect.rejuvenation", "Rejuvenation Stone");
        addItem("alchemical_stone.effect.ghost_walk", "Ghost Walk Stone");
        addItem("alchemical_stone.effect.activation", "Activation Stone");
        addItem("alchemical_stone.effect.magnetism", "Magnetism Stone");
        addItem("alchemical_stone.effect.zeus", "Zeus Stone");
        addItem("alchemical_stone.effect.thorns", "Thorns Stone");
        addItem("alchemical_stone.effect.unstable", "Unstable Stone");
        addItem("alchemical_stone.effect.hydrophobia", "Hydrophobia Stone");
        addItem("alchemical_stone.effect.dwarf", "Dwarfism Stone");
        addItem("alchemical_stone.effect.oblivion", "Oblivion Stone");
        addItem("alchemical_stone.effect.masking", "Masking Stone");
        addItem("alchemical_stone.effect.reality_check", "Reality Check Stone");
        addItem("alchemical_stone.effect.clumsiness", "Clumsiness Stone");
        addItem("alchemical_stone.effect.xp_life", "XP Life Stone");
        addItem("alchemical_stone.effect.xp_boost", "XP Boost Stone");
        addItem("alchemical_stone.effect.xp_reduction", "XP Reduction Stone");
        addItem("alchemical_stone.effect.short_cooldown", "Short Cooldown Stone");
        addItem("alchemical_stone.effect.long_cooldown", "Long Cooldown Stone");
        addItem("alchemical_stone.effect.reactivation", "Reactivation Stone");
        addItem("alchemical_stone.effect.empathy", "Empathy Stone");
        addItem("alchemical_stone.effect.no_interaction", "Hands Bound Stone");
        addItem("alchemical_stone.effect.asthma", "Asthma Stone");
        addItem("alchemical_stone.effect.brainwashing", "Brain Washing Stone");
        addItem("alchemical_stone.effect.zombie_contagion", "Zombie Contagion Stone");
        registerWithAlchemicalStone("senescence", "Senescence");

        registerElixir("perm_health", "Health");
        registerElixir("perm_speed", "Speed");
        registerElixir("perm_strength", "Strength");
    }

    private void generateItems() {
        addItem("poisonous_carrot", "Poisonous Carrot");
        addItem("poisonous_beetroot", "Poisonous Beetroot");
        addItem("materia_prima", "Materia Prima");
        addItem("claw", "Claw");
        addItem("bat_wing", "Bat Wing");
        addItem("zombie_brain", "Zombie Brain");
        addItem("zombie_lung", "Zombie Lung");
        addItem("witch_finger", "Witch's Finger");
        addItem("blood_bag", "Blood Bag");
        addItem("young_blood_bag", "Young Blood Bag");
        addItem("miasmatic_bucket", "Miasmatic Bucket");
        addItem("echo_bottle", "Echo Bottle");
        addItem("alchemist_ashes", "Alchemist's Ashes");
        addItem("philosophers_stone", "Philosopher's Stone");
        addItem("alchemical_nail", "Alchemical Nail");
        addItem("oxydation", "Oxidation Fragment");
        addItem("charged_copper", "Charged Copper");
        addItem("sulfur_ball", "Sulfur Ball");
        addItem("mercury_ball", "Mercury Ball");
        addItem("salt", "Salt");
        addItem("talisman", "Empty Talisman");
        addItem("talisman_charged", "Charged Talisman");
        addItem("alchemical_bag", "Pocket Dimension");
        addItem("nether_seal_breaker", "Portal Seal Breaker");
        addItem("spirit_mirror", "Spirit Mirror");
        addItem("decoy", "Decoy");
        addItem("gauntlet", "Gauntlet of the Absolute");
        addItem("alchemical_gauntlet.empty", "The gauntlet holds no alchemical stone");
        t.add("message.potions-n-rituals.gauntlet.effect_changed", "Active effect: %s");
        t.add("message.potions-n-rituals.empathy.first", "Block remembered. Touch the second one with another stone.");
        t.add("message.potions-n-rituals.empathy.linked", "The two blocks are linked.");
        t.add("message.potions-n-rituals.no_interaction.sealed", "This block no longer responds");
        addItem("invisibility_ring", "Invisibility Ring");
        addItem("invisibility_cloak", "Invisibility Cloak");
        addItem("phoenix_quill", "Phoenix Quill");
        addItem("lock", "Lock");
        addItem("key", "Key");
        addItem("capture_sphere", "Capture Sphere");
        addItem("alchemy_guide_basic", "Magnus Opus: The Foundations of Alchemy");
        addItem("alchemy_guide_nigredo", "Nigredo: Chronicles of Chaos");
        addItem("alchemy_guide_albedo", "Albedo: Vessel of Order");
        addItem("alchemy_guide_citrinitas", "Citrinitas: Anchor of Enlightenment");
        addItem("alchemy_guide_rubedo", "Rubedo: Apex of Mastery");
        addItem("alchemical_stone", "Alchemical Stone");
        addItem("alchemical_stone.effect.empty", "Alchemical Stone");
        addItem("alchemical_stone.effect.mixed", "Multi-effect Alchemical Stone");
        registerVanillaReverse("mixed", "Multi-effect");

        addItem("syringe", "Syringe");
        addItem("breakable_potion", "Breakable Potion");
        addItem("breakable_potion.named", "Breakable %s");
        addItem("breakable_potion.tooltip", "Breaks when you get hurt");
        addItem("breakable_potion.blocked", "Blocked: it will not break");
        addItem("syringe.effect.isEmpty", "Syringe");

        BuiltInRegistries.MOB_EFFECT.entrySet().forEach(entry -> {
            Identifier id = BuiltInRegistries.MOB_EFFECT.getKey(entry.getValue());
            if (id == null || !id.getNamespace().equals("minecraft")) return;
            String key = "item.potions-n-rituals.syringe." + entry.getValue().getDescriptionId();
            t.add(key, "Syringe of %s");
        });
    }

    private void addItem(String id, String name) {
        t.add("item.potions-n-rituals." + id, name);
    }

    private void generateBlocks() {
        t.add("block.potions-n-rituals.pedestal", "Pedestal");
        t.add("block.potions-n-rituals.torch_stick", "Torch Stick");
        t.add("block.potions-n-rituals.unlit_torch", "Unlit Torch");
        t.add("block.potions-n-rituals.unlit_lantern", "Unlit Lantern");
        t.add("block.potions-n-rituals.unlit_copper_lantern", "Unlit Copper Lantern");
        t.add("block.potions-n-rituals.unlit_exposed_copper_lantern", "Unlit Exposed Copper Lantern");
        t.add("block.potions-n-rituals.unlit_weathered_copper_lantern", "Unlit Weathered Copper Lantern");
        t.add("block.potions-n-rituals.unlit_oxidized_copper_lantern", "Unlit Oxidized Copper Lantern");
        t.add("block.potions-n-rituals.unlit_waxed_copper_lantern", "Unlit Waxed Copper Lantern");
        t.add("block.potions-n-rituals.unlit_waxed_exposed_copper_lantern", "Unlit Waxed Exposed Copper Lantern");
        t.add("block.potions-n-rituals.unlit_waxed_weathered_copper_lantern", "Unlit Waxed Weathered Copper Lantern");
        t.add("block.potions-n-rituals.unlit_waxed_oxidized_copper_lantern", "Unlit Waxed Oxidized Copper Lantern");
        t.add("block.potions-n-rituals.brewing_cauldron", "Brewing Cauldron");
        t.add("block.potions-n-rituals.miasmatic_residue", "Miasmatic Residue");
        t.add("block.potions-n-rituals.stalagmite", "Stalagmite");
        t.add("block.potions-n-rituals.stone_glow", "Glow");
        t.add("block.potions-n-rituals.spectral_block", "Spectral Block");
    }

    private void generateAdvancements() {
        t.add("advancements.potions-n-rituals.root.title", "Potions & Rituals");
        t.add("advancements.potions-n-rituals.root.description", "The art of alchemy");
        t.add("advancements.potions-n-rituals.nigredo.title", "Nigredo");
        t.add("advancements.potions-n-rituals.nigredo.description", "Delve into chaos and create the Primordial Matter");
        t.add("advancements.potions-n-rituals.albedo.title", "Albedo");
        t.add("advancements.potions-n-rituals.albedo.description", "Wash away impurities and brew your first potions");
        t.add("advancements.potions-n-rituals.citrinitas.title", "Citrinitas");
        t.add("advancements.potions-n-rituals.citrinitas.description", "Channel Nether energies to forge your first talismans and artifacts");
        t.add("advancements.potions-n-rituals.rubedo.title", "Rubedo");
        t.add("advancements.potions-n-rituals.rubedo.description", "Achieve absolute perfection by performing great worldly rituals");
        t.add("advancements.potions-n-rituals.tria_prima.title", "Tria Prima");
        t.add("advancements.potions-n-rituals.tria_prima.description", "Gather sulfur, mercury and salt, the three principles of all things");
        t.add("advancements.potions-n-rituals.first_blood.title", "The Price of Blood");
        t.add("advancements.potions-n-rituals.first_blood.description", "Fill a Blood Bag with a Syringe");
        t.add("advancements.potions-n-rituals.transfusion.title", "New Blood");
        t.add("advancements.potions-n-rituals.transfusion.description", "Grow younger with a transfusion of young blood");
        t.add("advancements.potions-n-rituals.ritual_failed.title", "The Circle Is Broken");
        t.add("advancements.potions-n-rituals.ritual_failed.description", "Let a ritual fail and blow up in your face");
        t.add("advancements.potions-n-rituals.seal_broken.title", "Let the Gate Open");
        t.add("advancements.potions-n-rituals.seal_broken.description", "Break the seal of the Nether");
        t.add("advancements.potions-n-rituals.mix.title", "Solve et Coagula");
        t.add("advancements.potions-n-rituals.mix.description", "Mix two different potions in a cauldron");
        t.add("advancements.potions-n-rituals.cauldron_explosion.title", "Wrong Dosage");
        t.add("advancements.potions-n-rituals.cauldron_explosion.description", "Blow up a Brewing Cauldron");
        t.add("advancements.potions-n-rituals.breakable_potion.title", "Saved by the Glass");
        t.add("advancements.potions-n-rituals.breakable_potion.description", "Take a hit that breaks a Breakable Potion in your inventory");
        t.add("advancements.potions-n-rituals.miasma_cloud.title", "Do Not Breathe");
        t.add("advancements.potions-n-rituals.miasma_cloud.description", "Break a Miasmatic Residue and release its cloud");
        t.add("advancements.potions-n-rituals.miasma_bucket.title", "Clean Work");
        t.add("advancements.potions-n-rituals.miasma_bucket.description", "Scoop up a Miasmatic Residue with a bucket, without breaking it");
        t.add("advancements.potions-n-rituals.miasma_overdose.title", "The Dose Makes the Poison");
        t.add("advancements.potions-n-rituals.miasma_overdose.description", "Let Miasma saturate your body");
        t.add("advancements.potions-n-rituals.senescence.title", "Memento Mori");
        t.add("advancements.potions-n-rituals.senescence.description", "Live until Senescence");
        t.add("advancements.potions-n-rituals.old_age_death.title", "Unto Dust");
        t.add("advancements.potions-n-rituals.old_age_death.description", "Die of old age");
        t.add("advancements.potions-n-rituals.rebirth.title", "Reborn from the Ashes");
        t.add("advancements.potions-n-rituals.rebirth.description", "Escape death by old age with a Totem of Undying");
        t.add("advancements.potions-n-rituals.talisman.title", "Soul Harvest");
        t.add("advancements.potions-n-rituals.talisman.description", "Charge a Talisman");
        t.add("advancements.potions-n-rituals.capture.title", "Boxed In");
        t.add("advancements.potions-n-rituals.capture.description", "Trap a creature in a Capture Sphere");
        t.add("advancements.potions-n-rituals.pocket_dimension.title", "Bigger on the Inside");
        t.add("advancements.potions-n-rituals.pocket_dimension.description", "Step into your Pocket Dimension");
        t.add("advancements.potions-n-rituals.spirit_dimension.title", "Through the Looking-Glass");
        t.add("advancements.potions-n-rituals.spirit_dimension.description", "Enter the spirit world");
        t.add("advancements.potions-n-rituals.full_gauntlet.title", "Five Fingers, Five Stones");
        t.add("advancements.potions-n-rituals.full_gauntlet.description", "Set five effects on a single Gauntlet of the Absolute");
        t.add("advancements.potions-n-rituals.elixirs.title", "The Perfect Body");
        t.add("advancements.potions-n-rituals.elixirs.description", "Obtain all three permanent elixirs through rituals");
        t.add("advancements.potions-n-rituals.infinity.title", "Ouroboros");
        t.add("advancements.potions-n-rituals.infinity.description", "Perform the ritual of the Potion of Infinity");
        t.add("advancements.potions-n-rituals.quill.title", "Write Your Own Law");
        t.add("advancements.potions-n-rituals.quill.description", "Bend the world to your will with a Phoenix Quill");
        t.add("advancements.potions-n-rituals.philosophers_stone.title", "Magnum Opus");
        t.add("advancements.potions-n-rituals.philosophers_stone.description", "Obtain the Philosopher's Stone");
        t.add("advancements.potions-n-rituals.ageless.title", "Out of Time");
        t.add("advancements.potions-n-rituals.ageless.description", "Consume the Philosopher's Stone and stop aging");
        t.add("advancements.potions-n-rituals.horcrux.title", "A Soul in Pieces");
        t.add("advancements.potions-n-rituals.horcrux.description", "Bind a Horcrux with an Alchemical Nail");
        t.add("advancements.potions-n-rituals.horcrux_sacrificed.title", "Not Today");
        t.add("advancements.potions-n-rituals.horcrux_sacrificed.description", "Survive a deadly blow by sacrificing a Horcrux");
        t.add("advancements.potions-n-rituals.seven_horcruxes.title", "Seven Fragments");
        t.add("advancements.potions-n-rituals.seven_horcruxes.description", "Keep seven Horcruxes bound at the same time");
    }

    private void generateMisc() {
        // Parameter / Keys
        t.add("key.potions-n-rituals.show_effect_icons", "Show Effect Icons");
        t.add("key.potions-n-rituals.effect_button", "Effect Button");
        t.add("key.category.potions-n-rituals.main", "Potions & Rituals");

        // Mod Text
        addItem("alchemical_stone.desc.empty", "Charge it in a cauldron of potion");
        addItem("alchemical_stone.desc.acid", "Dissolves a block, except the hardest");
        addItem("alchemical_stone.desc.acid.strong", "Dissolves the blocks around it too, even obsidian");
        addItem("alchemical_stone.desc.petrification", "Turns a block into cobblestone, sand into sandstone");
        addItem("alchemical_stone.desc.petrification.strong", "Turns a block into bedrock");
        addItem("alchemical_stone.desc.alchemist", "Turns a coal block or ore into gold");
        addItem("alchemical_stone.desc.ignition", "Smelts a block, and turns a log into a block of coal");
        addItem("alchemical_stone.desc.photosynthesis", "Grows a plant, under the open sky");
        addItem("alchemical_stone.desc.photosynthesis.strong", "And the plants around it");
        addItem("alchemical_stone.desc.levitation", "Lifts a block, and those standing on it");
        addItem("alchemical_stone.desc.resurrection", "Brings you back to life on the block you touch");
        addItem("alchemical_stone.desc.freezing", "Freezes nearby water, denser in the middle");
        addItem("alchemical_stone.desc.freezing.strong", "Freezes water from further");
        addItem("alchemical_stone.desc.senescence", "Oxidizes a copper block, or crumbles stone");
        addItem("alchemical_stone.desc.rejuvenation", "Cleans a copper block, or repairs stone");
        addItem("alchemical_stone.desc.purification", "Clears a deposit of Miasma, or turns barren soil green again");
        addItem("alchemical_stone.desc.glowing", "A block gives light until it is broken");
        addItem("alchemical_stone.desc.ghost_walk", "A block looks the same, but lets you walk through it");
        addItem("alchemical_stone.desc.activation", "A block powers redstone for a while");
        addItem("alchemical_stone.desc.magnetism", "A block attracts dropped items for a while");
        addItem("alchemical_stone.desc.magnetism.strong", "Attracts items from further");
        addItem("alchemical_stone.desc.zeus", "Calls lightning on a block. Step back quickly");
        addItem("alchemical_stone.desc.thorns", "Raises a stalagmite, which soon crumbles to dust");
        addItem("alchemical_stone.desc.thorns.strong", "Raises more around it, all of them sharper");
        addItem("alchemical_stone.desc.unstable", "Turns a block into lit TNT that still looks the same");
        addItem("alchemical_stone.desc.unstable.strong", "The explosion is much stronger");
        addItem("alchemical_stone.desc.hydrophobia", "Soaks up the water around, like a sponge");
        addItem("alchemical_stone.desc.hydrophobia.strong", "Soaks up water from further");
        addItem("alchemical_stone.desc.dwarf", "Shrinks a full block into its slab");
        addItem("alchemical_stone.desc.dwarf.strong", "Shrinks the blocks around it too");
        addItem("alchemical_stone.desc.giant", "A slab, stairs or a wall grows into a full block");
        addItem("alchemical_stone.desc.giant.strong", "Grows the blocks around it too");
        addItem("alchemical_stone.desc.oblivion", "A dyed block forgets its color");
        addItem("alchemical_stone.desc.masking", "A block fades for a while and lets you through");
        addItem("alchemical_stone.desc.reality_check", "Makes a walk-through block solid, or slippery ground safe");
        addItem("alchemical_stone.desc.clumsiness", "A block is as slippery as ice for a while");
        addItem("alchemical_stone.desc.xp_life", "Stores your XP in a block. Any player who breaks it takes it");
        addItem("alchemical_stone.desc.xp_boost", "An ore gives much more XP, but no item");
        addItem("alchemical_stone.desc.xp_boost.strong", "Affects the ores around it too");
        addItem("alchemical_stone.desc.xp_reduction", "An ore gives one more item, but no XP");
        addItem("alchemical_stone.desc.xp_reduction.strong", "Affects the ores around it too");
        addItem("alchemical_stone.desc.short_cooldown", "A furnace or brewing stand works twice as fast for a while");
        addItem("alchemical_stone.desc.long_cooldown", "Freezes a furnace, brewing stand or hopper for a while");
        addItem("alchemical_stone.desc.reactivation", "Restarts a resting trial spawner at once");
        addItem("alchemical_stone.desc.empathy", "One per block: two doors, levers or lamps act together");
        addItem("alchemical_stone.desc.no_interaction", "A door, chest or lever stops responding for a while");
        addItem("alchemical_stone.desc.asthma", "Smothers a fire, campfire, candle, torch or lantern");
        addItem("alchemical_stone.desc.brainwashing", "The villager working at this block changes its trades");
        addItem("alchemical_stone.desc.zombie_contagion", "A zombie rises from the ground");
        addItem("alchemical_stone.block_only", "Runes can only be used on blocks");
        addItem("alchemical_stone.block_not_good", "The block is not compatible");
        t.add("itemGroup.potions-n-rituals.alchemy", "Alchemy");
        t.add("splash.potionsnrituals.magic", "Alchemy is power!!!");
        t.add("splash.potionsnrituals.thanks", "Thank you for supporting me LivelyBadGood");
        t.add("message.potions-n-rituals.alchemical_bag.forbidden", "The laws of alchemy forbid opening a pocket dimension within another...");
        t.add("message.potions-n-rituals.alchemical_bag.no_bag", "You must carry this room's bag to leave it.");

        // Tooltips
        t.add("tooltip.potions-n-rituals.talisman_charge_line", "Gather %s Souls");
        t.add("tooltip.potions-n-rituals.talisman_charged_line", "The talisman overflows with spiritual energy.");
        t.add("tooltip.potions-n-rituals.bookmarks_count_line", "%s Bookmarks");
        t.add("tooltip.potions-n-rituals.imbued_line", "%s (%s hits remaining)");
        t.add("tooltip.potions-n-rituals.stored_xp", "%s XP points");
        t.add("tooltip.potions-n-rituals.capture_sphere.contains", "Contains: %s");
        t.add("tooltip.potions-n-rituals.horcrux", "A fragment of a soul is bound to this");

        // message
        t.add("message.potions-n-rituals.locked", "Locked");
        t.add("message.potions-n-rituals.unlocked", "Unlocked");
        t.add("message.potions-n-rituals.spirit.return", "Return to the material world...");
        t.add("message.potions-n-rituals.spirit.enter", "Entering the spirit world...");
        t.add("message.potions-n-rituals.nether_seal.broken", "§4§lThe seal of the fire dimension has been broken...");

        // aging
        t.add("gui.potions-n-rituals.aging", "Age: %s");
        t.add("gui.potions-n-rituals.aging.ageless", "Age: %s (ageless)");
        t.add("message.potions-n-rituals.aging.stage.youth", "Youth");
        t.add("message.potions-n-rituals.aging.stage.adult", "Adulthood");
        t.add("message.potions-n-rituals.aging.stage.mature", "Maturity");
        t.add("message.potions-n-rituals.aging.stage.senescence", "Senescence");
        t.add("message.potions-n-rituals.aging.older", "You feel older... (%s)");
        t.add("message.potions-n-rituals.aging.younger", "You feel younger... (%s)");
        t.add("message.potions-n-rituals.aging.beyond", "You have outlived your time. Death may come for you any day now...");
        t.add("message.potions-n-rituals.mix.refused", "These essences refuse to mix.");
        t.add("message.potions-n-rituals.aging.overdose", "Too many potions... your body pays the price and ages.");
        t.add("message.potions-n-rituals.aging.old_age_death", "%s died of old age");
        t.add("message.potions-n-rituals.aging.rebirth", "%s was reborn from their ashes");
        t.add("message.potions-n-rituals.aging.ageless_kept", "A Horcrux was sacrificed in your place. You remain ageless.");
        t.add("message.potions-n-rituals.aging.ageless_lost", "The power of the Philosopher's Stone fades. You start aging again.");
        t.add("message.potions-n-rituals.philosophers_stone.consumed", "Time no longer has any hold over you.");
        t.add("message.potions-n-rituals.philosophers_stone.already", "You are already ageless.");
        t.add("message.potions-n-rituals.horcrux.bound", "%s is now bound to your soul.");
        t.add("message.potions-n-rituals.horcrux.already_bound", "This creature is already a Horcrux.");
        t.add("message.potions-n-rituals.horcrux.backlash", "A fragment of your soul has been destroyed!");
        t.add("message.potions-n-rituals.transfusion.done", "Young blood courses through your veins...");
        t.add("message.potions-n-rituals.transfusion.too_soon", "Your body still refuses young blood: wait %s min.");
        t.add("message.potions-n-rituals.banned", "This is banned in this world.");
        t.add("tooltip.potions-n-rituals.banned", "Banned");
        t.add("message.potions-n-rituals.ritual.hint.banned", "This ritual is banned in this world...");
        t.add("message.potions-n-rituals.double_health.refused", "You still have a second life to lose.");
        t.add("message.potions-n-rituals.arrow.refused", "This essence does not cling to arrows.");
        t.add("message.potions-n-rituals.berserk.refused", "Your body could not bear another rage.");
        t.add("message.potions-n-rituals.gauntlet.refused", "The gauntlet refuses the power of this stone.");
        t.add("message.potions-n-rituals.ritual.hint.no_match", "This pattern answers to no ritual...");
        t.add("message.potions-n-rituals.ritual.hint.broken", "The pattern was broken!");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.ignite", "This pattern awaits a flame...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.kill", "This pattern demands a sacrifice, not a flame...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.suicide", "This pattern demands your own life...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.thunder_strike", "This pattern awaits fire from the sky, not yours...");
        t.add("message.potions-n-rituals.ritual.hint.catalyst.moonlight", "This pattern awaits the moon...");
        t.add("message.potions-n-rituals.ritual.hint.weather.rain", "The sky is too dry...");
        t.add("message.potions-n-rituals.ritual.hint.weather.thunder", "The sky is too calm...");
        t.add("message.potions-n-rituals.ritual.hint.weather.clear", "The sky is too restless...");
        t.add("message.potions-n-rituals.ritual.hint.xp.low", "You lack experience...");
        t.add("message.potions-n-rituals.ritual.hint.xp.high", "You have too much experience...");
        t.add("message.potions-n-rituals.ritual.hint.health.low", "You are too weak...");
        t.add("message.potions-n-rituals.ritual.hint.health.high", "You are too far from death...");
        t.add("message.potions-n-rituals.ritual.hint.height.low", "The sky is too far away...");
        t.add("message.potions-n-rituals.ritual.hint.height.high", "The earth is too far away...");
        t.add("message.potions-n-rituals.ritual.hint.brightness.low", "It is too dark...");
        t.add("message.potions-n-rituals.ritual.hint.brightness.high", "There is too much light...");
        t.add("message.potions-n-rituals.ritual.hint.time", "This is not the right hour...");
        t.add("message.potions-n-rituals.ritual.hint.dimension", "This world does not hear your call...");
        t.add("message.potions-n-rituals.ritual.hint.biome", "This land is not suitable...");
        t.add("message.potions-n-rituals.ritual.hint.effect", "A power is missing from your veins...");
        t.add("message.potions-n-rituals.ritual.hint.offhand", "Your other hand does not hold what is needed...");
        t.add("message.potions-n-rituals.ritual.trial.stay.warn", "Get back in the circle! %s s");
        t.add("message.potions-n-rituals.ritual.trial.stay.failed", "The circle stood empty...");
        t.add("message.potions-n-rituals.ritual.trial.rekindle.warn", "A pedestal is failing, light it again! %s s");
        t.add("message.potions-n-rituals.ritual.trial.rekindle.failed", "The flame went out...");
        t.add("message.potions-n-rituals.ritual.trial.defend.warn", "They are coming for the pedestals!");
        t.add("message.potions-n-rituals.ritual.trial.defend.failed", "A pedestal gave way...");
        t.add("message.potions-n-rituals.transfusion.need_syringe", "You need a Syringe to perform a transfusion.");
        t.add("message.potions-n-rituals.transfusion.ageless", "You no longer age, the blood is wasted on you.");
        t.add("commands.potions-n-rituals.aging.info", "%1$s: age %2$s/%5$s (%3$s, %4$s)");
        t.add("commands.potions-n-rituals.aging.ageless", "ageless");
        t.add("commands.potions-n-rituals.aging.mortal", "mortal");

        // miasma
        t.add("gui.potions-n-rituals.miasma", "Miasma: %s%% (%s)");
        t.add("message.potions-n-rituals.miasma.stage.healthy", "Healthy");
        t.add("message.potions-n-rituals.miasma.stage.irritation", "Irritation");
        t.add("message.potions-n-rituals.miasma.stage.intoxication", "Intoxication");
        t.add("message.potions-n-rituals.miasma.stage.poisoning", "Poisoning");
        t.add("message.potions-n-rituals.miasma.stage.overdose", "Overdose");
        t.add("message.potions-n-rituals.miasma.worse", "The miasma gnaws at you... (%s)");
        t.add("message.potions-n-rituals.miasma.better", "The miasma fades... (%s)");
        t.add("commands.potions-n-rituals.miasma.info", "%1$s: Miasma %2$s%% (%3$s)");

        // screen
        t.add("screen.potions-n-rituals.command_write.title", "Engrave a Command");
        t.add("screen.potions-n-rituals.command_write.placeholder", "Command");
        t.add("screen.potions-n-rituals.command_write.lack_of_xp", "Not enough XP levels");
        t.add("screen.potions-n-rituals.command_write.invalid", "Invalid command");
        t.add("screen.potions-n-rituals.command_write.forbidden", "The Quill refuses to write this command");
        t.add("screen.potions-n-rituals.command_write.cost", "COST");
        t.add("screen.potions-n-rituals.command_write.danger", "DANGER: this price will kill you");
        t.add("screen.potions-n-rituals.command_write.unsure", "What it copies will add to this price");
        t.add("screen.potions-n-rituals.command_write.execute", "Pay the Price");
    }

    // --- TES MÉTHODES DE REVERSE ET REGISTRE SPÉCIFIQUES À L'ANGLAIS ---
    private void registerWithAlchemicalStone(String id, String name) {
        register(id, name);
        addItem("alchemical_stone.effect." + id, name + " Stone");
    }

    private void registerVanilla(String id, String name) {
        t.add("item.minecraft.potion.effect." + id, "Potion of " + name);
        t.add("item.minecraft.splash_potion.effect." + id, "Splash Potion of " + name);
        t.add("item.minecraft.lingering_potion.effect." + id, "Lingering Potion of " + name);
        t.add("item.minecraft.tipped_arrow.effect." + id, "Arrow of " + name);
    }

    private void registerVanillaReverse(String id, String name) {
        t.add("item.minecraft.potion.effect." + id, name + " Potion");
        t.add("item.minecraft.splash_potion.effect." + id, name + " Splash Potion");
        t.add("item.minecraft.lingering_potion.effect." + id, name + " Lingering Potion");
        t.add("item.minecraft.tipped_arrow.effect." + id, name + " Arrow");
    }

    private void register(String id, String name) {
        registerVanilla(id, name);
        t.add("effect.potions-n-rituals." + id, name);
        addItem("syringe.effect.potions-n-rituals." + id, "Syringe of " + name);
    }

    private void registerElixir(String id, String name) {
        t.add("effect.potions-n-rituals." + id, "Permanent " + name);
        t.add("item.minecraft.potion.effect." + id, "Permanent " + name + " Elixir");
        t.add("item.minecraft.splash_potion.effect." + id, "Permanent " + name + " Splash Elixir");
        t.add("item.minecraft.lingering_potion.effect." + id, "Permanent " + name + " Lingering Elixir");
        t.add("item.minecraft.tipped_arrow.effect." + id, "Permanent " + name + " Arrow");
    }
}