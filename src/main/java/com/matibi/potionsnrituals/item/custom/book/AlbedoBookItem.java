package com.matibi.potionsnrituals.item.custom.book;

import com.matibi.potionsnrituals.book.BookPage;
import com.matibi.potionsnrituals.book.BookStructure;
import com.matibi.potionsnrituals.book.BookValues;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.util.BookUtils;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import java.util.List;

public class AlbedoBookItem extends CustomBookItem {
    public AlbedoBookItem() {
        super(new Item.Properties().setId(ResourceKey.create(
                Registries.ITEM,
                ModUtils.id("alchemy_guide_albedo"))
        ).stacksTo(1), () ->
                new BookStructure("item.potions-n-rituals.alchemy_guide_albedo")
                        .tableOfContents("book.potions-n-rituals.basic.toc")

                        // ── Chapitre : Chemin vers le Citrinitas ────────────────────────
                        .chapter("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.path", c -> c
                                .page(BookUtils.createIllustrationPage("nether_page"))
                                .page(new BookPage.TextPage("nether_gate",
                                        Component.translatable("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.rituals"),
                                        Component.translatable("book.potions-n-rituals.page.nether_gate.text")))
                                .page(BookUtils.createRitualPage("book.potions-n-rituals.page.ritual_pattern", "nether_gate_final", ""))
                                .page(BookUtils.createRitualSheetPage(Component.translatable("book.potions-n-rituals.sheet.title"), "nether_gate_final", null))
                                .page(new BookPage.TextPage(null,
                                        Component.translatable("book.potions-n-rituals.page.nether_gate.warning.title"),
                                        Component.translatable("book.potions-n-rituals.page.nether_gate.warning" + (ModConfig.get().nether_open ? ".open" : ""))))
                        )
                        // ── Chapitre : Les artefacts ────────────────────────────────────
                        .chapter("book.potions-n-rituals.page.alchemy_guide_albedo.chapter.artifacts", c -> c
                                .page(BookUtils.createIllustrationPage("artefact_page").onRightSide())
                                .subChapter(ModItems.TALISMAN, "book.potions-n-rituals.page.alchemy_guide_albedo.chapter.talisman", sub -> sub
                                        .page(BookUtils.createCraftingPage("talisman", "book.potions-n-rituals.page.talisman_recipe", ModItems.TALISMAN, "book.potions-n-rituals.page.talisman.desc").onLeftSide())
                                        .page(new BookPage.TextPage(null, null, Component.translatable("book.potions-n-rituals.page.talisman.more")))
                                )
                                .subChapter(BookUtils.getName(ModItems.ALCHEMICAL_BAG), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.ALCHEMICAL_BAG,
                                                "book.potions-n-rituals.page.artifact.alchemical_bag.desc",
                                                "book.potions-n-rituals.page.artifact.alchemical_bag.craft"))
                                .subChapter(BookUtils.getName(ModItems.SPIRIT_MIRROR), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.SPIRIT_MIRROR,
                                                "book.potions-n-rituals.page.artifact.spirit_mirror.desc",
                                                ""))
                                .subChapter(BookUtils.getName(ModItems.NETHER_SEAL_BREAKER), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.NETHER_SEAL_BREAKER,
                                                "book.potions-n-rituals.page.artifact.nether_seal_breaker.desc",
                                                "book.potions-n-rituals.page.artifact.nether_seal_breaker.craft"))
                                .subChapter(BookUtils.getName(ModItems.DECOY), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.DECOY,
                                                "book.potions-n-rituals.page.artifact.decoy.desc",
                                                ""))
                                .subChapter(ModItems.BREAKABLE_POTION, BookUtils.getName(ModItems.BREAKABLE_POTION), sub -> sub
                                        .page(new BookPage.ImagePage("breakable_potion", Component.literal("§l" + BookUtils.getName(ModItems.BREAKABLE_POTION)),
                                                List.of(BookPage.Image.fromItem(PotionContents.createItemStack(ModItems.BREAKABLE_POTION, Potions.HEALING))),
                                                Component.translatable("book.potions-n-rituals.page.artifact.breakable_potion.desc")).onLeftSide())
                                        .page(new BookPage.TextPage(null, Component.translatable("book.potions-n-rituals.page.how_to_obtain"),
                                                Component.translatable("book.potions-n-rituals.page.artifact.breakable_potion.more", BookValues.breakablePotion()))))
                                .subChapter(BookUtils.getName(ModItems.ALCHEMICAL_STONE), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.ALCHEMICAL_STONE,
                                                "book.potions-n-rituals.page.artifact.alchemical_stone.desc",
                                                ""))
                                .subChapter(BookUtils.getName(ModItems.GAUNTLET), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.GAUNTLET,
                                                "book.potions-n-rituals.page.artifact.gauntlet.desc",
                                                "book.potions-n-rituals.page.artifact.gauntlet.craft"))
                                .subChapter(BookUtils.getName(ModItems.RING), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.RING,
                                                "book.potions-n-rituals.page.artifact.invisibility_ring.desc",
                                                ""))
                                .subChapter(BookUtils.getName(ModItems.CLOAK), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.CLOAK,
                                                "book.potions-n-rituals.page.artifact.invisibility_cloak.desc",
                                                ""))
                                .subChapter(BookUtils.getName(ModItems.PHOENIX_QUILL), sub ->
                                        BookUtils.createTalismanThroughRitualChapter(sub, ModItems.PHOENIX_QUILL,
                                                "book.potions-n-rituals.page.artifact.phoenix_quill.desc"))
                                .subChapter(BookUtils.getName(ModItems.LOCK), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.LOCK,
                                                "book.potions-n-rituals.page.artifact.lock.desc",
                                                ""))
                                .subChapter(BookUtils.getName(ModItems.KEY), sub ->
                                        BookUtils.createTalismanChapter(sub, ModItems.KEY,
                                                "book.potions-n-rituals.page.artifact.key.desc",
                                                ""))
                        )
                        // ── Chapitre : Les alchemical stones ────────────────────────────
                        .chapter("item.potions-n-rituals.alchemical_stone", c -> c
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.ACID)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.ACID))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.PETRIFICATION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.PETRIFICATION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.ALCHEMIST)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.ALCHEMIST))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.IGNITION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.IGNITION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.PHOTOSYNTHESIS)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.PHOTOSYNTHESIS))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.LEVITATION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.LEVITATION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.RESURRECTION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.RESURRECTION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.FREEZING)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.FREEZING))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.HYDROPHOBIA)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.HYDROPHOBIA))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.SENESCENCE)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.SENESCENCE))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.REJUVENATION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.REJUVENATION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.PURIFICATION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.PURIFICATION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.GLOWING)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.GLOWING))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.GHOST_WALK)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.GHOST_WALK))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.ACTIVATION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.ACTIVATION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.MAGNETISM)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.MAGNETISM))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.ZEUS)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.ZEUS))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.THORNS)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.THORNS))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.UNSTABLE)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.UNSTABLE))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.DWARF)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.DWARF))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.GIANT)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.GIANT))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.OBLIVION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.OBLIVION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.MASKING)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.MASKING))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.REALITY_CHECK)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.REALITY_CHECK))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.CLUMSINESS)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.CLUMSINESS))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.XP_LIFE)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.XP_LIFE))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.XP_BOOST)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.XP_BOOST))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.XP_REDUCTION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.XP_REDUCTION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.SHORT_COOLDOWN)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.SHORT_COOLDOWN))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.LONG_COOLDOWN)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.LONG_COOLDOWN))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.REACTIVATION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.REACTIVATION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.EMPATHY)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.EMPATHY))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.NO_INTERACTION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.NO_INTERACTION))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.ASTHMA)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.ASTHMA))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.BRAINWASHING)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.BRAINWASHING))
                                .subChapter(BookUtils.getName(AlchemicalStone.getItemStack(ModAlchemicalStone.ZOMBIE_CONTAGION)),
                                        s -> BookUtils.createStoneChapter(s, ModAlchemicalStone.ZOMBIE_CONTAGION))
                        )
        );
    }
}