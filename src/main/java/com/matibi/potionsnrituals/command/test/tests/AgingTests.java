package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.aging.AgeStage;
import com.matibi.potionsnrituals.aging.AgingData;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.recipe.HorcruxBindRecipe;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class AgingTests {

    static {
        TestRegistry.register("aging_mixins_apply", AgingTests::testMixinsApply);
        TestRegistry.register("aging_stage_thresholds", AgingTests::testStageThresholds);
        TestRegistry.register("aging_add_age_clamps", AgingTests::testAddAge);
        TestRegistry.register("aging_ageless_freezes", AgingTests::testAgelessFreezes);
        TestRegistry.register("aging_xp_multiplier", AgingTests::testXpMultiplier);
        TestRegistry.register("horcrux_bind_recipe", AgingTests::testBindRecipe);
        TestRegistry.register("horcrux_bind_and_sacrifice_mob", AgingTests::testMobHorcrux);
    }

    /** Exécute {@code body} puis remet l'état de vieillissement du joueur comme avant le test. */
    private static TestResult withRestoredAging(ServerPlayer player, java.util.function.Supplier<TestResult> body) {
        AgingData before = player.getAttachedOrCreate(ModAttachments.AGING);
        try {
            return body.get();
        } finally {
            player.setAttached(ModAttachments.AGING, before);
        }
    }

    /** Charger une classe cible force l'application de ses mixins : une injection invalide lèverait ici. */
    private static TestResult testMixinsApply(TestContext ctx) {
        String[] targets = {
                "net.minecraft.world.item.component.Consumable",
                "net.minecraft.world.entity.LivingEntity",
                "net.minecraft.world.inventory.ResultSlot",
                "net.minecraft.world.item.BlockItem",
                "net.minecraft.world.item.ItemStack",
                "net.minecraft.world.entity.AgeableMob",
                "net.minecraft.world.entity.monster.zombie.ZombieVillager",
                "net.minecraft.world.entity.player.Player"
        };
        for (String target : targets) {
            try {
                Class.forName(target);
            } catch (Throwable t) {
                return TestResult.fail("Mixin failed on " + target + ": " + t);
            }
        }
        return TestResult.pass();
    }

    private static TestResult testStageThresholds(TestContext ctx) {
        var h = ctx.helper();
        h.assertEquals(AgeStage.YOUTH, AgingManager.stageOf(0), "age 0 is youth");
        h.assertEquals(AgeStage.YOUTH, AgingManager.stageOf(AgingManager.youthEnd() - 1), "last youth tick");
        h.assertEquals(AgeStage.ADULT, AgingManager.stageOf(AgingManager.youthEnd()), "first adult tick");
        h.assertEquals(AgeStage.MATURE, AgingManager.stageOf(AgingManager.adultEnd()), "first mature tick");
        h.assertEquals(AgeStage.SENESCENCE, AgingManager.stageOf(AgingManager.matureEnd()), "first senescence tick");
        h.assertEquals(AgeStage.SENESCENCE, AgingManager.stageOf(AgingManager.lifespan() + 1), "beyond lifespan stays senescence");
        h.assertTrue(AgingManager.lifespan() > AgingManager.matureEnd(), "lifespan ends after senescence starts");
        return TestResult.pass();
    }

    private static TestResult testAddAge(TestContext ctx) {
        return withRestoredAging(ctx.player(), () -> {
            AgingManager.breakAgeless(ctx.player());
            AgingManager.setAge(ctx.player(), 0);
            AgingManager.addAge(ctx.player(), 100);
            ctx.helper().assertEquals(100L, AgingManager.get(ctx.player()).age(), "age +100");
            AgingManager.addAge(ctx.player(), -1000);
            ctx.helper().assertEquals(0L, AgingManager.get(ctx.player()).age(), "age never goes below 0");
            return TestResult.pass();
        });
    }

    private static TestResult testAgelessFreezes(TestContext ctx) {
        return withRestoredAging(ctx.player(), () -> {
            AgingManager.makeAgeless(ctx.player());
            ctx.helper().assertTrue(AgingManager.isAgeless(ctx.player()), "player is ageless");
            ctx.helper().assertEquals(AgingManager.youthEnd(), AgingManager.get(ctx.player()).age(), "stone resets to adulthood");

            AgingManager.addAge(ctx.player(), 5000);
            ctx.helper().assertEquals(AgingManager.youthEnd(), AgingManager.get(ctx.player()).age(), "ageless player cannot age");

            AgingManager.breakAgeless(ctx.player());
            ctx.helper().assertFalse(AgingManager.isAgeless(ctx.player()), "ageless can be broken");
            ctx.player().removeEffect(com.matibi.potionsnrituals.effect.ModEffects.AGELESS);
            return TestResult.pass();
        });
    }

    private static TestResult testXpMultiplier(TestContext ctx) {
        return withRestoredAging(ctx.player(), () -> {
            AgingManager.breakAgeless(ctx.player());
            ModConfig cfg = ModConfig.get();

            AgingManager.setAge(ctx.player(), 0);
            ctx.helper().assertEquals(cfg.aging_youth_xp_multiplier, AgingManager.xpMultiplier(ctx.player()), "youth xp");
            AgingManager.setAge(ctx.player(), AgingManager.youthEnd());
            ctx.helper().assertEquals(1.0f, AgingManager.xpMultiplier(ctx.player()), "adult xp");
            AgingManager.setAge(ctx.player(), AgingManager.matureEnd());
            ctx.helper().assertEquals(cfg.aging_senescence_xp_multiplier, AgingManager.xpMultiplier(ctx.player()), "senescence xp");
            return TestResult.pass();
        });
    }

    private static TestResult testBindRecipe(TestContext ctx) {
        var h = ctx.helper();
        HorcruxBindRecipe recipe = new HorcruxBindRecipe();
        ItemStack nail = new ItemStack(ModItems.ALCHEMICAL_NAIL);
        ItemStack stick = new ItemStack(Items.STICK);

        CraftingInput valid = CraftingInput.of(2, 1, List.of(nail, stick));
        h.assertTrue(recipe.matches(valid, ctx.level()), "nail + item matches");
        h.assertFalse(recipe.matches(CraftingInput.of(2, 1, List.of(stick, new ItemStack(Items.DIRT))), ctx.level()),
                "no nail, no match");
        h.assertFalse(recipe.matches(CraftingInput.of(1, 1, List.of(nail)), ctx.level()), "nail alone does not match");

        ItemStack result = recipe.assemble(valid);
        h.assertTrue(result.is(Items.STICK), "result keeps the bound item");
        h.assertNotNull(result.get(ModDataComponents.HORCRUX_ID), "result carries a horcrux id");
        h.assertFalse(recipe.matches(CraftingInput.of(2, 1, List.of(nail, result)), ctx.level()),
                "an item cannot be bound twice");
        return TestResult.pass();
    }

    private static TestResult testMobHorcrux(TestContext ctx) {
        var h = ctx.helper();
        Pig pig = h.spawnLiving(EntityTypes.PIG, new Vec3(2, 0, 0));
        h.assertNotNull(pig, "pig spawned");

        h.assertTrue(HorcruxManager.bindMob(ctx.player(), pig), "pig can be bound");
        h.assertFalse(HorcruxManager.bindMob(ctx.player(), pig), "pig cannot be bound twice");

        h.assertTrue(HorcruxManager.sacrificeFor(ctx.player()), "a horcrux is sacrificed");
        h.assertTrue(pig.isDeadOrDying() || pig.isRemoved(), "the sacrificed pig dies");
        h.assertFalse(HorcruxManager.sacrificeFor(ctx.player()), "no horcrux left to sacrifice");
        return TestResult.pass();
    }
}
