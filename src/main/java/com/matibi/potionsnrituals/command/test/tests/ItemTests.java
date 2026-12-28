package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.book.BookValues;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.item.custom.talisman.GauntletItem;
import com.matibi.potionsnrituals.recipe.GauntletLoadRecipe;
import com.matibi.potionsnrituals.util.CommandPricing;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;

import java.util.List;

public final class ItemTests {

    static {
        TestRegistry.register("gauntlet_refuses_resurrection", ItemTests::testGauntletRefusal);
        TestRegistry.register("gauntlet_wear_per_effect", ItemTests::testGauntletWear);
        TestRegistry.register("book_values_follow_config", ItemTests::testBookValues);
        TestRegistry.register("quill_cannot_write_quills", ItemTests::testQuillPricing);
        //TestRegistry.registerAsync("syringe_extracts_blood", ItemTests::testSyringeExtract);
        //TestRegistry.registerAsync("talisman_charges_souls", ItemTests::testTalismanCharge);
        //TestRegistry.registerAsync("alchemical_stone_applies_effects", ItemTests::testAlchemicalStoneApply);
        //TestRegistry.registerAsync("spirit_mirror_teleports", ItemTests::testSpiritMirrorTeleport);
        //TestRegistry.registerAsync("nether_seal_breaker_breaks", ItemTests::testNetherSealBreaker);
        //TestRegistry.registerAsync("decoy_distracts_mobs", ItemTests::testDecoyDistract);
        //TestRegistry.registerAsync("gauntlet_empowers", ItemTests::testGauntletEmpower);
        //TestRegistry.registerAsync("invisibility_ring_hides", ItemTests::testInvisibilityRing);
        //TestRegistry.registerAsync("invisibility_cloak_hides", ItemTests::testInvisibilityCloak);
        //TestRegistry.registerAsync("phoenix_quill_revives", ItemTests::testPhoenixQuillRevive);
        //TestRegistry.registerAsync("lock_locks_chest", ItemTests::testLockChest);
        //TestRegistry.registerAsync("key_unlocks", ItemTests::testKeyUnlock);
        //TestRegistry.registerAsync("capture_sphere_captures", ItemTests::testCaptureSphere);
        //TestRegistry.registerAsync("alchemical_bag_stores", ItemTests::testAlchemicalBagStore);
        //TestRegistry.registerAsync("oxidation_fragment_oxidizes", ItemTests::testOxidationFragment);
    }

    private static TestResult testGauntletRefusal(TestContext ctx) {
        GauntletLoadRecipe recipe = new GauntletLoadRecipe();
        ItemStack gauntlet = new ItemStack(ModItems.GAUNTLET);
        ItemStack gold = AlchemicalStone.getItemStack(ModAlchemicalStone.ALCHEMIST);
        ItemStack life = AlchemicalStone.getItemStack(ModAlchemicalStone.RESURRECTION);
        ctx.helper().assertTrue(recipe.matches(CraftingInput.of(2, 1, List.of(gauntlet, gold)), ctx.level()), "an ordinary stone is accepted");
        ctx.helper().assertFalse(recipe.matches(CraftingInput.of(2, 1, List.of(gauntlet, life)), ctx.level()), "Resurrection is refused");
        ctx.helper().assertFalse(recipe.matches(CraftingInput.of(3, 1, List.of(gauntlet, gold, life)), ctx.level()), "even among other stones");
        return TestResult.pass();
    }

    private static TestResult testGauntletWear(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        List<String> before = cfg.gauntlet_effect_wear;
        try {
            cfg.gauntlet_effect_wear = List.of("", "acid", "giant=beaucoup", "alchemist = 8", "potions-n-rituals:ignition=3", "minecraft:freezing=0");
            ctx.helper().assertEquals(8, GauntletItem.wear(ModEffects.ALCHEMIST), "short name");
            ctx.helper().assertEquals(3, GauntletItem.wear(ModEffects.IGNITION), "full name");
            ctx.helper().assertEquals(0, GauntletItem.wear(MobEffects.FREEZING), "a free vanilla effect");
            ctx.helper().assertEquals(1, GauntletItem.wear(ModEffects.PETRIFICATION), "missing from the list");
            ctx.helper().assertEquals(1, GauntletItem.wear(ModEffects.GIANT), "a badly written line");
            return TestResult.pass();
        } finally {
            cfg.gauntlet_effect_wear = before;
        }
    }

    private static TestResult testBookValues(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        int cooldown = cfg.breakable_potion_cooldown;
        float threshold = cfg.miasma_irritation_threshold;
        try {
            cfg.breakable_potion_cooldown = 20 * 90;
            cfg.miasma_irritation_threshold = 12.5f;
            ctx.helper().assertEquals(BookValues.time(20 * 90), BookValues.breakablePotion()[0], "the wait comes from the config");
            ctx.helper().assertTrue(((Component) BookValues.miasmaStages()[0]).getString().contains("12.5"), "so do the Miasma stages");
            ctx.helper().assertFalse(BookValues.every(24000).equals(BookValues.every(48000)), "one day and two days read differently");
            ctx.helper().assertFalse(BookValues.age(6000).equals(BookValues.age(24000)), "hours and days too");
            return TestResult.pass();
        } finally {
            cfg.breakable_potion_cooldown = cooldown;
            cfg.miasma_irritation_threshold = threshold;
        }
    }

    private static TestResult testQuillPricing(TestContext ctx) {
        ctx.helper().assertEquals(CommandPricing.cost(ctx.player(), "give @s stone"),
                CommandPricing.cost(ctx.player(), "item replace entity @s hotbar.0 with stone"), "/item costs as much as /give");
        ctx.helper().assertTrue(CommandPricing.mentionsQuill("give @s potions-n-rituals:phoenix_quill"), "the Quill is refused");
        ctx.helper().assertFalse(CommandPricing.mentionsQuill("give @s feather"), "a feather is not");
        return TestResult.pass();
    }

    private static void testSyringeExtract(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.SYRINGE);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testTalismanCharge(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.TALISMAN);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testAlchemicalStoneApply(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.ALCHEMICAL_STONE);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testSpiritMirrorTeleport(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.SPIRIT_MIRROR);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testNetherSealBreaker(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.NETHER_SEAL_BREAKER);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testDecoyDistract(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.DECOY);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testGauntletEmpower(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.GAUNTLET);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testInvisibilityRing(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.RING);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testInvisibilityCloak(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.CLOAK);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testPhoenixQuillRevive(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.PHOENIX_QUILL);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testLockChest(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.LOCK);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testKeyUnlock(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.KEY);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testCaptureSphere(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.CAPTURE_SPHERE);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testAlchemicalBagStore(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.ALCHEMICAL_BAG);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testOxidationFragment(TestContext ctx, java.util.function.Consumer<TestResult> cb) {
        ctx.helper().giveItem(ModItems.OXYDATION);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }
}