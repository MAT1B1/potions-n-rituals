package com.matibi.potionsnrituals.item.custom.book;

import com.matibi.potionsnrituals.book.BookStructure;
import com.matibi.potionsnrituals.book.BookValues;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.BookUtils;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class NigredoBookItem extends CustomBookItem {
    public NigredoBookItem() {
        super(new Item.Properties().setId(ResourceKey.create(
                Registries.ITEM,
                ModUtils.id("alchemy_guide_nigredo"))
        ).stacksTo(1), () ->
                new BookStructure("item.potions-n-rituals.alchemy_guide_nigredo")
                        .tableOfContents("book.potions-n-rituals.basic.toc")

                        // ── Chapitre : La Matière ───────────────────────────────────────
                        .chapter("book.potions-n-rituals.nigredo.chapter.matter", c -> c
                                .page(BookUtils.createFurnacePage("sulfur", "book.potions-n-rituals.basic.nigredo.sulfur", ModItems.SULFUR_BALL, ""))
                                .page(BookUtils.createFurnacePage("mercury", "book.potions-n-rituals.basic.nigredo.mercury", ModItems.MERCURY_BALL, ""))
                                .page(BookUtils.createFurnacePage("salt", "book.potions-n-rituals.basic.nigredo.salt", ModItems.SALT, ""))
                                .page(BookUtils.createCraftingPage("materia_prima", "book.potions-n-rituals.nigredo.materia", ModItems.MATERIA_PRIMA, ""))
                        )
                        // ── Chapitre : Le Sang ──────────────────────────────────────────
                        .chapter("book.potions-n-rituals.nigredo.blood.extract.title", c -> c
                                .subChapter(ModItems.SYRINGE, "book.potions-n-rituals.nigredo.blood.syringe.title", sub -> sub
                                        .page(BookUtils.createCraftingPage("syringe", "book.potions-n-rituals.nigredo.blood.syringe.title", ModItems.SYRINGE, "book.potions-n-rituals.nigredo.blood.syringe.craft"))
                                        .page(BookUtils.createStandardPage("blood", "book.potions-n-rituals.nigredo.blood.extract.title", "book.potions-n-rituals.nigredo.blood.extract.body")))
                        )
                        // ── Chapitre : Le Miasme ────────────────────────────────────────
                        .chapter("book.potions-n-rituals.nigredo.miasma.chapter", c -> c
                                .page(BookUtils.createStandardPage(
                                        "miasma_residue",
                                        "book.potions-n-rituals.nigredo.miasma.residue.title",
                                        "book.potions-n-rituals.nigredo.miasma.residue.body"
                                ))
                                .page(BookUtils.createStandardPage(
                                        "miasma_body",
                                        "book.potions-n-rituals.nigredo.miasma.body.title",
                                        "book.potions-n-rituals.nigredo.miasma.body.body",
                                        BookValues.miasmaStages()
                                ))
                        )
                        // ── Chapitre : Le Vieillissement ────────────────────────────────
                        .chapter("book.potions-n-rituals.nigredo.chapter.aging", c -> c
                                .page(BookUtils.createStandardPage("aging_stages",
                                        "book.potions-n-rituals.nigredo.aging.stages.title",
                                        "book.potions-n-rituals.nigredo.aging.stages.body"))
                                .page(BookUtils.createStandardPage("aging_accelerators",
                                        "book.potions-n-rituals.nigredo.aging.accelerators.title",
                                        "book.potions-n-rituals.nigredo.aging.accelerators.body"))
                                .page(BookUtils.createStandardPage("aging_death",
                                        "book.potions-n-rituals.nigredo.aging.death.title",
                                        "book.potions-n-rituals.nigredo.aging.death.body",
                                        BookValues.oldAgeDeath()))
                                .page(BookUtils.createStandardPage("aging_slow",
                                        "book.potions-n-rituals.nigredo.aging.slow.title",
                                        "book.potions-n-rituals.nigredo.aging.slow.body",
                                        BookValues.slowingAge()))
                        )
                        // ── Chapitre : Les Ingrédients ──────────────────────────────────
                        .chapter("book.potions-n-rituals.nigredo.chapter.ingredients", NigredoBookItem::ingredients)
        );
    }

    /** Où trouver tout ce qui va dans l'alambic, sans dire ce qu'il en sort : c'est le sujet d'Albedo. */
    private static void ingredients(BookStructure.Chapter c) {
        // Les bases de l'alambic
        ingredient(c, "nether_wart", BookUtils.getName(Items.NETHER_WART), Items.NETHER_WART);
        ingredient(c, "redstone", BookUtils.getName(Items.REDSTONE), Items.REDSTONE, Items.REDSTONE_BLOCK);
        ingredient(c, "glowstone_dust", BookUtils.getName(Items.GLOWSTONE_DUST), Items.GLOWSTONE_DUST);
        ingredient(c, "gunpowder", BookUtils.getName(Items.GUNPOWDER), Items.GUNPOWDER);
        ingredient(c, "dragon_breath", BookUtils.getName(Items.DRAGON_BREATH), Items.DRAGON_BREATH);
        ingredient(c, "amethyst_shard", BookUtils.getName(Items.AMETHYST_SHARD), Items.AMETHYST_SHARD);
        ingredient(c, "fermented_spider_eye", BookUtils.getName(Items.FERMENTED_SPIDER_EYE), Items.FERMENTED_SPIDER_EYE);
        // Ce qui pousse
        ingredient(c, "sugar", BookUtils.getName(Items.SUGAR), Items.SUGAR);
        ingredient(c, "glow_berries", BookUtils.getName(Items.GLOW_BERRIES), Items.GLOW_BERRIES);
        ingredient(c, "sweet_berries", BookUtils.getName(Items.SWEET_BERRIES), Items.SWEET_BERRIES);
        ingredient(c, "bamboo", BookUtils.getName(Items.BAMBOO), Items.BAMBOO);
        ingredient(c, "poppy", BookUtils.getName(Items.POPPY), Items.POPPY);
        ingredient(c, "lily_pad", BookUtils.getName(Items.LILY_PAD), Items.LILY_PAD);
        ingredient(c, "sunflower", BookUtils.getName(Items.SUNFLOWER), Items.SUNFLOWER);
        ingredient(c, "cactus", BookUtils.getName(Items.CACTUS), Items.CACTUS);
        ingredient(c, "wither_rose", BookUtils.getName(Items.WITHER_ROSE), Items.WITHER_ROSE);
        ingredient(c, "beetroot", BookUtils.getName(Items.BEETROOT), Items.BEETROOT);
        ingredient(c, "torchflower", BookUtils.getName(Items.TORCHFLOWER), Items.TORCHFLOWER);
        ingredient(c, "pitcher_plant", BookUtils.getName(Items.PITCHER_PLANT), Items.PITCHER_PLANT);
        ingredient(c, "leaf_litter", BookUtils.getName(Items.LEAF_LITTER), Items.LEAF_LITTER);
        ingredient(c, "glistering_melon_slice", BookUtils.getName(Items.GLISTERING_MELON_SLICE), Items.GLISTERING_MELON_SLICE);
        ingredient(c, "golden_carrot", BookUtils.getName(Items.GOLDEN_CARROT), Items.GOLDEN_CARROT);
        ingredient(c, "golden_apple", BookUtils.getName(Items.GOLDEN_APPLE), Items.GOLDEN_APPLE);
        ingredient(c, "golden_dandelion", BookUtils.getName(Items.GOLDEN_DANDELION), Items.GOLDEN_DANDELION);
        ingredient(c, "crops", "book.potions-n-rituals.nigredo.ingredient.crops.title", ModItems.POISONOUS_CARROT, ModItems.POISONOUS_BEETROOT);
        ingredient(c, "poisonous_potato", BookUtils.getName(Items.POISONOUS_POTATO), Items.POISONOUS_POTATO);
        ingredient(c, "resin_clump", BookUtils.getName(Items.RESIN_CLUMP), Items.RESIN_CLUMP);
        // Ce qui vient des créatures
        ingredient(c, "claw", BookUtils.getName(ModItems.CLAW), ModItems.CLAW);
        ingredient(c, "bat_wing", BookUtils.getName(ModItems.BAT_WING), ModItems.BAT_WING);
        ingredient(c, "zombie", "book.potions-n-rituals.nigredo.ingredient.zombie.title", ModItems.ZOMBIE_BRAIN, ModItems.ZOMBIE_LUNG);
        ingredient(c, "witch_finger", BookUtils.getName(ModItems.WITCH_S_FINGER), ModItems.WITCH_S_FINGER);
        ingredient(c, "rotten_flesh", BookUtils.getName(Items.ROTTEN_FLESH), Items.ROTTEN_FLESH);
        ingredient(c, "spider_eye", BookUtils.getName(Items.SPIDER_EYE), Items.SPIDER_EYE);
        ingredient(c, "bone_meal", BookUtils.getName(Items.BONE_MEAL), Items.BONE_MEAL);
        ingredient(c, "slime", BookUtils.getName(Items.SLIME_BALL), Items.SLIME_BALL, Items.SLIME_BLOCK);
        ingredient(c, "feather", BookUtils.getName(Items.FEATHER), Items.FEATHER);
        ingredient(c, "ink_sac", BookUtils.getName(Items.INK_SAC), Items.INK_SAC);
        ingredient(c, "pufferfish", BookUtils.getName(Items.PUFFERFISH), Items.PUFFERFISH);
        ingredient(c, "rabbit_foot", BookUtils.getName(Items.RABBIT_FOOT), Items.RABBIT_FOOT);
        ingredient(c, "turtle_helmet", BookUtils.getName(Items.TURTLE_HELMET), Items.TURTLE_HELMET);
        ingredient(c, "phantom_membrane", BookUtils.getName(Items.PHANTOM_MEMBRANE), Items.PHANTOM_MEMBRANE);
        ingredient(c, "ender_pearl", BookUtils.getName(Items.ENDER_PEARL), Items.ENDER_PEARL);
        ingredient(c, "milk_bucket", BookUtils.getName(Items.MILK_BUCKET), Items.MILK_BUCKET);
        ingredient(c, "honeycomb", BookUtils.getName(Items.HONEYCOMB), Items.HONEYCOMB);
        ingredient(c, "cobweb", BookUtils.getName(Items.COBWEB), Items.COBWEB);
        ingredient(c, "blaze_powder", BookUtils.getName(Items.BLAZE_POWDER), Items.BLAZE_POWDER);
        ingredient(c, "magma_cream", BookUtils.getName(Items.MAGMA_CREAM), Items.MAGMA_CREAM);
        ingredient(c, "ghast_tear", BookUtils.getName(Items.GHAST_TEAR), Items.GHAST_TEAR);
        ingredient(c, "breeze_rod", BookUtils.getName(Items.BREEZE_ROD), Items.BREEZE_ROD);
        ingredient(c, "ice_ball", BookUtils.getName(Items.ICE_BALL), Items.ICE_BALL);
        ingredient(c, "creeper_head", BookUtils.getName(Items.CREEPER_HEAD), Items.CREEPER_HEAD);
        ingredient(c, "totem_of_undying", BookUtils.getName(Items.TOTEM_OF_UNDYING), Items.TOTEM_OF_UNDYING);
        // Ce qui vient de la pierre, du métal et de l'atelier
        ingredient(c, "stone", BookUtils.getName(Items.STONE), Items.STONE);
        ingredient(c, "magma_block", BookUtils.getName(Items.MAGMA_BLOCK), Items.MAGMA_BLOCK);
        ingredient(c, "iron", "book.potions-n-rituals.nigredo.ingredient.iron.title", Items.IRON_ORE, Items.IRON_INGOT);
        ingredient(c, "lapis_lazuli", BookUtils.getName(Items.LAPIS_LAZULI), Items.LAPIS_LAZULI);
        ingredient(c, "obsidian", BookUtils.getName(Items.OBSIDIAN), Items.OBSIDIAN);
        ingredient(c, "snowball", BookUtils.getName(Items.SNOWBALL), Items.SNOWBALL);
        ingredient(c, "echo_shard", BookUtils.getName(Items.ECHO_SHARD), Items.ECHO_SHARD);
        ingredient(c, "clock", BookUtils.getName(Items.CLOCK), Items.CLOCK);
        ingredient(c, "anvil", BookUtils.getName(Items.ANVIL), Items.ANVIL);
        ingredient(c, "firework_star", BookUtils.getName(Items.FIREWORK_STAR), Items.FIREWORK_STAR);
        ingredient(c, "oxydation", BookUtils.getName(ModItems.OXYDATION), ModItems.OXYDATION);
        ingredient(c, "charged_copper", BookUtils.getName(ModItems.CHARGED_COPPER), ModItems.CHARGED_COPPER);
    }

    private static void ingredient(BookStructure.Chapter c, String id, String title, Item... items) {
        c.subChapter(title, sub -> sub.page(BookUtils.createIngredientPage(id, title, items)));
    }
}
