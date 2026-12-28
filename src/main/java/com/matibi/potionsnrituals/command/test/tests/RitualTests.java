package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.block.ModBlocks;
import com.google.gson.JsonParser;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntity;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.entity.RitualControllerEntity;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.ritual.RitualActions;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.ritual.RitualText;
import com.matibi.potionsnrituals.ritual.RitualTriggerManager;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.matibi.potionsnrituals.ritual.staging.Stage;
import com.matibi.potionsnrituals.ritual.staging.StageEffect;
import com.matibi.potionsnrituals.ritual.staging.StageEffects;
import com.matibi.potionsnrituals.ritual.staging.Staging;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import com.matibi.potionsnrituals.ritual.staging.Timing;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;

public final class RitualTests {

    static {
        TestRegistry.register("nether_gate_arrival_is_safe", RitualTests::testNetherArrival);
        TestRegistry.register("ritual_random_effect_pool", RitualTests::testRandomPool);
        TestRegistry.register("ritual_random_effect_refuses_water", RitualTests::testRandomEffectPotion);
        TestRegistry.register("ritual_refusal_gives_hint", RitualTests::testRefusal);
        TestRegistry.register("ritual_sheets_are_complete", RitualTests::testSheets);
        TestRegistry.register("ritual_staging_json", RitualTests::testStagingJson);
        TestRegistry.register("ritual_staging_choice", RitualTests::testStagingChoice);
        TestRegistry.registerAsync("ritual_staging_plays", RitualTests::testStagingPlays);
        //TestRegistry.registerAsync("ritual_json_loads", RitualTests::testJsonLoad);
        //TestRegistry.registerAsync("ritual_pattern_matches", RitualTests::testPatternMatch);
        //TestRegistry.registerAsync("ritual_catalyst_triggers", RitualTests::testCatalystTrigger);
        //TestRegistry.registerAsync("ritual_conditions_check", RitualTests::testConditionsCheck);
        //TestRegistry.registerAsync("ritual_result_executes", RitualTests::testResultExecute);
    }

    private static TestResult testRandomPool(TestContext ctx) {
        var pool = RitualActions.randomPool();
        ctx.helper().assertTrue(pool.size() > 20, "the pool still has plenty of effects");
        for (var effect : List.of(ModEffects.PERM_HEALTH, ModEffects.PERM_SPEED, ModEffects.PERM_STRENGTH,
                ModEffects.INFINITY, ModEffects.RESURRECTION, ModEffects.DEATH))
            ctx.helper().assertFalse(pool.stream().anyMatch(holder -> holder.equals(effect)), "never gives " + effect);
        return TestResult.pass();
    }

    /** Pose des blocs bien au-dessus du joueur le temps du test, puis rend l'air à sa place. */
    private static TestResult inTheSky(TestContext ctx, Consumer<BlockPos> body) {
        BlockPos center = ctx.player().blockPosition().above(6);
        ServerLevel level = ctx.level();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -1, -2), center.offset(2, 0, 2)))
            if (!level.isEmptyBlock(pos)) return TestResult.fail("Needs free space above the player");
        try {
            body.accept(center);
            return TestResult.pass();
        } finally {
            for (int y = 0; y >= -1; y--)
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, y, -2), center.offset(2, y, 2))) {
                    if (level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal) pedestal.clearItem();
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
                }
        }
    }

    private static void pedestal(ServerLevel level, BlockPos pos, ItemStack item) {
        level.setBlockAndUpdate(pos, ModBlocks.PEDESTAL.defaultBlockState());
        if (level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal) pedestal.setItem(item);
    }

    private static TestResult testRandomEffectPotion(TestContext ctx) {
        return inTheSky(ctx, pos -> {
            pedestal(ctx.level(), pos, PotionContents.createItemStack(Items.POTION, Potions.WATER));
            ctx.helper().assertTrue(RitualTriggerManager.findRitual(ctx.level(), pos, Ritual.Catalysts.IGNITE).isEmpty(), "water is refused");
            pedestal(ctx.level(), pos, PotionContents.createItemStack(Items.POTION, Potions.SWIFTNESS));
            var attempt = RitualTriggerManager.findRitual(ctx.level(), pos, Ritual.Catalysts.IGNITE);
            ctx.helper().assertTrue(attempt.isPresent() && attempt.get().refusal() == null, "a real potion is accepted");
        });
    }

    /** Le rituel d'Infini demande le niveau 30 : refusé avec un indice en dessous, accepté au-dessus. */
    private static TestResult testRefusal(TestContext ctx) {
        int before = ctx.player().experienceLevel;
        try {
            return inTheSky(ctx, center -> {
                ServerLevel level = ctx.level();
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 0, 1))) {
                    level.setBlockAndUpdate(pos.below(), Blocks.STONE.defaultBlockState());
                    if (!pos.equals(center)) level.setBlockAndUpdate(pos, ModBlocks.BLOOD_TRAIL.defaultBlockState());
                }
                level.setBlockAndUpdate(center.below(), Blocks.STONE.defaultBlockState());
                pedestal(level, center, new ItemStack(ModItems.WITCH_S_FINGER));

                ctx.player().setExperienceLevels(5);
                var attempt = RitualTriggerManager.findRitual(level, center, Ritual.Catalysts.IGNITE);
                ctx.helper().assertTrue(attempt.isPresent() && attempt.get().refusal() != null, "refused at level 5");
                ctx.helper().assertEquals("message.potions-n-rituals.ritual.hint.xp.low",
                        ((TranslatableContents) attempt.get().refusal().getContents()).getKey(), "the hint is about experience");

                ctx.player().setExperienceLevels(30);
                attempt = RitualTriggerManager.findRitual(level, center, Ritual.Catalysts.IGNITE);
                ctx.helper().assertTrue(attempt.isPresent() && attempt.get().refusal() == null, "accepted at level 30");
            });
        } finally {
            ctx.player().setExperienceLevels(before);
        }
    }

    /** Chaque rituel chargé a sa fiche, traduite de bout en bout. */
    private static TestResult testSheets(TestContext ctx) {
        ctx.helper().assertFalse(RitualManager.getAllRituals().isEmpty(), "rituals are loaded");
        RitualManager.getAllRituals().forEach((id, ritual) -> {
            String sheet = RitualText.sheet(ritual).getString();
            ctx.helper().assertFalse(sheet.isBlank() || sheet.contains("book.potions-n-rituals"), "sheet of " + id + ": " + sheet);
        });
        return TestResult.pass();
    }

    /** Les trois modèles se chargent, et chaque effet ressort du JSON comme il y est entré. */
    private static TestResult testStagingJson(TestContext ctx) {
        var h = ctx.helper();
        for (var id : List.of(Staging.SMALL, Staging.MEDIUM, Staging.GRAND)) {
            Staging preset = StagingManager.presets().get(id);
            h.assertNotNull(preset, id + " is loaded");
            var json = Staging.CODEC.encodeStart(JsonOps.INSTANCE, preset).getOrThrow();
            h.assertEquals(preset, Staging.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(), id + " survives JSON");
        }
        for (String name : StageEffects.names()) {
            if (name.equals("sound")) continue;
            var parsed = StageEffect.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString("{\"type\":\"" + name + "\"}"));
            h.assertTrue(parsed.isSuccess(), name + " has defaults for everything");
        }
        h.assertEquals(Timing.at(1), StageEffect.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString("{\"type\":\"beam\"}")).getOrThrow().timing(), "a beam comes at the end");
        for (String bad : List.of(
                "{\"type\":\"unknown\"}",
                "{\"type\":\"lift\",\"from\":0.8,\"to\":0.2}",
                "{\"type\":\"beam\",\"at\":1,\"from\":0.5}",
                "{\"type\":\"beam\",\"at\":3}"))
            h.assertTrue(StageEffect.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(bad)).isError(), "refused: " + bad);
        return TestResult.pass();
    }

    /** Un rituel choisit son modèle, sa couleur, ce qu'il ajoute et ce qu'il retire. */
    private static TestResult testStagingChoice(TestContext ctx) {
        var h = ctx.helper();
        Staging medium = StagingManager.presets().get(Staging.MEDIUM);
        Staging.Choice choice = Staging.Choice.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString("""
                {"preset": "medium", "color": "#FF5A1E", "remove": ["beam"], "add": [{"type": "lightning", "at": 1}]}
                """)).getOrThrow();
        h.assertEquals(Staging.MEDIUM, choice.preset(), "a short name is a preset of the mod");
        Staging staging = choice.applyTo(medium);
        h.assertEquals(0xFF5A1E, staging.color(), "the color is replaced");
        h.assertEquals(medium.focus(), staging.focus(), "the rest is kept");
        h.assertFalse(staging.effects().stream().anyMatch(StageEffects.Beam.class::isInstance), "the beam is removed");
        h.assertTrue(staging.effects().getLast() instanceof StageEffects.Lightning, "the lightning is added");
        h.assertEquals(medium.effects().size(), staging.effects().size(), "nothing else changes");
        RitualManager.getAllRituals().forEach((id, ritual) ->
                h.assertFalse(StagingManager.of(ritual).effects().isEmpty(), id + " is staged"));
        return TestResult.pass();
    }

    /** Le rituel de l'aube : flammes éteintes en route, résultat à l'heure, puis un final qui n'empêche pas de recommencer. */
    private static void testStagingPlays(TestContext ctx, Consumer<TestResult> cb) {
        ServerLevel level = ctx.level();
        BlockPos center = ctx.player().blockPosition().above(6);
        List<BlockPos> cells = Stage.cells(RitualManager.getAllRituals().get(ModUtils.id("summon_dawn")), center);
        if (cells.stream().anyMatch(cell -> !level.isEmptyBlock(cell))) {
            cb.accept(TestResult.fail("Needs free space above the player"));
            return;
        }
        for (BlockPos cell : cells)
            pedestal(level, cell, new ItemStack(cell.equals(center) ? Items.SUNFLOWER : Items.GLOWSTONE_DUST));
        BlockPos first = cells.getFirst();
        level.setBlockAndUpdate(first, level.getBlockState(first).setValue(PedestalBlock.LIT, true));
        RitualTriggerManager.tryTriggerRitual(level, first, Ritual.Catalysts.IGNITE);

        Consumer<TestResult> done = result -> {
            controllers(level, center).forEach(Entity::discard);
            for (BlockPos cell : cells) {
                if (level.getBlockEntity(cell) instanceof PedestalBlockEntity pedestal) pedestal.clearItem();
                level.setBlock(cell, Blocks.AIR.defaultBlockState(), 2);
            }
            cb.accept(result);
        };
        if (controllers(level, center).size() != 1 || !level.getBlockState(center).getValue(PedestalBlock.LIT)) {
            done.accept(TestResult.fail("The ritual did not start"));
            return;
        }
        ctx.helper().waitTicks(100, () -> {
            if (level.getBlockState(center).getValue(PedestalBlock.LIT)) {
                done.accept(TestResult.fail("The flames still hide the items"));
                return;
            }
            ctx.helper().waitTicks(104, () -> {
                var ending = controllers(level, center);
                boolean consumed = level.getBlockEntity(center) instanceof PedestalBlockEntity pedestal && pedestal.getItem().isEmpty();
                if (!consumed || ending.size() != 1 || !ending.getFirst().isAccomplished()) {
                    done.accept(TestResult.fail("The ritual should be over, with its ending playing"));
                    return;
                }
                ctx.helper().waitTicks(80, () -> done.accept(controllers(level, center).isEmpty()
                        ? TestResult.pass() : TestResult.fail("The controller stays after the ending")));
            });
        });
    }

    private static List<RitualControllerEntity> controllers(ServerLevel level, BlockPos center) {
        return level.getEntitiesOfClass(RitualControllerEntity.class, new AABB(center).inflate(2));
    }

    /** Sur douze points du Nether éloignés les uns des autres, le joueur arrive debout, à l'air libre et loin de la lave. */
    private static TestResult testNetherArrival(TestContext ctx) {
        var h = ctx.helper();
        ServerLevel nether = ctx.level().getServer().getLevel(Level.NETHER);
        h.assertNotNull(nether, "the Nether exists");
        for (int i = 0; i < 12; i++) {
            double x = (i % 4) * 300 - 450;
            double z = (i / 4) * 300 - 300;
            double y = List.of(-50, 31, 64, 200).get(i % 4);
            Vec3 pos = ModUtils.safeNetherArrival(nether, x, y, z);
            String where = " at " + pos;
            AABB body = new AABB(pos.x - 0.3, pos.y, pos.z - 0.3, pos.x + 0.3, pos.y + 1.8, pos.z + 0.3);
            h.assertTrue(nether.noCollision(body), "room to stand" + where);
            h.assertFalse(nether.noCollision(body.move(0, -0.5, 0)), "solid floor" + where);
            h.assertTrue(pos.y >= 32 && pos.y < 120, "between the lava sea and the roof" + where);
            h.assertTrue(Math.abs(pos.x - x) <= 18 && Math.abs(pos.z - z) <= 18, "close to the wanted place" + where);
            for (BlockPos near : BlockPos.betweenClosed(BlockPos.containing(pos).offset(-1, 0, -1), BlockPos.containing(pos).offset(1, 1, 1)))
                h.assertFalse(nether.getFluidState(near).is(FluidTags.LAVA), "no lava next to the player" + where);
        }
        return TestResult.pass();
    }

    private static void testJsonLoad(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testPatternMatch(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testCatalystTrigger(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testConditionsCheck(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testResultExecute(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }
}