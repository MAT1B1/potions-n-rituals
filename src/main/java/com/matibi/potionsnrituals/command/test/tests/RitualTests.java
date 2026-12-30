package com.matibi.potionsnrituals.command.test.tests;

import java.util.function.BooleanSupplier;
import net.minecraft.world.level.portal.PortalShape;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.google.gson.JsonParser;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntity;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.entity.ModEntities;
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
import com.matibi.potionsnrituals.ritual.staging.StageFlames;
import com.matibi.potionsnrituals.ritual.staging.Staging;
import com.matibi.potionsnrituals.ritual.staging.StagingManager;
import com.matibi.potionsnrituals.ritual.staging.Timing;
import com.matibi.potionsnrituals.ritual.trial.Trial;
import com.matibi.potionsnrituals.ritual.trial.TrialScene;
import com.matibi.potionsnrituals.ritual.trial.Trials;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.illager.Vindicator;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class RitualTests {

    static {
        TestRegistry.register("nether_portals_follow_the_config", RitualTests::testNetherPortals);
        TestRegistry.register("nether_gate_arrival_is_safe", RitualTests::testNetherArrival);
        TestRegistry.register("ritual_random_effect_pool", RitualTests::testRandomPool);
        TestRegistry.register("ritual_random_effect_refuses_water", RitualTests::testRandomEffectPotion);
        TestRegistry.register("ritual_refusal_gives_hint", RitualTests::testRefusal);
        TestRegistry.register("ritual_sheets_are_complete", RitualTests::testSheets);
        TestRegistry.register("ritual_staging_json", RitualTests::testStagingJson);
        TestRegistry.register("ritual_staging_choice", RitualTests::testStagingChoice);
        TestRegistry.register("ritual_trials_json", RitualTests::testTrialsJson);
        TestRegistry.register("ritual_trial_stay", RitualTests::testTrialStay);
        TestRegistry.register("ritual_trial_rekindle", RitualTests::testTrialRekindle);
        TestRegistry.register("ritual_trial_defend", RitualTests::testTrialDefend);
        TestRegistry.register("ritual_locks_pedestals", RitualTests::testPedestalLock);
        TestRegistry.register("pedestal_cloth_takes_dye", RitualTests::testPedestalDye);
        TestRegistry.register("ritual_night_takes_any_bed", RitualTests::testNightBeds);
        TestRegistry.register("ritual_staging_flames", RitualTests::testStagingFlames);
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

    private static ItemStack craft(ServerLevel level, int width, int height, ItemStack... items) {
        CraftingInput grid = CraftingInput.of(width, height, List.of(items));
        return level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level)
                .map(recipe -> recipe.value().assemble(grid)).orElse(ItemStack.EMPTY);
    }

    /** La couleur vient du tapis ou de l'établi et suit l'objet ; sur le bloc posé, une teinture est une offrande. */
    private static TestResult testPedestalDye(TestContext ctx) {
        var h = ctx.helper();
        ServerPlayer player = ctx.player();
        ItemStack held = player.getMainHandItem().copy();
        try {
            return inTheSky(ctx, center -> {
                ServerLevel level = ctx.level();
                for (DyeColor dye : DyeColor.values()) {
                    ItemStack made = craft(level, 1, 3, new ItemStack(Items.CARPET.pick(dye)),
                            new ItemStack(Items.STONE_SLAB), new ItemStack(Items.END_STONE_BRICK_WALL));
                    h.assertTrue(made.is(ModBlocks.PEDESTAL.asItem()), dye + " carpet makes a pedestal");
                    h.assertEquals(dye == DyeColor.RED ? null : DyedItemColor.applyDyes((DyedItemColor) null, List.of(dye)),
                            made.get(DataComponents.DYED_COLOR), dye + " carpet gives its colour");
                }
                ItemStack blue = craft(level, 2, 1, new ItemStack(ModBlocks.PEDESTAL), new ItemStack(Items.DYE.blue()));
                var color = blue.get(DataComponents.DYED_COLOR);
                h.assertTrue(color != null, "a dye recolours it in the crafting table");

                pedestal(level, center, ItemStack.EMPTY);
                PedestalBlockEntity pedestal = (PedestalBlockEntity) level.getBlockEntity(center);
                pedestal.applyComponentsFromItemStack(blue);
                List<ItemStack> drops = Block.getDrops(level.getBlockState(center), level, center, pedestal, player, ItemStack.EMPTY);
                h.assertEquals(1, drops.size(), "it drops itself");
                h.assertEquals(color, drops.getFirst().get(DataComponents.DYED_COLOR), "the drop keeps its colour");

                ItemStack lime = new ItemStack(Items.DYE.lime());
                player.setItemInHand(InteractionHand.MAIN_HAND, lime);
                level.getBlockState(center).useItemOn(lime, level, player, InteractionHand.MAIN_HAND,
                        new BlockHitResult(Vec3.atCenterOf(center), Direction.UP, center, false));
                h.assertEquals(color, pedestal.getColor(), "a dye leaves the placed cloth alone");
                h.assertTrue(pedestal.getItem().is(Items.DYE.lime()), "it is an offering");
            });
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, held);
        }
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

    /** Autour du cercle, les flammes bleuissent, s'éteignent, se rallument, et gardent leur état final si le rituel aboutit. */
    private static TestResult testStagingFlames(TestContext ctx) {
        return inTheSky(ctx, center -> {
            var h = ctx.helper();
            ServerLevel level = ctx.level();
            Ritual night = RitualManager.getAllRituals().get(ModUtils.id("summon_night"));
            List<BlockPos> spots = List.of(center, center.east(), center.west(), center.south(), center.north());
            List<BlockState> real = List.of(Blocks.TORCH.defaultBlockState(), Blocks.LANTERN.defaultBlockState(), Blocks.SOUL_LANTERN.defaultBlockState(),
                    Blocks.COPPER_LANTERN.weathering().exposed().defaultBlockState(), ModBlocks.UNLIT_LANTERN.defaultBlockState());
            for (int i = 0; i < spots.size(); i++) {
                level.setBlockAndUpdate(spots.get(i).below(), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(spots.get(i), real.get(i));
            }
            Supplier<List<Block>> seen = () -> spots.stream().map(pos -> level.getBlockState(pos).getBlock()).toList();
            Block copper = real.get(3).getBlock();
            List<Block> out = List.of(ModBlocks.UNLIT_TORCH, ModBlocks.UNLIT_LANTERN, ModBlocks.UNLIT_LANTERN, ModBlocks.UNLIT_COPPER_LANTERN.weathering().exposed(), ModBlocks.UNLIT_LANTERN);

            Stage stage = new Stage(level, night, center, 100, 0);
            for (int tick = 1; tick <= 30; tick++) stage.advance(tick);
            h.assertEquals(List.of(Blocks.SOUL_TORCH, Blocks.SOUL_LANTERN, Blocks.SOUL_LANTERN, copper, ModBlocks.UNLIT_LANTERN), seen.get(), "blue, except copper and what does not burn");
            stage.advance(96);
            h.assertEquals(out, seen.get(), "all out before the end, even after a jump in time");
            for (int tick = 97; tick <= 114; tick++) stage.advance(tick);
            h.assertEquals(List.of(Blocks.TORCH, Blocks.LANTERN, Blocks.SOUL_LANTERN, copper, Blocks.LANTERN), seen.get(), "lit again, each with its own flame");
            List<BlockState> settled = new ArrayList<>(real.subList(0, 4));
            settled.add(Blocks.LANTERN.defaultBlockState());
            stage.end(true);
            h.assertEquals(settled, spots.stream().map(level::getBlockState).toList(), "a success keeps the last state");

            // Le serveur arrive au même état depuis les vrais blocs, y compris quand un rituel finit au bleu ou dans le noir.
            double radius = Stage.radius(Stage.cells(night, center), center);
            level.setBlockAndUpdate(spots.getLast(), real.getLast());
            StageFlames.settle(level, stage.staging, center, radius);
            h.assertEquals(settled, spots.stream().map(level::getBlockState).toList(), "the server agrees");
            StageFlames.settle(level, new Staging(0, 3, List.of(new StageEffects.ChangeFlame(Timing.at(1), Optional.empty(), true))), center, radius);
            h.assertEquals(List.of(Blocks.SOUL_TORCH, Blocks.SOUL_LANTERN, Blocks.SOUL_LANTERN, copper, Blocks.SOUL_LANTERN), seen.get(), "blue stays blue");
            Staging dark = new Staging(0, 3, List.of(new StageEffects.Douse(Timing.at(1), Optional.empty())));
            StageFlames.settle(level, dark, center, radius);
            h.assertEquals(out, seen.get(), "out stays out");

            // La portée vient de la config, sauf si la mise en scène en demande une.
            ModConfig config = ModConfig.get();
            int reach = config.ritual_flame_reach, below = config.ritual_flame_below;
            BlockPos aside = center.offset(2, 0, 0), under = center.offset(2, -1, 2);
            try {
                config.ritual_flame_reach = 1;
                config.ritual_flame_below = 0;
                level.setBlockAndUpdate(aside, Blocks.LANTERN.defaultBlockState());
                level.setBlockAndUpdate(under, Blocks.LANTERN.defaultBlockState());
                StageFlames.settle(level, dark, center, 0.5);
                h.assertTrue(level.getBlockState(aside).is(Blocks.LANTERN), "too far");
                StageFlames.settle(level, new Staging(0, 3, List.of(new StageEffects.Douse(Timing.at(1), Optional.of(3F)))), center, 0.5);
                h.assertTrue(level.getBlockState(aside).is(ModBlocks.UNLIT_LANTERN), "the staging asks for more");
                h.assertTrue(level.getBlockState(under).is(Blocks.LANTERN), "too low");
                config.ritual_flame_reach = 8;
                config.ritual_flame_below = 1;
                StageFlames.settle(level, dark, center, 0.5);
                h.assertTrue(level.getBlockState(under).is(ModBlocks.UNLIT_LANTERN), "within reach again");
            } finally {
                config.ritual_flame_reach = reach;
                config.ritual_flame_below = below;
            }
            for (int i = 0; i < spots.size(); i++) level.setBlockAndUpdate(spots.get(i), real.get(i));

            // Un rituel interrompu à côté d'un autre : les vrais blocs reviennent, sauf celui qu'on a remplacé.
            Stage first = new Stage(level, night, center, 100, 0), second = new Stage(level, night, center, 100, 0);
            first.advance(30);
            second.advance(30);
            second.advance(96);
            h.assertEquals(out, seen.get(), "the second one puts out the flames of the first");
            level.setBlockAndUpdate(center, Blocks.GLASS.defaultBlockState());
            first.end(false);
            second.end(false);
            h.assertEquals(Blocks.GLASS, level.getBlockState(center).getBlock(), "a replaced block stays");
            h.assertEquals(real.subList(1, 5), spots.subList(1, 5).stream().map(level::getBlockState).toList(), "the others are back");
        });
    }

    /** Le rituel de la nuit : flammes éteintes en route, résultat à l'heure, puis un final qui n'empêche pas de recommencer. */
    private static void testStagingPlays(TestContext ctx, Consumer<TestResult> cb) {
        ServerLevel level = ctx.level();
        BlockPos center = ctx.player().blockPosition().above(6);
        List<BlockPos> cells = Stage.cells(RitualManager.getAllRituals().get(ModUtils.id("summon_night")), center);
        if (cells.stream().anyMatch(cell -> !level.isEmptyBlock(cell))) {
            cb.accept(TestResult.fail("Needs free space above the player"));
            return;
        }
        for (BlockPos cell : cells)
            pedestal(level, cell, new ItemStack(cell.equals(center) ? Items.BED.red() : Items.INK_SAC));
        BlockPos lantern = center.offset(1, 0, 1);
        level.setBlock(lantern, ModBlocks.UNLIT_LANTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
        BlockPos first = cells.getFirst();
        level.setBlockAndUpdate(first, level.getBlockState(first).setValue(PedestalBlock.LIT, true));
        RitualTriggerManager.tryTriggerRitual(level, first, Ritual.Catalysts.IGNITE);

        Consumer<TestResult> done = result -> {
            controllers(level, center).forEach(Entity::discard);
            for (BlockPos cell : cells) {
                if (level.getBlockEntity(cell) instanceof PedestalBlockEntity pedestal) pedestal.clearItem();
                level.setBlock(cell, Blocks.AIR.defaultBlockState(), 2);
            }
            level.setBlock(lantern, Blocks.AIR.defaultBlockState(), 2);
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
                ctx.helper().waitTicks(80, () -> {
                    if (!controllers(level, center).isEmpty()) done.accept(TestResult.fail("The controller stays after the ending"));
                    else done.accept(level.getBlockState(lantern).is(Blocks.LANTERN)
                            ? TestResult.pass() : TestResult.fail("The lantern should stay lit"));
                });
            });
        });
    }

    /** Pendant un rituel, ni échange ni reprise d'objet ; le briquet marche toujours. Ensuite tout redevient libre. */
    private static TestResult testPedestalLock(TestContext ctx) {
        var h = ctx.helper();
        ServerPlayer player = ctx.player();
        ItemStack held = player.getMainHandItem().copy();
        try {
            return inTheSky(ctx, center -> {
                ServerLevel level = ctx.level();
                pedestal(level, center, new ItemStack(ModItems.WITCH_S_FINGER));
                var pedestal = (PedestalBlockEntity) level.getBlockEntity(center);
                var controller = new RitualControllerEntity(ModEntities.RITUAL_CONTROLLER, level);
                controller.setPos(Vec3.atCenterOf(center));
                controller.startRitual(ModUtils.id("potion_infinity_ritual"), 300, center);
                level.addFreshEntity(controller);
                level.setBlockAndUpdate(center, level.getBlockState(center).setValue(PedestalBlock.LIT, false));

                for (ItemStack stack : List.of(new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.STONE), ItemStack.EMPTY)) {
                    use(player, center, stack);
                    h.assertTrue(pedestal.getItem().is(ModItems.WITCH_S_FINGER), "the item stays, whatever is in hand: " + stack);
                }
                h.assertTrue(level.isEmptyBlock(center.above()), "no block placed on top");
                use(player, center, new ItemStack(Items.FLINT_AND_STEEL));
                h.assertTrue(level.getBlockState(center).getValue(PedestalBlock.LIT), "it can still be lit");
                h.assertFalse(RitualControllerEntity.isInUse(level, center.offset(5, 0, 0)), "a pedestal outside the pattern is free");

                controller.discard();
                use(player, center, new ItemStack(Items.DIAMOND_SWORD));
                h.assertTrue(pedestal.getItem().is(Items.DIAMOND_SWORD), "free again after the ritual");
            });
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, held);
        }
    }

    private static void use(ServerPlayer player, BlockPos pos, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack.copy());
        player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static TestResult testNightBeds(TestContext ctx) {
        var bed = RitualManager.getAllRituals().get(ModUtils.id("summon_night")).keys().get("B");
        Items.BED.forEach(item -> ctx.helper().assertTrue(bed.test(new ItemStack(item)), item + " is accepted"));
        ctx.helper().assertFalse(bed.test(new ItemStack(Items.INK_SAC)), "not everything is a bed");
        return TestResult.pass();
    }

    /** Les épreuves ressortent du JSON comme elles y sont entrées, et les bons rituels en ont. */
    private static TestResult testTrialsJson(TestContext ctx) {
        var h = ctx.helper();
        Map<String, List<String>> expected = Map.of(
                "phoenix_quill_ritual", List.of("stay", "defend"),
                "potion_perm_strength_ritual", List.of("defend"),
                "potion_infinity_ritual", List.of("rekindle"),
                "philosophers_stone_ritual", List.of("stay", "rekindle"));
        RitualManager.getAllRituals().forEach((id, ritual) -> {
            h.assertEquals(expected.getOrDefault(id.getPath(), List.of()),
                    ritual.trials().stream().map(trial -> trial.type().name()).toList(), "trials of " + id);
            for (Trial trial : ritual.trials()) {
                var json = Trial.CODEC.encodeStart(JsonOps.INSTANCE, trial).getOrThrow();
                h.assertEquals(trial, Trial.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(), id + " survives JSON");
            }
        });
        for (String bad : List.of("{\"type\":\"unknown\"}", "{\"type\":\"defend\"}", "{\"type\":\"defend\",\"creatures\":[]}"))
            h.assertTrue(Trial.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(bad)).isError(), "refused: " + bad);
        return TestResult.pass();
    }

    private static TrialScene scene(ServerLevel level, RitualControllerEntity controller, BlockPos center, int tick) {
        List<BlockPos> cells = List.of(center);
        return new TrialScene(level, controller, center, cells, Stage.radius(cells, center) + 1, tick, 1000);
    }

    /** Dans le cercle tout va bien ; dehors, un sursis, puis l'échec. Revenir remet le sursis à zéro. */
    private static TestResult testTrialStay(TestContext ctx) {
        var h = ctx.helper();
        var controller = new RitualControllerEntity(ModEntities.RITUAL_CONTROLLER, ctx.level());
        TrialScene inside = scene(ctx.level(), controller, ctx.player().blockPosition(), 0);
        TrialScene outside = scene(ctx.level(), controller, ctx.player().blockPosition().offset(60, 0, 0), 0);
        Trial.Run run = new Trials.Stay(30).start();
        h.assertNull(run.tick(inside), "inside is fine");
        for (int i = 0; i < 29; i++) h.assertNull(run.tick(outside), "a short absence is tolerated");
        h.assertTrue(controller.isAlert(), "the circle turns red");
        h.assertNull(run.tick(inside), "coming back is fine");
        h.assertFalse(controller.isAlert(), "the circle is calm again");
        for (int i = 0; i < 30; i++) h.assertNull(run.tick(outside), "the delay starts over");
        h.assertNotNull(run.tick(outside), "a long absence breaks the ritual");
        return TestResult.pass();
    }

    /** Un piédestal vacille ; rallumé à temps le rituel continue, sinon il se brise. */
    private static TestResult testTrialRekindle(TestContext ctx) {
        var h = ctx.helper();
        return inTheSky(ctx, center -> {
            ServerLevel level = ctx.level();
            pedestal(level, center, new ItemStack(Items.INK_SAC));
            var controller = new RitualControllerEntity(ModEntities.RITUAL_CONTROLLER, level);
            Trial.Run run = new Trials.Rekindle(Timing.between(0, 1), 40, 20).start();
            int tick = 0;
            h.assertNull(run.tick(scene(level, controller, center, tick++)), "it begins");
            h.assertEquals(center, controller.getFaltering().orElse(null), "the pedestal falters");
            for (int i = 0; i < 10; i++) h.assertNull(run.tick(scene(level, controller, center, tick++)), "there is time");

            level.setBlockAndUpdate(center, level.getBlockState(center).setValue(PedestalBlock.LIT, true));
            h.assertNull(run.tick(scene(level, controller, center, tick++)), "relit in time");
            h.assertTrue(controller.getFaltering().isEmpty(), "it does not falter any more");
            while (tick < 40) h.assertNull(run.tick(scene(level, controller, center, tick++)), "it holds");
            h.assertFalse(level.getBlockState(center).getValue(PedestalBlock.LIT), "the flame was only a flare");

            h.assertNull(run.tick(scene(level, controller, center, tick++)), "it falters again");
            for (int i = 0; i < 20; i++) h.assertNull(run.tick(scene(level, controller, center, tick++)), "there is time again");
            h.assertNotNull(run.tick(scene(level, controller, center, tick)), "too late");
        });
    }

    /** Une vague arrive, vise les piédestaux, puis disparaît avec le rituel. */
    private static TestResult testTrialDefend(TestContext ctx) {
        var h = ctx.helper();
        ServerLevel level = ctx.level();
        BlockPos center = ctx.player().blockPosition();
        var controller = new RitualControllerEntity(ModEntities.RITUAL_CONTROLLER, level);
        AABB around = new AABB(center).inflate(20);
        int before = level.getEntitiesOfClass(Vindicator.class, around).size();
        Trial.Run run = new Trials.Defend(Timing.between(0, 1), 50, 3, List.of(EntityTypes.VINDICATOR), 0, 4).start();
        try {
            h.assertNull(run.tick(scene(level, controller, center, 0)), "the wave comes");
            var wave = level.getEntitiesOfClass(Vindicator.class, around);
            h.assertEquals(before + 3, wave.size(), "three creatures");
            h.assertNull(run.tick(scene(level, controller, center, 1)), "no second wave yet");
            h.assertEquals(before + 3, level.getEntitiesOfClass(Vindicator.class, around).size(), "still three");
        } finally {
            run.end(scene(level, controller, center, 2));
        }
        h.assertEquals(before, level.getEntitiesOfClass(Vindicator.class, around).size(), "they vanish");
        return TestResult.pass();
    }

    private static List<RitualControllerEntity> controllers(ServerLevel level, BlockPos center) {
        return level.getEntitiesOfClass(RitualControllerEntity.class, new AABB(center).inflate(2));
    }

    /** Sur douze points du Nether éloignés les uns des autres, le joueur arrive debout, à l'air libre et loin de la lave. */
    /** La config décide tant que personne n'a scellé ni descellé le Nether ; ensuite, c'est le monde. */
    private static TestResult testNetherPortals(TestContext ctx) {
        var h = ctx.helper();
        ServerLevel overworld = ctx.server().overworld();
        ModConfig config = ModConfig.get();
        boolean open = config.nether_open;
        Boolean sealed = overworld.getAttached(ModAttachments.NETHER_SEALED);
        BlockPos corner = new BlockPos(ctx.player().getBlockX() + 4, 200, ctx.player().getBlockZ());
        try {
            for (int x = 0; x < 4; x++)
                for (int y = 0; y < 5; y++)
                    overworld.setBlockAndUpdate(corner.offset(x, y, 0),
                            (x == 0 || x == 3 || y == 0 || y == 4 ? Blocks.OBSIDIAN : Blocks.AIR).defaultBlockState());
            BlockPos inside = corner.offset(1, 1, 0);
            BooleanSupplier lights = () -> PortalShape.findEmptyPortalShape(overworld, inside, Direction.Axis.X).isPresent();

            overworld.removeAttached(ModAttachments.NETHER_SEALED);
            config.nether_open = false;
            h.assertFalse(lights.getAsBoolean(), "a new world is sealed by default");
            config.nether_open = true;
            h.assertTrue(lights.getAsBoolean(), "the config opens it");
            overworld.setAttached(ModAttachments.NETHER_SEALED, true);
            h.assertFalse(lights.getAsBoolean(), "the ritual still seals it");
            config.nether_open = false;
            overworld.setAttached(ModAttachments.NETHER_SEALED, false);
            h.assertTrue(lights.getAsBoolean(), "the seal breaker still opens it");
        } finally {
            config.nether_open = open;
            if (sealed == null) overworld.removeAttached(ModAttachments.NETHER_SEALED);
            else overworld.setAttached(ModAttachments.NETHER_SEALED, sealed);
            for (int x = 0; x < 4; x++)
                for (int y = 0; y < 5; y++) overworld.setBlockAndUpdate(corner.offset(x, y, 0), Blocks.AIR.defaultBlockState());
        }
        return TestResult.pass();
    }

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