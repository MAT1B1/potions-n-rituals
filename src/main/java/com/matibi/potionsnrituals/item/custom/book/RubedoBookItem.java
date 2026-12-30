package com.matibi.potionsnrituals.item.custom.book;

import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.book.BookPage;
import com.matibi.potionsnrituals.book.BookStructure;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.BookUtils;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class RubedoBookItem extends CustomBookItem {

    private static BookPage text(String id, String title, String body) {
        return new BookPage.TextPage(id, Component.translatable(title), Component.translatable(body));
    }

    public RubedoBookItem() {
        super(new Item.Properties().setId(ResourceKey.create(
                Registries.ITEM,
                ModUtils.id("alchemy_guide_rubedo"))
        ).stacksTo(1), () ->
                new BookStructure("item.potions-n-rituals.alchemy_guide_rubedo")
                        .tableOfContents("book.potions-n-rituals.basic.toc")

                        // ── Chapitre : Accomplir un Rituel ──────────────────────────────
                        .chapter("book.potions-n-rituals.rubedo.how.chapter", c -> c
                                .page(BookUtils.createCraftingPage("pedestal", "book.potions-n-rituals.rubedo.how.pedestal.title", ModBlocks.PEDESTAL.asItem(), "book.potions-n-rituals.rubedo.how.pedestal.body"))
                                .page(BookUtils.createStandardPage("ritual_pattern", "book.potions-n-rituals.rubedo.how.pattern.title", "book.potions-n-rituals.rubedo.how.pattern.body"))
                                .page(BookUtils.createStandardPage("ritual_trigger", "book.potions-n-rituals.rubedo.how.trigger.title", "book.potions-n-rituals.rubedo.how.trigger.body"))
                                .page(BookUtils.createStandardPage("ritual_price", "book.potions-n-rituals.rubedo.how.price.title", "book.potions-n-rituals.rubedo.how.price.body"))
                        )
                        .chapter("book.potions-n-rituals.rubedo.chapter.rituals", c -> c
                                .subChapter("book.potions-n-rituals.page.rubedo.skeleton_horse", sub ->
                                        BookUtils.createRitualChapter(sub,
                                            "book.potions-n-rituals.page.rubedo.skeleton_horse",
                                            "skeleton_horse_summon_ritual",
                                            "book.potions-n-rituals.page.rubedo.skeleton_horse.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.ancient_debris",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.ancient_debris",
                                                "ancient_debris_ritual",
                                                "book.potions-n-rituals.page.rubedo.ancient_debris.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.random_effect",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.random_effect",
                                                "random_effect",
                                                "book.potions-n-rituals.page.rubedo.random_effect.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.summon_thunderstorm",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.summon_thunderstorm",
                                                "summon_thunderstorm",
                                                "book.potions-n-rituals.page.rubedo.summon_thunderstorm.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.echo_shard",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.echo_shard",
                                                "echo_shard_ritual",
                                                "book.potions-n-rituals.page.rubedo.echo_shard.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.summon_night",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.summon_night",
                                                "summon_night",
                                                "book.potions-n-rituals.page.rubedo.summon_night.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.nether_gate",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.nether_gate",
                                                "nether_gate_final",
                                                "book.potions-n-rituals.page.rubedo.nether_gate.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.seal_nether",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.seal_nether",
                                                "seal_nether",
                                                "book.potions-n-rituals.page.rubedo.seal_nether.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.phoenix_quill",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.phoenix_quill",
                                                "phoenix_quill_ritual",
                                                "book.potions-n-rituals.page.rubedo.phoenix_quill.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.perm_health",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.perm_health",
                                                "potion_perm_health_ritual",
                                                "book.potions-n-rituals.page.rubedo.perm_health.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.perm_strength",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.perm_strength",
                                                "potion_perm_strength_ritual",
                                                "book.potions-n-rituals.page.rubedo.perm_strength.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.perm_speed",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.perm_speed",
                                                "potion_perm_speed_ritual",
                                                "book.potions-n-rituals.page.rubedo.perm_speed.desc"
                                        )
                                )
                                .subChapter("book.potions-n-rituals.page.rubedo.infinity",  sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.page.rubedo.infinity",
                                                "potion_infinity_ritual",
                                                "book.potions-n-rituals.page.rubedo.infinity.desc"
                                        )
                                )
                        )

                        // ── Chapitre : La Pierre Philosophale ───────────────────────────
                        .chapter("book.potions-n-rituals.rubedo.chapter.stone", c -> c
                                .subChapter("book.potions-n-rituals.rubedo.stone.ritual", sub ->
                                        BookUtils.createRitualChapter(sub,
                                                "book.potions-n-rituals.rubedo.stone.ritual",
                                                "philosophers_stone_ritual",
                                                "book.potions-n-rituals.rubedo.stone.ritual.desc"))
                                .subChapter(ModItems.PHILOSOPHERS_STONE, "book.potions-n-rituals.rubedo.stone.effect", sub -> sub
                                        .page(text("stone_effect",
                                                "book.potions-n-rituals.rubedo.stone.effect",
                                                "book.potions-n-rituals.rubedo.stone.effect.body"))
                                        .page(text("stone_limit",
                                                "book.potions-n-rituals.rubedo.stone.limit",
                                                "book.potions-n-rituals.rubedo.stone.limit.body")))
                        )

                        // ── Chapitre : Les Horcruxes ────────────────────────────────────
                        .chapter("book.potions-n-rituals.rubedo.chapter.horcrux", c -> c
                                .subChapter(ModItems.ALCHEMICAL_NAIL, "book.potions-n-rituals.rubedo.horcrux.nail", sub -> sub
                                        .page(BookUtils.createCraftingPage("alchemical_nail_craft",
                                                "book.potions-n-rituals.rubedo.horcrux.nail",
                                                ModItems.ALCHEMICAL_NAIL,
                                                "book.potions-n-rituals.rubedo.horcrux.nail.desc")))
                                .subChapter(ModItems.ALCHEMICAL_NAIL, "book.potions-n-rituals.rubedo.horcrux.bind", sub -> sub
                                        .page(text("horcrux_bind",
                                                "book.potions-n-rituals.rubedo.horcrux.bind",
                                                "book.potions-n-rituals.rubedo.horcrux.bind.body")))
                                .subChapter(ModItems.ALCHEMICAL_NAIL, "book.potions-n-rituals.rubedo.horcrux.protection", sub -> sub
                                        .page(text("horcrux_protection",
                                                "book.potions-n-rituals.rubedo.horcrux.protection",
                                                "book.potions-n-rituals.rubedo.horcrux.protection.body"))
                                        .page(text("horcrux_backlash",
                                                "book.potions-n-rituals.rubedo.horcrux.backlash",
                                                "book.potions-n-rituals.rubedo.horcrux.backlash.body")))
                        )
        );
    }
}
