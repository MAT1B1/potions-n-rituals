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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.pig.Pig;
import net.minecraft.world.entity.item.ItemEntity;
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
        TestRegistry.register("transfusion_once_a_day", AgingTests::testTransfusionDelay);
        TestRegistry.register("transfusion_weaker_than_potion", AgingTests::testTransfusionStrength);
        TestRegistry.register("horcrux_bind_recipe", AgingTests::testBindRecipe);
        TestRegistry.register("horcrux_bind_and_sacrifice_mob", AgingTests::testMobHorcrux);
        TestRegistry.register("aging_totem_rebirth", AgingTests::testTotemRebirth);
        TestRegistry.register("horcrux_saves_life", AgingTests::testHorcruxSavesLife);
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

    /** Sur les valeurs par défaut : la config du joueur est libre. */
    private static TestResult testTransfusionStrength(TestContext ctx) {
        ModConfig cfg = new ModConfig();
        ctx.helper().assertTrue(cfg.transfusion_rejuvenation < cfg.dur_basic / 20 * cfg.rejuvenation_age_per_second, "even the basic potion gives back more");
        return TestResult.pass();
    }

    private static TestResult testTransfusionDelay(TestContext ctx) {
        ServerPlayer player = ctx.player();
        Long before = player.getAttached(ModAttachments.LAST_TRANSFUSION);
        try {
            player.removeAttached(ModAttachments.LAST_TRANSFUSION);
            ctx.helper().assertEquals(0L, AgingManager.transfusionDelay(player), "the first transfusion is free");
            long now = ctx.server().overworld().getGameTime();
            player.setAttached(ModAttachments.LAST_TRANSFUSION, now);
            ctx.helper().assertEquals((long) ModConfig.get().transfusion_cooldown, AgingManager.transfusionDelay(player), "then a full day");
            player.setAttached(ModAttachments.LAST_TRANSFUSION, now - ModConfig.get().transfusion_cooldown);
            ctx.helper().assertEquals(0L, AgingManager.transfusionDelay(player), "until the day is over");
            return TestResult.pass();
        } finally {
            if (before == null) player.removeAttached(ModAttachments.LAST_TRANSFUSION);
            else player.setAttached(ModAttachments.LAST_TRANSFUSION, before);
        }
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

    /** Le joueur des tests est en créatif : on le rend vulnérable le temps d'un coup mortel. */
    private static void lethalHit(TestContext ctx) {
        ServerPlayer player = ctx.player();
        boolean invulnerable = player.getAbilities().invulnerable;
        try {
            player.getAbilities().invulnerable = false;
            player.damageCooldownTime = 0;
            player.hurtServer(ctx.level(), ctx.level().damageSources().magic(), 1000.0F);
        } finally {
            player.getAbilities().invulnerable = invulnerable;
        }
    }

    private static TestResult testTotemRebirth(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        ItemStack offhand = player.getOffhandItem();
        return withRestoredAging(player, () -> {
            try {
                AgingManager.breakAgeless(player);
                AgingManager.setAge(player, AgingManager.lifespan());
                player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
                AgingManager.dieOfOldAge(player);

                h.assertTrue(player.isAlive(), "a totem saves from old age");
                h.assertEquals(0L, AgingManager.get(player).age(), "the player is young again");
                h.assertTrue(player.getOffhandItem().isEmpty(), "the totem is used up");
                h.assertTrue(player.hasEffect(MobEffects.REGENERATION), "the totem gives its usual effects");
                var ashes = ctx.level().getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(3.0D),
                        item -> item.getItem().is(ModItems.ALCHEMIST_ASHES));
                ashes.forEach(ItemEntity::discard);
                h.assertEquals(1, ashes.size(), "ashes are left behind");
                return TestResult.pass();
            } finally {
                player.setItemInHand(InteractionHand.OFF_HAND, offhand);
                h.clearEffects();
                player.setHealth(player.getMaxHealth());
            }
        });
    }

    private static TestResult testHorcruxSavesLife(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        ItemStack offhand = player.getOffhandItem();
        Pig pig = h.spawnLiving(EntityTypes.PIG, new Vec3(2, 0, 0));
        return withRestoredAging(player, () -> {
            try {
                h.clearEffects();
                AgingManager.makeAgeless(player);
                h.assertTrue(HorcruxManager.bindMob(player, pig), "pig can be bound");
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 2000, 0));

                player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.TOTEM_OF_UNDYING));
                lethalHit(ctx);
                h.assertTrue(player.getOffhandItem().isEmpty() && pig.isAlive(), "the totem goes first");

                player.removeAllEffects();
                player.addEffect(new MobEffectInstance(MobEffects.SPEED, 2000, 0));
                lethalHit(ctx);
                h.assertTrue(player.isAlive(), "the horcrux saves the player");
                h.assertFalse(pig.isAlive(), "the horcrux is sacrificed");
                h.assertEquals(1.0F, player.getHealth(), "left at half a heart");
                h.assertTrue(player.hasEffect(MobEffects.SPEED), "effects are kept");
                h.assertFalse(player.hasEffect(MobEffects.REGENERATION) || player.hasEffect(MobEffects.ABSORPTION), "no bonus effect");
                h.assertTrue(AgingManager.isAgeless(player), "still ageless");
                return TestResult.pass();
            } finally {
                pig.discard();
                AgingManager.breakAgeless(player);
                player.setItemInHand(InteractionHand.OFF_HAND, offhand);
                h.clearEffects();
                player.setHealth(player.getMaxHealth());
            }
        });
    }
}
