package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.block.custom.MiasmaticResidueBlock;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.miasma.MiasmaStage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

public final class MiasmaTests {

    static {
        TestRegistry.register("miasma_mixins_apply", MiasmaTests::testMixinsApply);
        TestRegistry.register("miasma_stage_thresholds", MiasmaTests::testStageThresholds);
        TestRegistry.register("miasma_potion_gain", MiasmaTests::testPotionGain);
        TestRegistry.register("miasma_drinking", MiasmaTests::testDrinking);
        TestRegistry.register("miasma_penalties_stack", MiasmaTests::testPenalties);
        TestRegistry.register("miasma_purification", MiasmaTests::testPurification);
        TestRegistry.register("miasma_exposure_and_decay", MiasmaTests::testExposure);
        TestRegistry.register("miasma_break_deposit", MiasmaTests::testBreak);
        TestRegistry.register("miasma_cloud_radius", MiasmaTests::testCloudRadius);
        TestRegistry.register("miasma_collect_deposit", MiasmaTests::testCollect);
        TestRegistry.register("miasma_layers", MiasmaTests::testLayers);
        TestRegistry.register("miasma_spawn_and_wither", MiasmaTests::testSpawnAndWither);
    }

    /** Le Miasme ignore les joueurs en créatif : le test se joue en survie, puis tout est remis comme avant. */
    private static TestResult inSurvival(TestContext ctx, Supplier<TestResult> body) {
        ServerPlayer player = ctx.player();
        GameType mode = player.gameMode();
        float before = MiasmaManager.get(player);
        ItemStack held = player.getMainHandItem();
        try {
            player.setGameMode(GameType.SURVIVAL);
            ctx.helper().clearEffects();
            MiasmaManager.set(player, 0.0f);
            return body.get();
        } finally {
            ctx.helper().clearEffects();
            player.setItemInHand(InteractionHand.MAIN_HAND, held);
            MiasmaManager.set(player, before);
            player.setGameMode(mode);
            player.setHealth(player.getMaxHealth());
        }
    }

    /** Pose une plateforme d'herbe vide de 5x5 loin au-dessus du joueur, puis restaure les blocs. */
    private static TestResult onPlatform(TestContext ctx, java.util.function.Function<BlockPos, TestResult> body) {
        BlockPos center = ctx.player().blockPosition().above(20);
        Map<BlockPos, BlockState> saved = new HashMap<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-3, -4, -3), center.offset(3, 3, 3))) {
            saved.put(pos.immutable(), ctx.level().getBlockState(pos));
            boolean floor = pos.getY() == center.getY() - 1;
            ctx.level().setBlock(pos, floor ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        try {
            return body.apply(center);
        } finally {
            saved.forEach((pos, state) -> ctx.level().setBlock(pos, state, Block.UPDATE_CLIENTS));
        }
    }

    private static void placeDeposit(TestContext ctx, BlockPos pos) {
        ctx.level().setBlockAndUpdate(pos, ModBlocks.MIASMATIC_RESIDUE.defaultBlockState());
        ctx.helper().assertTrue(ctx.level().getBlockState(pos).is(ModBlocks.MIASMATIC_RESIDUE), "deposit placed");
    }

    private static PotionContents potion(Holder<MobEffect> effect, int duration, int amplifier) {
        return new PotionContents(Optional.empty(), Optional.empty(),
                List.of(new MobEffectInstance(effect, duration, amplifier)), Optional.empty());
    }

    private static void assertMiasma(TestContext ctx, float expected, String message) {
        float actual = MiasmaManager.get(ctx.player());
        ctx.helper().assertTrue(Math.abs(expected - actual) < 0.01f, message + " (expected: " + expected + ", actual: " + actual + ")");
    }

    private static void assertMiasmaBetween(TestContext ctx, float min, float max, String message) {
        float actual = MiasmaManager.get(ctx.player());
        ctx.helper().assertTrue(actual >= min && actual <= max, message + " (actual: " + actual + ")");
    }

    private static TestResult testMixinsApply(TestContext ctx) {
        for (String target : List.of("net.minecraft.world.level.block.entity.BrewingStandBlockEntity",
                "net.minecraft.world.food.FoodData", "net.minecraft.world.entity.AreaEffectCloud",
                "net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion")) {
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
        ModConfig cfg = ModConfig.get();
        h.assertEquals(MiasmaStage.HEALTHY, MiasmaStage.of(0), "0% is healthy");
        h.assertEquals(MiasmaStage.HEALTHY, MiasmaStage.of(cfg.miasma_irritation_threshold - 0.1f), "just below irritation");
        h.assertEquals(MiasmaStage.IRRITATION, MiasmaStage.of(cfg.miasma_irritation_threshold), "irritation");
        h.assertEquals(MiasmaStage.INTOXICATION, MiasmaStage.of(cfg.miasma_intoxication_threshold), "intoxication");
        h.assertEquals(MiasmaStage.POISONING, MiasmaStage.of(cfg.miasma_poisoning_threshold), "poisoning");
        h.assertEquals(MiasmaStage.OVERDOSE, MiasmaStage.of(MiasmaManager.MAX), "100% is an overdose");
        return TestResult.pass();
    }

    private static TestResult testPotionGain(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        return inSurvival(ctx, () -> {
            MiasmaManager.onPotionDrunk(ctx.player(), potion(MobEffects.SPEED, 3600, 0), 1.0f);
            assertMiasma(ctx, 3600 * cfg.miasma_potion_per_tick, "3 min potion");

            MiasmaManager.set(ctx.player(), 0.0f);
            MiasmaManager.onPotionDrunk(ctx.player(), potion(MobEffects.SPEED, 1800, 1), 1.0f);
            assertMiasma(ctx, 1800 * cfg.miasma_potion_per_tick + cfg.miasma_potion_per_level, "level II potion");

            MiasmaManager.set(ctx.player(), 0.0f);
            MiasmaManager.onPotionDrunk(ctx.player(), potion(ModEffects.PERM_HEALTH, 1, 0), 1.0f);
            assertMiasmaBetween(ctx, cfg.miasma_elixir_min, cfg.miasma_elixir_max, "permanent elixir");

            ctx.player().setGameMode(GameType.CREATIVE);
            MiasmaManager.set(ctx.player(), 0.0f);
            MiasmaManager.onPotionDrunk(ctx.player(), potion(MobEffects.SPEED, 3600, 0), 1.0f);
            assertMiasma(ctx, 0.0f, "creative players are immune");
            return TestResult.pass();
        });
    }

    /** Passe par le vrai code de consommation, donc par le mixin. */
    private static TestResult testDrinking(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        return inSurvival(ctx, () -> {
            ItemStack bottle = new ItemStack(Items.POTION);
            bottle.set(DataComponents.POTION_CONTENTS, potion(MobEffects.SPEED, 3600, 0));
            bottle.finishUsingItem(ctx.level(), ctx.player());
            assertMiasma(ctx, 3600 * cfg.miasma_potion_per_tick, "drinking a potion");

            MiasmaManager.set(ctx.player(), 60.0f);
            new ItemStack(Items.MILK_BUCKET).finishUsingItem(ctx.level(), ctx.player());
            assertMiasma(ctx, 60.0f - cfg.miasma_milk_reduction, "drinking milk");
            return TestResult.pass();
        });
    }

    private static TestResult testPenalties(TestContext ctx) {
        var h = ctx.helper();
        ServerPlayer player = ctx.player();
        return inSurvival(ctx, () -> {
            h.giveEffect(MobEffects.SPEED, 2000);
            MiasmaManager.set(player, 80.0f);
            MiasmaManager.update(player);
            for (Holder<MobEffect> effect : List.of(MobEffects.HUNGER, MobEffects.SLOWNESS,
                    MobEffects.MINING_FATIGUE, ModEffects.PARANOIA, ModEffects.CLUMSINESS, ModEffects.ASTHMA))
                h.assertTrue(player.hasEffect(effect), "80% imposes " + effect.getRegisteredName());
            h.assertFalse(player.hasEffect(MobEffects.POISON), "no poison before overdose");
            h.assertTrue(player.hasEffect(MobEffects.SPEED), "benefits kept before overdose");
            h.assertEquals(ModConfig.get().miasma_regen_multiplier, MiasmaManager.naturalRegenMultiplier(player), "slower regeneration");

            MiasmaManager.set(player, 100.0f);
            MiasmaManager.update(player);
            h.assertTrue(player.hasEffect(MobEffects.POISON) && player.hasEffect(MobEffects.NAUSEA), "overdose effects");
            h.assertFalse(player.hasEffect(MobEffects.SPEED), "overdose removes benefits");

            h.giveEffect(MobEffects.POISON, 2000);
            MiasmaManager.set(player, 0.0f);
            MiasmaManager.update(player);
            h.assertFalse(player.hasEffect(MobEffects.HUNGER) || player.hasEffect(MobEffects.SLOWNESS), "penalties stop once healthy");
            h.assertTrue(player.hasEffect(MobEffects.POISON), "a poison from elsewhere is kept");
            return TestResult.pass();
        });
    }

    private static TestResult testPurification(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        ServerPlayer player = ctx.player();
        return inSurvival(ctx, () -> {
            MiasmaManager.set(player, cfg.miasma_purification_threshold);
            ctx.helper().giveEffect(ModEffects.PURIFICATION, 200);
            assertMiasma(ctx, cfg.miasma_purification_threshold, "no cleaning at the threshold");

            MiasmaManager.set(player, 90.0f);
            ctx.helper().giveEffect(ModEffects.PURIFICATION, 400);
            assertMiasma(ctx, 90.0f - cfg.miasma_purification_reduction, "one dose cleans once");
            MiasmaManager.update(player);
            ctx.helper().assertFalse(player.hasEffect(MobEffects.HUNGER), "no penalty while purified");
            return TestResult.pass();
        });
    }

    private static TestResult testExposure(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        ServerPlayer player = ctx.player();
        Vec3 origin = player.position();
        return onPlatform(ctx, center -> inSurvival(ctx, () -> {
            try {
                ctx.helper().setPlayerPos(center);
                MiasmaManager.set(player, 10.0f);
                MiasmaManager.update(player);
                assertMiasma(ctx, 10.0f - cfg.miasma_decay_amount * 20 / cfg.miasma_decay_interval, "decay in a clean area");

                placeDeposit(ctx, center.east());
                MiasmaManager.set(player, 10.0f);
                MiasmaManager.update(player);
                assertMiasma(ctx, 10.0f + cfg.miasma_exposure_per_second, "exposure next to a deposit");
                return TestResult.pass();
            } finally {
                ctx.helper().setPlayerPos(origin);
            }
        }));
    }

    private static TestResult testBreak(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        ServerPlayer player = ctx.player();
        return onPlatform(ctx, center -> inSurvival(ctx, () -> {
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            placeDeposit(ctx, center);
            player.gameMode.destroyBlock(center);
            assertMiasmaBetween(ctx, cfg.miasma_burst_min, cfg.miasma_burst_max, "breaking a deposit");

            MiasmaManager.set(player, 0.0f);
            placeDeposit(ctx, center);
            player.gameMode.destroyBlock(center.below());
            ctx.helper().assertFalse(ctx.level().getBlockState(center).is(ModBlocks.MIASMATIC_RESIDUE), "deposit falls with its support");
            assertMiasmaBetween(ctx, cfg.miasma_burst_min, cfg.miasma_burst_max, "breaking the block below");
            return TestResult.pass();
        }));
    }

    private static TestResult testCloudRadius(TestContext ctx) {
        ServerPlayer player = ctx.player();
        int radius = (int) Math.ceil(ModConfig.get().miasma_burst_radius);
        Vec3 origin = player.position();
        BlockPos feet = player.blockPosition();
        try {
            ctx.helper().setPlayerPos(feet);
            ctx.helper().assertTrue(MiasmaManager.isInCloud(player, feet.east(radius - 1)), "inside the cloud");
            ctx.helper().assertFalse(MiasmaManager.isInCloud(player, feet.east(radius + 1)), "outside the cloud");
            return TestResult.pass();
        } finally {
            ctx.helper().setPlayerPos(origin);
        }
    }

    /** Clic droit sur le dessus du bloc avec l'objet en main. */
    private static void useMainHand(TestContext ctx, BlockPos pos) {
        ServerPlayer player = ctx.player();
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        player.gameMode.useItemOn(player, ctx.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
    }

    private static TestResult testCollect(TestContext ctx) {
        var h = ctx.helper();
        ServerPlayer player = ctx.player();
        return onPlatform(ctx, center -> inSurvival(ctx, () -> {
            placeDeposit(ctx, center);
            ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
            player.setItemInHand(InteractionHand.MAIN_HAND, bottle);
            useMainHand(ctx, center);
            h.assertEquals(1, layers(ctx, center), "a bottle does nothing");

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            useMainHand(ctx, center);

            h.assertTrue(ctx.level().getBlockState(center).isAir(), "deposit removed");
            h.assertTrue(player.getMainHandItem().is(ModItems.MIASMATIC_BUCKET), "bucket filled");
            assertMiasma(ctx, 0.0f, "collecting is safe");

            useMainHand(ctx, center.below());
            h.assertEquals(1, layers(ctx, center), "bucket emptied on the ground");
            h.assertTrue(player.getMainHandItem().is(Items.BUCKET), "the empty bucket is given back");

            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MIASMATIC_BUCKET));
            useMainHand(ctx, center);
            h.assertEquals(2, layers(ctx, center), "bucket emptied on a deposit adds a layer");

            ctx.level().setBlockAndUpdate(center, ctx.level().getBlockState(center).setValue(MiasmaticResidueBlock.LAYERS, MiasmaticResidueBlock.maxLayers()));
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.MIASMATIC_BUCKET));
            useMainHand(ctx, center);
            h.assertEquals(MiasmaticResidueBlock.maxLayers(), layers(ctx, center), "no layer above the maximum");
            h.assertTrue(player.getMainHandItem().is(ModItems.MIASMATIC_BUCKET), "the bucket stays full");
            assertMiasma(ctx, 0.0f, "placing is safe");
            return TestResult.pass();
        }));
    }

    private static int layers(TestContext ctx, BlockPos pos) {
        BlockState state = ctx.level().getBlockState(pos);
        return state.is(ModBlocks.MIASMATIC_RESIDUE) ? state.getValue(MiasmaticResidueBlock.LAYERS) : 0;
    }

    private static TestResult testLayers(TestContext ctx) {
        var h = ctx.helper();
        ModConfig cfg = ModConfig.get();
        ServerPlayer player = ctx.player();
        int savedMax = cfg.miasma_deposit_max_layers;
        return onPlatform(ctx, center -> inSurvival(ctx, () -> {
            try {
                // Une seule place au sol à côté de la source : les dépôts doivent s'y empiler.
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-3, -1, -3), center.offset(3, -1, 3)))
                    if (!pos.equals(center.below())) ctx.level().setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
                BlockPos source = center.east();

                cfg.miasma_deposit_max_layers = 3;
                for (int i = 1; i <= 3; i++) {
                    h.assertEquals(center, MiasmaManager.spawnDeposit(ctx.level(), source), "layer " + i + " lands on the deposit");
                    h.assertEquals(i, layers(ctx, center), "layers after " + i + " spawns");
                }
                h.assertTrue(MiasmaManager.spawnDeposit(ctx.level(), source) == null, "no layer above the maximum");
                h.assertEquals(3, layers(ctx, center), "still at the maximum");

                BlockState one = ModBlocks.MIASMATIC_RESIDUE.defaultBlockState();
                BlockState eight = one.setValue(MiasmaticResidueBlock.LAYERS, 8);
                h.assertTrue(one.getShape(ctx.level(), center).max(Direction.Axis.Y) == 1.0 / 16.0, "first layer as thin as a carpet");
                h.assertTrue(one.getCollisionShape(ctx.level(), center).isEmpty(), "first layer does not block");
                h.assertTrue(eight.getShape(ctx.level(), center).max(Direction.Axis.Y) == 15.0 / 16.0, "height of 8 layers");

                for (int left = 2; left >= 0; left--) {
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
                    useMainHand(ctx, center);
                    h.assertEquals(left, layers(ctx, center), "one bucket takes one layer");
                }
                assertMiasma(ctx, 0.0f, "collecting layers is safe");
                return TestResult.pass();
            } finally {
                cfg.miasma_deposit_max_layers = savedMax;
            }
        }));
    }

    private static TestResult testSpawnAndWither(TestContext ctx) {
        var h = ctx.helper();
        return onPlatform(ctx, center -> {
            // Alambic posé sur une table : le dépôt doit retomber au sol.
            BlockPos deposit = MiasmaManager.spawnDeposit(ctx.level(), center.above());
            h.assertNotNull(deposit, "a deposit appears");
            h.assertEquals(center.getY(), deposit.getY(), "it lies on the ground");
            ctx.level().removeBlock(deposit, false);

            ModConfig cfg = ModConfig.get();
            float roseChance = cfg.miasma_wither_rose_chance;
            try {
                cfg.miasma_wither_rose_chance = 0.0f;
                ctx.level().setBlockAndUpdate(center.north(), Blocks.POPPY.defaultBlockState());
                placeDeposit(ctx, center);
                witherAll(ctx, center);
                h.assertTrue(ctx.level().getBlockState(center.north()).isAir(), "the flower is destroyed");
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, -1, -1), center.offset(1, -1, 1)))
                    h.assertTrue(ctx.level().getBlockState(pos).is(Blocks.COARSE_DIRT), "grass turned barren");

                cfg.miasma_wither_rose_chance = 1.0f;
                ctx.level().setBlockAndUpdate(center.north(), Blocks.POPPY.defaultBlockState());
                witherAll(ctx, center);
                h.assertTrue(ctx.level().getBlockState(center.north()).is(Blocks.WITHER_ROSE), "the flower becomes a wither rose and stays");
            } finally {
                cfg.miasma_wither_rose_chance = roseChance;
            }
            return TestResult.pass();
        });
    }

    /** 9 blocs d'herbe et une fleur au plus : dix flétrissements suffisent. */
    private static void witherAll(TestContext ctx, BlockPos deposit) {
        for (int i = 0; i < 10; i++)
            ctx.level().getBlockState(deposit).tick(ctx.level(), deposit, ctx.level().getRandom());
    }
}
