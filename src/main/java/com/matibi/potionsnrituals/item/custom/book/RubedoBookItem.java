package com.matibi.potionsnrituals.item.custom.book;

import com.matibi.potionsnrituals.book.BookPage;
import com.matibi.potionsnrituals.book.BookStructure;
import com.matibi.potionsnrituals.book.BookValues;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.BookUtils;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class RubedoBookItem extends CustomBookItem {

    private static BookPage text(String id, String title, String body, Object... values) {
        return new BookPage.TextPage(id, Component.translatable(title), Component.translatable(body, values));
    }

    public RubedoBookItem() {
        super(new Item.Properties().setId(ResourceKey.create(
                Registries.ITEM,
                ModUtils.id("alchemy_guide_rubedo"))
        ).stacksTo(1), () ->
                new BookStructure("item.potions-n-rituals.alchemy_guide_rubedo")
                        .tableOfContents("book.potions-n-rituals.basic.toc")

                        // ── Chapitre : Le Vieillissement ────────────────────────────────
                        .chapter("book.potions-n-rituals.rubedo.chapter.aging", c -> c
                                .page(text("aging_stages",
                                        "book.potions-n-rituals.rubedo.aging.stages.title",
                                        "book.potions-n-rituals.rubedo.aging.stages.body"))
                                .page(text("aging_accelerators",
                                        "book.potions-n-rituals.rubedo.aging.accelerators.title",
                                        "book.potions-n-rituals.rubedo.aging.accelerators.body"))
                                .page(text("aging_death",
                                        "book.potions-n-rituals.rubedo.aging.death.title",
                                        "book.potions-n-rituals.rubedo.aging.death.body",
                                        BookValues.oldAgeDeath()))
                                .page(text("aging_slow",
                                        "book.potions-n-rituals.rubedo.aging.slow.title",
                                        "book.potions-n-rituals.rubedo.aging.slow.body",
                                        BookValues.slowingAge()))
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
