package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.book.BookCondition;
import com.matibi.potionsnrituals.book.Discoveries;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.mojang.serialization.JsonOps;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;

import java.util.List;

/** Ce qui ouvre les pages scellées des livres. */
public final class BookTests {

    static {
        TestRegistry.register("book_seals_open_on_effects", BookTests::testEffects);
        TestRegistry.register("book_seals_open_on_items", BookTests::testItems);
        TestRegistry.register("book_seals_open_on_potions", BookTests::testPotions);
        TestRegistry.register("book_seals_ignore_banned_items", BookTests::testBannedItem);
        TestRegistry.register("book_seals_open_on_advancements", BookTests::testAdvancements);
    }

    private static TestResult testEffects(TestContext ctx) {
        var h = ctx.helper();
        var player = ctx.player();
        Discoveries before = Discoveries.of(player);
        var active = new BookCondition.HasEffect(MobEffects.LUCK);
        var known = new BookCondition.KnowsEffect(MobEffects.LUCK);
        var instant = new BookCondition.KnowsEffect(MobEffects.INSTANT_HEALTH);
        try {
            player.removeEffect(MobEffects.LUCK);
            player.setAttached(ModAttachments.DISCOVERIES, Discoveries.NONE);
            h.assertFalse(active.met(player) || known.met(player) || instant.met(player), "everything starts sealed");

            h.giveEffect(MobEffects.LUCK, 200);
            h.assertTrue(active.met(player) && known.met(player), "the effect opens both pages");
            player.removeEffect(MobEffects.LUCK);
            h.assertFalse(active.met(player), "the page of an active effect closes with it");
            h.assertTrue(known.met(player), "a known effect stays known");

            new PotionContents(Potions.HEALING).applyToLivingEntity(player, 1f);
            h.assertTrue(instant.met(player), "an instant effect is known too");
        } finally {
            player.removeEffect(MobEffects.LUCK);
            player.setAttached(ModAttachments.DISCOVERIES, before);
        }
        return TestResult.pass();
    }

    private static TestResult testItems(TestContext ctx) {
        var h = ctx.helper();
        var player = ctx.player();
        Discoveries before = Discoveries.of(player);
        try {
            player.setAttached(ModAttachments.DISCOVERIES, Discoveries.NONE);
            CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), new ItemStack(Items.DIRT));
            h.assertEquals(Discoveries.NONE, Discoveries.of(player), "an item no page waits for is not remembered");
            CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), new ItemStack(ModItems.PHILOSOPHERS_STONE));
            Discoveries found = Discoveries.of(player);
            h.assertTrue(found.knows(ModItems.PHILOSOPHERS_STONE), "an awaited item is remembered");
            h.assertTrue(new BookCondition.HadItem(ModItems.PHILOSOPHERS_STONE).met(player), "and opens its page");

            var saved = Discoveries.CODEC.encodeStart(JsonOps.INSTANCE, found).getOrThrow();
            h.assertEquals(found, Discoveries.CODEC.parse(JsonOps.INSTANCE, saved).getOrThrow(), "survives a save");
            ByteBuf buffer = Unpooled.buffer();
            try {
                Discoveries.STREAM_CODEC.encode(buffer, found);
                h.assertEquals(found, Discoveries.STREAM_CODEC.decode(buffer), "survives the network");
            } finally {
                buffer.release();
            }
        } finally {
            player.setAttached(ModAttachments.DISCOVERIES, before);
        }
        return TestResult.pass();
    }

    private static TestResult testPotions(TestContext ctx) {
        var h = ctx.helper();
        var player = ctx.player();
        Discoveries before = Discoveries.of(player);
        boolean discover = ModConfig.get().discover_potions;
        var turtle = new BookCondition.KnowsPotion(Potions.TURTLE_MASTER);
        var slowness = new BookCondition.KnowsPotion(Potions.SLOWNESS);
        try {
            ModConfig.get().discover_potions = true;
            h.clearEffects();
            player.setAttached(ModAttachments.DISCOVERIES, Discoveries.NONE);
            h.assertFalse(turtle.met(player) || slowness.met(player), "everything starts sealed");
            ModConfig.get().discover_potions = false;
            h.assertTrue(turtle.met(player) && slowness.met(player), "the config can open them all");
            ModConfig.get().discover_potions = true;

            new PotionContents(Potions.LONG_SLOWNESS).applyToLivingEntity(player, 1f);
            h.clearEffects();
            h.assertTrue(slowness.met(player), "any version of the potion opens its pages");
            h.assertFalse(turtle.met(player), "one of its two effects is not enough");

            new PotionContents(Potions.TURTLE_MASTER).applyToLivingEntity(player, 1f);
            h.clearEffects();
            h.assertTrue(turtle.met(player), "the potion itself opens them");
        } finally {
            ModConfig.get().discover_potions = discover;
            h.clearEffects();
            player.setAttached(ModAttachments.DISCOVERIES, before);
        }
        return TestResult.pass();
    }

    private static TestResult testBannedItem(TestContext ctx) {
        var h = ctx.helper();
        var player = ctx.player();
        Discoveries before = Discoveries.of(player);
        List<String> banned = ModConfig.get().banned_items;
        var stone = new BookCondition.HadItem(ModItems.PHILOSOPHERS_STONE);
        try {
            h.clearInventory();
            player.setAttached(ModAttachments.DISCOVERIES, Discoveries.NONE);
            h.assertFalse(stone.met(player), "the page starts sealed");
            ModConfig.get().banned_items = List.of("philosophers_stone");
            h.assertTrue(stone.met(player), "nobody can get a banned item, so it seals nothing");
        } finally {
            ModConfig.get().banned_items = banned;
            player.setAttached(ModAttachments.DISCOVERIES, before);
        }
        return TestResult.pass();
    }

    private static TestResult testAdvancements(TestContext ctx) {
        var h = ctx.helper();
        var player = ctx.player();
        var id = ModUtils.id("senescence");
        var condition = new BookCondition.HasAdvancement(id);
        var advancement = ctx.server().getAdvancements().get(id);
        h.assertNotNull(advancement, "the advancement exists");
        h.assertFalse(new BookCondition.HasAdvancement(ModUtils.id("nowhere")).met(player), "an unknown one opens nothing");
        // Un succès déjà obtenu par le joueur reste à lui.
        if (condition.met(player)) return TestResult.pass();
        var progress = player.getAdvancements();
        try {
            advancement.value().criteria().keySet().forEach(criterion -> progress.award(advancement, criterion));
            h.assertTrue(condition.met(player), "the advancement opens its page");
        } finally {
            advancement.value().criteria().keySet().forEach(criterion -> progress.revoke(advancement, criterion));
        }
        return TestResult.pass();
    }
}
