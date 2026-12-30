package com.matibi.potionsnrituals.command.test.tests;

import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.resources.ResourceKey;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.block.custom.disguise.ChargedOreBlock;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlockEntity;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestHelper;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.EmpathyLinks;
import com.matibi.potionsnrituals.effect.helper.IceLayers;
import com.matibi.potionsnrituals.effect.helper.MachinePace;
import com.matibi.potionsnrituals.effect.helper.RedstoneAura;
import com.matibi.potionsnrituals.effect.helper.SealedBlocks;
import com.matibi.potionsnrituals.effect.helper.StoredXp;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.TickManager;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.zombie.Husk;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawner;
import net.minecraft.world.level.block.entity.trialspawner.TrialSpawnerState;
import net.minecraft.world.level.block.entity.TrialSpawnerBlockEntity;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;

import java.util.List;
import java.util.Map;

/** Pierres qui changent un bloc, sa forme, son rythme ou ce qu'on peut en faire. */
public final class BlockStoneTests {

    static {
        TestRegistry.register("stones_change_one_block", BlockStoneTests::testReach);
        TestRegistry.register("stones_reach_further_per_level", BlockStoneTests::testWideReach);
        TestRegistry.register("freezing_stone_makes_denser_ice_in_the_middle", BlockStoneTests::testIceLayers);
        TestRegistry.register("dwarf_and_giant_stones_change_shapes", BlockStoneTests::testShapes);
        TestRegistry.register("oblivion_stone_fades_dyes", BlockStoneTests::testOblivion);
        TestRegistry.register("ghost_walk_stone_hides_a_passage", BlockStoneTests::testGhostWalk);
        TestRegistry.register("clumsiness_stone_makes_ground_slippery", BlockStoneTests::testClumsiness);
        TestRegistry.register("xp_life_stone_stores_xp", BlockStoneTests::testXpLife);
        TestRegistry.register("echo_bottle_carries_xp", BlockStoneTests::testEchoBottle);
        TestRegistry.register("dispenser_fills_echo_bottles", BlockStoneTests::testDispenserFill);
        TestRegistry.register("sculk_drops_echo_shards", BlockStoneTests::testSculk);
        TestRegistry.register("xp_stones_change_ores", BlockStoneTests::testOres);
        TestRegistry.register("cooldown_stones_change_machines", BlockStoneTests::testCooldowns);
        TestRegistry.register("reactivation_stone_wakes_a_trial_spawner", BlockStoneTests::testReactivation);
        TestRegistry.register("empathy_stone_links_blocks", BlockStoneTests::testEmpathy);
        TestRegistry.register("no_interaction_stone_seals_blocks", BlockStoneTests::testNoInteraction);
        TestRegistry.register("asthma_stone_smothers_fires", BlockStoneTests::testAsthma);
        TestRegistry.register("torches_and_lanterns_go_out_and_light_again", BlockStoneTests::testUnlit);
        TestRegistry.register("unlit_copper_lantern_ages_like_copper", BlockStoneTests::testUnlitCopper);
        TestRegistry.register("water_puts_torches_out", BlockStoneTests::testDrownedTorch);
        TestRegistry.register("brainwashing_stone_changes_trades", BlockStoneTests::testBrainwashing);
        TestRegistry.register("zombie_contagion_stone_raises_zombies", BlockStoneTests::testZombies);
    }

    private static Block at(TestContext ctx, BlockPos pos) {
        return ctx.level().getBlockState(pos).getBlock();
    }

    private static void set(TestContext ctx, BlockPos pos, Block block) {
        StoneTests.set(ctx, pos, block.defaultBlockState());
    }

    private static TestResult testShapes(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect dwarf = StoneTests.stone(ctx, ModEffects.DWARF), giant = StoneTests.stone(ctx, ModEffects.GIANT);

            set(ctx, pos, Blocks.STONE);
            dwarf.useOnBlock(level, null, pos, Direction.UP, 1, 0);
            h.assertEquals(Blocks.STONE_SLAB.defaultBlockState(), level.getBlockState(pos), "stone shrinks to its lower slab");
            h.assertTrue(dwarf.isBlockNonApplicable(level, pos), "a slab does not shrink further");
            giant.useOnBlock(level, pos, 1, 0);
            h.assertEquals(Blocks.STONE, at(ctx, pos), "and grows back");
            h.assertTrue(giant.isBlockNonApplicable(level, pos), "a full block does not grow");
            dwarf.useOnBlock(level, null, pos, Direction.DOWN, 1, 0);
            h.assertEquals(SlabType.TOP, level.getBlockState(pos).getValue(BlockStateProperties.SLAB_TYPE), "from below, the upper half stays");
            h.assertTrue(dwarf.isBlockNonApplicable(level, pos.below()), "grass has no slab");

            Block copper = Blocks.CUT_COPPER.weathering().unaffected(), copperSlab = Blocks.CUT_COPPER_SLAB.weathering().unaffected();
            for (List<Block> pair : List.of(List.of(copperSlab, copper), List.of(Blocks.OAK_STAIRS, Blocks.OAK_PLANKS),
                    List.of(Blocks.NETHER_BRICK_FENCE, Blocks.NETHER_BRICKS), List.of(Blocks.BRICK_WALL, Blocks.BRICKS),
                    List.of(Blocks.GLASS_PANE, Blocks.GLASS), List.of(Blocks.CARPET.red(), Blocks.WOOL.red()), List.of(Blocks.MOSS_CARPET, Blocks.MOSS_BLOCK))) {
                set(ctx, pos, pair.getFirst());
                giant.useOnBlock(level, pos, 1, 0);
                h.assertEquals(pair.getLast(), at(ctx, pos), "full block");
            }
            set(ctx, pos, copper);
            dwarf.useOnBlock(level, null, pos, Direction.UP, 1, 0);
            h.assertEquals(copperSlab, at(ctx, pos), "unwaxed copper shrinks too");
            set(ctx, pos, Blocks.IRON_BARS);
            h.assertTrue(giant.isBlockNonApplicable(level, pos), "bars have no full block");

            for (BlockPos near : List.of(pos, pos.east(), pos.east(2))) set(ctx, near, Blocks.STONE);
            dwarf.useOnBlock(level, null, pos, Direction.UP, 1, 1);
            h.assertTrue(at(ctx, pos.east()) == Blocks.STONE_SLAB && at(ctx, pos.east(2)) == Blocks.STONE, "strong: one block around");
            return TestResult.pass();
        });
    }

    /** Dans un cube de 5×5×5 : seuls changent les blocs du rayon réglé, à chaque niveau. */
    private static TestResult testReach(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            BlockPos center = pos.below();
            Map<Holder<MobEffect>, Block> suitable = Map.ofEntries(
                    Map.entry(ModEffects.ACID, Blocks.STONE), Map.entry(ModEffects.PETRIFICATION, Blocks.STONE),
                    Map.entry(MobEffects.FREEZING, Blocks.WATER), Map.entry(ModEffects.HYDROPHOBIA, Blocks.WATER),
                    Map.entry(ModEffects.SENESCENCE, Blocks.STONE), Map.entry(ModEffects.REJUVENATION, Blocks.COBBLESTONE),
                    Map.entry(ModEffects.GHOST_WALK, Blocks.STONE),
                    Map.entry(ModEffects.UNSTABLE, Blocks.STONE), Map.entry(ModEffects.DWARF, Blocks.STONE),
                    Map.entry(ModEffects.GIANT, Blocks.STONE_SLAB), Map.entry(ModEffects.OBLIVION, Blocks.WOOL.red()),
                    Map.entry(ModEffects.ALCHEMIST, Blocks.COAL_BLOCK), Map.entry(ModEffects.IGNITION, Blocks.COBBLESTONE),
                    Map.entry(ModEffects.MASKING, Blocks.STONE),
                    Map.entry(ModEffects.XP_BOOST, Blocks.COAL_ORE), Map.entry(ModEffects.XP_REDUCTION, Blocks.COAL_ORE));
            for (Holder<MobEffect> effect : List.of(ModEffects.PETRIFICATION, ModEffects.UNSTABLE))
                h.assertEquals(0, reachOf(effect, "_stone_reach") + reachOf(effect, "_stone_reach_per_level"), "a single block, even strong");
            for (Holder<MobEffect> effect : List.of(MobEffects.FREEZING, ModEffects.HYDROPHOBIA))
                h.assertEquals(11, 10 * reachOf(effect, "_stone_reach") + reachOf(effect, "_stone_reach_per_level"), "3×3×3, then one more per level");
            suitable.forEach((effect, block) -> {
                TerrainEffect stone = StoneTests.stone(ctx, effect);
                for (int amplifier = 0; amplifier < 2; amplifier++) {
                    int radius = reachOf(effect, "_stone_reach") + amplifier * reachOf(effect, "_stone_reach_per_level");
                    fill(ctx, center, block);
                    h.assertFalse(stone.refuses(level, null, center, amplifier), effect.getRegisteredName() + " accepts " + block);
                    BlockState before = level.getBlockState(center);
                    stone.useOnBlock(level, null, center, Direction.UP, 1, amplifier);
                    int changed = 0;
                    boolean outside = false;
                    for (BlockPos near : cube(center))
                        if (!level.getBlockState(near).equals(before)) {
                            changed++;
                            outside |= near.distChessboard(center) > radius;
                        }
                    h.assertEquals((2 * radius + 1) * (2 * radius + 1) * (2 * radius + 1), changed, effect.getRegisteredName() + " " + amplifier + ": blocks changed");
                    h.assertFalse(outside, effect.getRegisteredName() + " " + amplifier + ": nothing further");
                    level.getEntitiesOfClass(PrimedTnt.class, new AABB(center).inflate(4)).forEach(PrimedTnt::discard);
                    level.getEntitiesOfClass(ItemEntity.class, new AABB(center).inflate(4)).forEach(ItemEntity::discard);
                }
            });
            fill(ctx, center, Blocks.AIR);

            TerrainEffect purification = StoneTests.stone(ctx, ModEffects.PURIFICATION);
            for (int amplifier = 0; amplifier < 2; amplifier++) {
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
                    set(ctx, pos.offset(x, -1, z), Blocks.STONE);
                    set(ctx, pos.offset(x, 0, z), ModBlocks.MIASMATIC_RESIDUE);
                }
                purification.useOnBlock(level, center, 1, amplifier);
                int cleaned = 0;
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (level.getBlockState(pos.offset(x, 0, z)).isAir()) cleaned++;
                h.assertEquals(amplifier == 0 ? 1 : 9, cleaned, "deposits cleaned at level " + amplifier);
            }

            TerrainEffect acid = StoneTests.stone(ctx, ModEffects.ACID);
            set(ctx, center, Blocks.OBSIDIAN);
            h.assertTrue(acid.refuses(level, null, center, 0) && !acid.refuses(level, null, center, 1), "only a strong stone dissolves obsidian");
            for (Block kept : List.of(Blocks.CHEST, Blocks.BEDROCK)) {
                set(ctx, center, kept);
                for (Holder<MobEffect> effect : List.of(ModEffects.ACID, ModEffects.PETRIFICATION, ModEffects.UNSTABLE))
                    h.assertTrue(StoneTests.stone(ctx, effect).refuses(level, null, center, 1), kept + " keeps the stone");
            }
            return TestResult.pass();
        });
    }

    private static int reachOf(Holder<MobEffect> effect, String setting) {
        try {
            return ModConfig.class.getField(effect.unwrapKey().orElseThrow().identifier().getPath() + setting).getInt(ModConfig.get());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Les pierres qu'un cube de blocs identiques ne suffit pas à tester : au niveau 1, le voisin change aussi. */
    private static TestResult testWideReach(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            ModConfig cfg = ModConfig.get();
            BlockPos next = pos.east();

            set(ctx, pos, Blocks.STONE);
            set(ctx, next, Blocks.STONE);
            TerrainEffect glowing = StoneTests.stone(ctx, MobEffects.GLOWING);
            glowing.useOnBlock(level, pos, 1, 0);
            h.assertTrue(level.getBlockState(next.above()).isAir(), "glowing: one block");
            glowing.useOnBlock(level, pos, 1, 1);
            h.assertTrue(level.getBlockState(next.above()).is(ModBlocks.STONE_GLOW), "glowing: its neighbour too");

            int duration = cfg.activation_stone_duration;
            cfg.activation_stone_duration = 1;
            TerrainEffect activation = StoneTests.stone(ctx, ModEffects.ACTIVATION);
            activation.useOnBlock(level, pos, 1, 0);
            boolean alone = !RedstoneAura.isPowered(level, next);
            activation.useOnBlock(level, pos, 1, 1);
            cfg.activation_stone_duration = duration;
            h.assertTrue(alone && RedstoneAura.isPowered(level, next), "activation: its neighbour only at the next level");

            for (BlockPos spawner : List.of(pos, next)) {
                set(ctx, spawner, Blocks.TRIAL_SPAWNER);
                ((TrialSpawnerBlockEntity) level.getBlockEntity(spawner)).getTrialSpawner().setState(level, TrialSpawnerState.COOLDOWN);
            }
            TerrainEffect reactivation = StoneTests.stone(ctx, ModEffects.REACTIVATION);
            reactivation.useOnBlock(level, pos, 1, 0);
            h.assertFalse(reactivation.isBlockNonApplicable(level, next), "reactivation: one spawner");
            reactivation.useOnBlock(level, pos, 1, 1);
            h.assertTrue(reactivation.isBlockNonApplicable(level, next), "reactivation: its neighbour too");

            set(ctx, pos, Blocks.LECTERN);
            set(ctx, next, Blocks.LECTERN);
            Villager villager = h.spawnEntity(EntityTypes.VILLAGER, Vec3.ZERO);
            villager.setVillagerData(villager.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.LIBRARIAN));
            villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), next));
            MerchantOffers old = new MerchantOffers();
            villager.setOffers(old);
            TerrainEffect brainwashing = StoneTests.stone(ctx, ModEffects.BRAINWASHING);
            brainwashing.useOnBlock(level, pos, 1, 0);
            boolean kept = villager.getOffers() == old;
            brainwashing.useOnBlock(level, pos, 1, 1);
            boolean changed = villager.getOffers() != old;
            villager.discard();
            h.assertTrue(kept && changed, "brainwashing: the neighbour's worker only at the next level");

            StoneTests.stone(ctx, ModEffects.ZEUS_BENEDICTION).useOnBlock(level, ctx.player(), pos.below(), Direction.UP, 1, 1);
            for (int tick = 0; tick <= cfg.zeus_stone_delay; tick++) TickManager.flush(ctx.server());
            List<LightningBolt> bolts = level.getEntitiesOfClass(LightningBolt.class, new AABB(pos).inflate(3));
            bolts.forEach(LightningBolt::discard);
            h.assertEquals(9, bolts.size(), "zeus: one bolt per column");
            return TestResult.pass();
        });
    }

    /** Du centre vers le bord, une lettre par bloc : bleue, compactée, simple (I), cassante (C). */
    private static TestResult testIceLayers(TestContext ctx) {
        Map<Block, String> letters = Map.of(Blocks.BLUE_ICE, "B", Blocks.PACKED_ICE, "P", Blocks.ICE, "I", Blocks.BRITTLE_ICE, "C");
        List<String> expected = List.of("C", "IC", "PIC", "BPIC", "BBPIC", "BBPICC", "BBPIICC", "BBPPIICC", "BBBPPIICC", "BBBPPIICCC");
        for (int radius = 0; radius < expected.size(); radius++) {
            StringBuilder layers = new StringBuilder();
            for (int distance = 0; distance <= radius; distance++) layers.append(letters.get(IceLayers.at(radius, distance)));
            ctx.helper().assertEquals(expected.get(radius), layers.toString(), "ice at radius " + radius);
        }
        return MiasmaTests.onPlatform(ctx, pos -> {
            BlockPos center = pos.below();
            fill(ctx, center, Blocks.WATER);
            ModConfig cfg = ModConfig.get();
            int reach = cfg.freezing_stone_reach;
            cfg.freezing_stone_reach = 3;
            StoneTests.stone(ctx, MobEffects.FREEZING).useOnBlock(ctx.level(), center, 1, 0);
            cfg.freezing_stone_reach = reach;
            for (BlockPos near : cube(center))
                ctx.helper().assertTrue(ctx.level().getBlockState(near).is(IceLayers.at(3, near.distChessboard(center))), "radius 3, at " + near.subtract(center));
            return TestResult.pass();
        });
    }

    private static void fill(TestContext ctx, BlockPos center, Block block) {
        for (BlockPos near : cube(center))
            ctx.level().setBlock(near, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    private static List<BlockPos> cube(BlockPos center) {
        return BlockPos.betweenClosedStream(center.offset(-2, -2, -2), center.offset(2, 2, 2)).map(BlockPos::immutable).toList();
    }

    private static TestResult testOblivion(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.OBLIVION);
            set(ctx, pos, Blocks.WOOL.red());
            set(ctx, pos.east(), Blocks.GLAZED_TERRACOTTA.blue());
            set(ctx, pos.west(), Blocks.DYED_SHULKER_BOX.lime());
            set(ctx, pos.east(2), Blocks.WOOL.red());
            ((ShulkerBoxBlockEntity) level.getBlockEntity(pos.west())).setItem(3, new ItemStack(Items.DIAMOND, 5));
            ModConfig cfg = ModConfig.get();
            int reach = cfg.oblivion_stone_reach;
            cfg.oblivion_stone_reach = 1;
            stone.useOnBlock(level, pos, 1, 0);
            cfg.oblivion_stone_reach = reach;
            h.assertEquals(Blocks.WOOL.white(), at(ctx, pos), "wool turns white");
            h.assertEquals(Blocks.TERRACOTTA, at(ctx, pos.east()), "terracotta loses its glaze");
            h.assertEquals(Blocks.SHULKER_BOX, at(ctx, pos.west()), "the shulker box is plain");
            ItemStack kept = ((ShulkerBoxBlockEntity) level.getBlockEntity(pos.west())).getItem(3);
            h.assertTrue(kept.is(Items.DIAMOND) && kept.getCount() == 5, "and keeps its content");
            h.assertTrue(level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3)).isEmpty(), "nothing is dropped");
            h.assertEquals(Blocks.WOOL.red(), at(ctx, pos.east(2)), "out of range");
            h.assertTrue(stone.isBlockNonApplicable(level, pos), "white wool keeps the stone");
            set(ctx, pos.west(), Blocks.AIR);
            return TestResult.pass();
        });
    }

    private static TestResult testGhostWalk(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ServerLevel level = ctx.level();
            ServerPlayer player = ctx.player();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.GHOST_WALK), reality = StoneTests.stone(ctx, ModEffects.REALITY_CHECK);
            BlockPos chest = pos.east(2);
            set(ctx, chest, Blocks.CHEST);
            h.assertTrue(stone.isBlockNonApplicable(level, chest), "a chest keeps the stone");
            h.assertTrue(reality.isBlockNonApplicable(level, pos), "nothing is hidden yet");

            set(ctx, pos, Blocks.GLOWSTONE);
            stone.useOnBlock(level, pos, 1, 0);
            BlockState veiled = level.getBlockState(pos);
            h.assertTrue(veiled.is(ModBlocks.VEILED) && veiled.getCollisionShape(level, pos).isEmpty(), "one can walk through");
            h.assertEquals(Blocks.GLOWSTONE.defaultBlockState(), DisguiseBlock.original(level, pos), "the look is kept");
            h.assertEquals(15, veiled.getLightEmission(), "the light too");
            h.assertTrue(veiled.isFaceSturdy(level, pos, Direction.UP), "torches hold on it");
            reality.useOnBlock(level, pos, 1, 0);
            level.getBlockState(pos).tick(level, pos, level.getRandom());
            h.assertEquals(Blocks.GLOWSTONE, at(ctx, pos), "Reality Check brings the block back");

            // Casser le déguisement donne le butin de l'original, avec les règles de l'original.
            for (boolean pickaxe : new boolean[]{false, true}) {
                set(ctx, pos, Blocks.IRON_ORE);
                stone.useOnBlock(level, pos, 1, 0);
                player.setItemInHand(InteractionHand.MAIN_HAND, pickaxe ? new ItemStack(Items.IRON_PICKAXE) : ItemStack.EMPTY);
                player.gameMode.destroyBlock(pos);
                List<ItemEntity> drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2));
                h.assertTrue(level.getBlockState(pos).isAir(), "the block is broken");
                h.assertEquals(pickaxe ? 1 : 0, drops.size(), pickaxe ? "the ore drops" : "not by hand");
                h.assertTrue(drops.stream().allMatch(drop -> drop.getItem().is(Items.RAW_IRON)), "raw iron");
                drops.forEach(ItemEntity::discard);
            }
            set(ctx, pos, Blocks.STONE);
            stone.useOnBlock(level, pos, 1, 0);
            h.assertFalse(level.getBlockState(pos).canBeReplaced(net.minecraft.world.level.material.Fluids.WATER), "water does not wash it away");
            set(ctx, pos, Blocks.AIR);
            set(ctx, pos, Blocks.DANDELION);
            h.assertTrue(stone.isBlockNonApplicable(level, pos.below()), "the soil of a flower keeps the stone");
            return TestResult.pass();
        }));
    }

    private static TestResult testClumsiness(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            BlockPos ground = pos.below();
            set(ctx, pos.east(), Blocks.STONE);
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.CLUMSINESS);
            stone.useOnBlock(level, ground, 1, 0);
            h.assertTrue(at(ctx, ground) == ModBlocks.SLIPPERY && at(ctx, ground.west()) == Blocks.GRASS_BLOCK, "this block alone is slippery");
            h.assertEquals(Blocks.ICE.getFriction(), at(ctx, ground).getFriction(), "as ice");
            h.assertTrue(stone.isBlockNonApplicable(level, ground.east()), "not under a block");
            h.assertTrue(level.getBlockState(ground).isCollisionShapeFullBlock(level, ground), "still solid");
            h.assertTrue(level.getBlockTicks().hasScheduledTick(ground, ModBlocks.SLIPPERY), "it will end");
            for (BlockPos near : BlockPos.betweenClosed(ground.offset(-1, 0, -1), ground.offset(3, 1, 3)))
                if (at(ctx, near) == ModBlocks.SLIPPERY) level.getBlockState(near).tick(level, near.immutable(), level.getRandom());
            h.assertTrue(at(ctx, ground) == Blocks.GRASS_BLOCK && at(ctx, pos.east()) == Blocks.STONE, "everything is back");
            return TestResult.pass();
        });
    }

    private static TestResult testXpLife(TestContext ctx) {
        ServerPlayer player = ctx.player();
        int level = player.experienceLevel, total = player.totalExperience;
        float progress = player.experienceProgress;
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.XP_LIFE);
            try {
                h.assertTrue(stone.needsPlayer(), "useless in a dispenser");
                player.setExperienceLevels(0);
                player.setExperiencePoints(0);
                set(ctx, pos, Blocks.STONE);
                h.assertTrue(stone.refuses(ctx.level(), player, pos, 0), "no XP, no stone used");

                for (int levels : new int[]{7, 25, 40}) {
                    set(ctx, pos, Blocks.STONE);
                    player.setExperienceLevels(levels);
                    player.setExperiencePoints(5);
                    int points = StoredXp.points(player);
                    h.assertFalse(stone.refuses(ctx.level(), player, pos, 0), "XP to store");
                    stone.useOnBlock(ctx.level(), player, pos, Direction.UP, 1, 0);
                    h.assertEquals(0, StoredXp.points(player), "the player has none left");
                    h.assertEquals(points, ((DisguiseBlockEntity) ctx.level().getBlockEntity(pos)).xp(), "the block has it all");

                    player.setExperiencePoints(3);
                    h.assertFalse(stone.refuses(ctx.level(), player, pos, 0), "and accepts more");
                    stone.useOnBlock(ctx.level(), player, pos, Direction.UP, 1, 0);
                    player.addEffect(new MobEffectInstance(ModEffects.XP_BOOST, 200, 0));
                    player.gameMode.destroyBlock(pos);
                    player.removeEffect(ModEffects.XP_BOOST);
                    h.assertEquals(points + 3, StoredXp.points(player), "given back to the point, XP Boost or not");
                    h.assertEquals(levels, player.experienceLevel, "same level");
                }

                set(ctx, pos, Blocks.STONE);
                stone.useOnBlock(ctx.level(), player, pos, Direction.UP, 1, 0);
                ctx.level().destroyBlock(pos, true);
                h.assertEquals(0, collect(ctx, pos)[1], "destroyed by anything else than a player, the XP is lost");
                h.assertEquals(0, StoredXp.points(player), "for its owner too");
                ctx.level().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2)).forEach(ItemEntity::discard);
                return TestResult.pass();
            } finally {
                player.setExperienceLevels(level);
                player.experienceProgress = progress;
                player.totalExperience = total;
            }
        }));
    }

    private static TestResult testEchoBottle(TestContext ctx) {
        ServerPlayer player = ctx.player();
        int level = player.experienceLevel, total = player.totalExperience;
        float progress = player.experienceProgress;
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ServerLevel world = ctx.level();
            TestHelper h = ctx.helper();
            int size = ModConfig.get().xp_bottle_points;
            try {
                var brew = ctx.server().getRecipeManager().getRecipeFor(RecipeType.BREWING,
                        new BrewingInput(new ItemStack(Items.GLASS_BOTTLE), new ItemStack(Items.ECHO_SHARD)), world);
                h.assertTrue(brew.isPresent() && brew.get().value().getOutput().create().is(ModItems.ECHO_BOTTLE), "brewed from a glass bottle");
                set(ctx, pos, Blocks.BREWING_STAND);
                BrewingStandBlockEntity stand = (BrewingStandBlockEntity) world.getBlockEntity(pos);
                h.assertTrue(stand.canPlaceItem(0, new ItemStack(Items.GLASS_BOTTLE)) && stand.canPlaceItem(3, new ItemStack(Items.ECHO_SHARD)), "both fit in the stand");

                set(ctx, pos, Blocks.STONE);
                ModBlocks.XP_STORE.disguise(world, pos, 0);
                ((DisguiseBlockEntity) world.getBlockEntity(pos)).addXp(size + 7);
                player.getInventory().clearContent();
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.ECHO_BOTTLE, 3));
                fill(player, pos);
                h.assertEquals(7, ((DisguiseBlockEntity) world.getBlockEntity(pos)).xp(), "one bottle taken out of the block");
                fill(player, pos);
                h.assertTrue(at(ctx, pos) == Blocks.STONE, "emptied, the block is back to normal");
                fill(player, pos);
                h.assertEquals(1, player.getMainHandItem().getCount(), "nothing more to take");
                ItemStack full = bottle(player, size), rest = bottle(player, 7);
                h.assertFalse(full.isEmpty() || rest.isEmpty(), "one full bottle, one with the rest");

                player.setExperienceLevels(0);
                player.setExperiencePoints(0);
                player.addEffect(new MobEffectInstance(ModEffects.XP_BOOST, 200, 0));
                shatter(ctx, pos, full, player);
                h.assertEquals(size, StoredXp.points(player), "the thrower gets it to the point, despite XP Boost");
                h.assertEquals(0, collect(ctx, pos)[1], "without orbs");

                shatter(ctx, pos, full, null);
                List<ExperienceOrb> orbs = world.getEntitiesOfClass(ExperienceOrb.class, new AABB(pos).inflate(3));
                h.assertEquals(size, orbs.stream().mapToInt(ExperienceOrb::getValue).sum(), "orbs from a dispenser");
                for (ExperienceOrb orb : orbs) {
                    player.takeXpDelay = 0;
                    orb.playerTouch(player);
                }
                h.assertEquals(2 * size, StoredXp.points(player), "and XP Boost does not multiply them");

                shatter(ctx, pos, new ItemStack(Items.EXPERIENCE_BOTTLE), player);
                h.assertEquals(2 * size, StoredXp.points(player), "a normal bottle gives nothing directly");
                int normal = collect(ctx, pos)[1];
                h.assertTrue(normal >= 3 && normal <= 11, "but its usual orbs: " + normal);
                return TestResult.pass();
            } finally {
                player.takeXpDelay = 0;
                player.removeEffect(ModEffects.XP_BOOST);
                player.getInventory().clearContent();
                player.setExperienceLevels(level);
                player.experienceProgress = progress;
                player.totalExperience = total;
            }
        }));
    }

    private static TestResult testDispenserFill(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            int size = ModConfig.get().xp_bottle_points;
            BlockPos target = pos.east();
            level.setBlockAndUpdate(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
            DispenserBlockEntity dispenser = (DispenserBlockEntity) level.getBlockEntity(pos);
            set(ctx, target, Blocks.STONE);
            ModBlocks.XP_STORE.disguise(level, target, 0);
            ((DisguiseBlockEntity) level.getBlockEntity(target)).addXp(2 * size + 7);

            // Une seule pile par essai : le distributeur choisit sa case au hasard.
            dispense(ctx, dispenser, new ItemStack(ModItems.ECHO_BOTTLE, 2));
            h.assertEquals(size + 7, ((DisguiseBlockEntity) level.getBlockEntity(target)).xp(), "taken out of the block in front");
            h.assertTrue(dispenser.getItem(0).is(ModItems.ECHO_BOTTLE) && dispenser.getItem(0).getCount() == 1, "one bottle used");
            h.assertEquals(size, dispenser.getItem(1).get(ModDataComponents.STORED_XP), "the full one stays in the dispenser");

            dispense(ctx, dispenser, new ItemStack(ModItems.ECHO_BOTTLE));
            h.assertEquals(size, dispenser.getItem(0).get(ModDataComponents.STORED_XP), "the last one is replaced in its slot");
            dispense(ctx, dispenser, new ItemStack(ModItems.ECHO_BOTTLE));
            h.assertEquals(7, dispenser.getItem(0).get(ModDataComponents.STORED_XP), "the rest");
            h.assertTrue(at(ctx, target) == Blocks.STONE, "emptied, the block is back to normal");

            set(ctx, target, Blocks.AIR);
            dispense(ctx, dispenser, new ItemStack(ModItems.ECHO_BOTTLE));
            h.assertTrue(dispenser.isEmpty(), "without XP in front");
            h.assertEquals(1, collect(ctx, pos)[0], "it is thrown as an item");
            return TestResult.pass();
        });
    }

    private static void dispense(TestContext ctx, DispenserBlockEntity dispenser, ItemStack stack) {
        dispenser.clearContent();
        dispenser.setItem(0, stack);
        dispenser.getBlockState().tick(ctx.level(), dispenser.getBlockPos(), ctx.level().getRandom());
    }

    private static void fill(ServerPlayer player, BlockPos pos) {
        player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static ItemStack bottle(ServerPlayer player, int points) {
        for (ItemStack stack : player.getInventory())
            if (stack.is(Items.EXPERIENCE_BOTTLE) && Integer.valueOf(points).equals(stack.get(ModDataComponents.STORED_XP))) return stack.copy();
        return ItemStack.EMPTY;
    }

    /** La bouteille tombe sur la plateforme, lancée par {@code thrower} ou par un distributeur. */
    private static void shatter(TestContext ctx, BlockPos pos, ItemStack stack, ServerPlayer thrower) {
        Vec3 from = Vec3.atCenterOf(pos.above());
        ThrownExperienceBottle bottle = new ThrownExperienceBottle(ctx.level(), from.x, from.y, from.z, stack);
        bottle.setOwner(thrower);
        bottle.setDeltaMovement(0, -1, 0);
        for (int i = 0; i < 20 && !bottle.isRemoved(); i++) bottle.tick();
        ctx.helper().assertTrue(bottle.isRemoved(), "the bottle shattered");
    }

    private static TestResult testSculk(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            TestHelper h = ctx.helper();
            float chance = ModConfig.get().sculk_echo_shard_chance;
            try {
                ModConfig.get().sculk_echo_shard_chance = 0.1F;
                assertBetween(h, 850, 1150, shards(ctx, pos, null, 0), "10% bare-handed, as flint");
                assertBetween(h, 1270, 1590, shards(ctx, pos, Enchantments.FORTUNE, 1), "14% with Fortune I");
                assertBetween(h, 2300, 2700, shards(ctx, pos, Enchantments.FORTUNE, 2), "25% with Fortune II");
                h.assertEquals(10000, shards(ctx, pos, Enchantments.FORTUNE, 3), "always with Fortune III");
                h.assertEquals(0, shards(ctx, pos, Enchantments.SILK_TOUCH, 1), "never with Silk Touch");
                ModConfig.get().sculk_echo_shard_chance = 0.0F;
                h.assertEquals(0, shards(ctx, pos, Enchantments.FORTUNE, 3), "the config can turn it off");
                return TestResult.pass();
            } finally {
                ModConfig.get().sculk_echo_shard_chance = chance;
            }
        });
    }

    private static void assertBetween(TestHelper h, int min, int max, int actual, String message) {
        h.assertTrue(actual >= min && actual <= max, message + ": " + actual);
    }

    /** Éclats d'écho obtenus en minant 10 000 blocs de sculk. */
    private static int shards(TestContext ctx, BlockPos pos, ResourceKey<Enchantment> enchantment, int level) {
        ItemStack hoe = new ItemStack(Items.DIAMOND_HOE);
        if (enchantment != null) hoe.enchant(ctx.level().registryAccess().getOrThrow(enchantment), level);
        int shards = 0;
        for (int i = 0; i < 10000; i++)
            for (ItemStack drop : Block.getDrops(Blocks.SCULK.defaultBlockState(), ctx.level(), pos, null, ctx.player(), hoe))
                if (drop.is(Items.ECHO_SHARD)) shards += drop.getCount();
        return shards;
    }

    private static TestResult testOres(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect boost = StoneTests.stone(ctx, ModEffects.XP_BOOST), reduction = StoneTests.stone(ctx, ModEffects.XP_REDUCTION);
            int times = ModConfig.get().xp_boost_stone_multiplier, less = ModConfig.get().xp_reduction_stone_divisor, more = ModConfig.get().xp_reduction_stone_items;

            for (Block refused : List.of(Blocks.STONE, Blocks.ANCIENT_DEBRIS, Blocks.DIAMOND_BLOCK)) {
                set(ctx, pos, refused);
                h.assertTrue(boost.isBlockNonApplicable(level, pos) && reduction.isBlockNonApplicable(level, pos), "only ores with XP: " + refused);
            }

            set(ctx, pos, Blocks.DIAMOND_ORE);
            int plain = mine(ctx, pos, Items.DIAMOND_PICKAXE)[0];
            h.assertEquals(1, plain, "a plain ore gives one diamond");

            charge(ctx, boost, pos, Blocks.DIAMOND_ORE);
            h.assertTrue(boost.isBlockNonApplicable(level, pos) && reduction.isBlockNonApplicable(level, pos), "one stone per ore");
            int[] loot = mine(ctx, pos, Items.DIAMOND_PICKAXE);
            h.assertEquals(0, loot[0], "XP Boost: no item");
            h.assertTrue(loot[1] >= 3 * times && loot[1] <= 7 * times, "XP Boost: much more XP, got " + loot[1]);
            charge(ctx, boost, pos, Blocks.IRON_ORE);
            loot = mine(ctx, pos, Items.DIAMOND_PICKAXE);
            h.assertEquals(0, loot[0], "XP Boost: no raw iron");
            h.assertEquals(times, loot[1], "XP Boost: iron counts for one point");

            charge(ctx, reduction, pos, Blocks.DIAMOND_ORE);
            loot = mine(ctx, pos, Items.DIAMOND_PICKAXE);
            h.assertEquals(1 + more, loot[0], "XP Reduction: more diamonds");
            h.assertTrue(loot[1] >= 3 / less && loot[1] <= 7 / less + 1, "XP Reduction: a share of the XP, got " + loot[1]);
            charge(ctx, reduction, pos, Blocks.IRON_ORE);
            h.assertEquals(0, mine(ctx, pos, Items.DIAMOND_PICKAXE)[1], "XP Reduction: iron still has none");

            for (TerrainEffect stone : List.of(boost, reduction)) {
                charge(ctx, stone, pos, Blocks.DIAMOND_ORE);
                loot = mine(ctx, pos, Items.WOODEN_PICKAXE);
                h.assertEquals(0, loot[0] + loot[1], "nothing with a tool too weak");

                charge(ctx, stone, pos, Blocks.DIAMOND_ORE);
                ItemStack silk = new ItemStack(Items.DIAMOND_PICKAXE);
                silk.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
                ctx.player().setItemInHand(InteractionHand.MAIN_HAND, silk);
                ctx.player().gameMode.destroyBlock(pos);
                loot = collect(ctx, pos);
                h.assertEquals(1, loot[0], "Silk Touch: the ore alone, never doubled");
                h.assertEquals(0, loot[1], "Silk Touch: no XP");

                // Pierre simple : un seul minerai. Pierre forte : le cube de 3×3×3, et rien d'autre.
                for (int amplifier = 0; amplifier < 2; amplifier++) {
                    for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 2, 2))) set(ctx, near.immutable(), Blocks.COAL_ORE);
                    set(ctx, pos.east(), Blocks.STONE);
                    BlockPos center = pos.above();
                    stone.useOnBlock(level, center, 1, amplifier);
                    int charged = 0;
                    for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 2, 2)))
                        if (level.getBlockState(near).getBlock() instanceof ChargedOreBlock) charged++;
                    h.assertEquals(amplifier == 0 ? 1 : 26, charged, "ores charged at level " + amplifier);
                    h.assertEquals(Blocks.STONE, at(ctx, pos.east()), "stone stays stone");
                    for (BlockPos near : BlockPos.betweenClosed(pos.offset(-2, 0, -2), pos.offset(2, 2, 2))) set(ctx, near.immutable(), Blocks.AIR);
                }
            }
            return TestResult.pass();
        }));
    }

    private static void charge(TestContext ctx, TerrainEffect stone, BlockPos pos, Block ore) {
        set(ctx, pos, ore);
        ctx.helper().assertFalse(stone.isBlockNonApplicable(ctx.level(), pos), "an ore is charged");
        stone.useOnBlock(ctx.level(), pos, 1, 0);
        ctx.helper().assertEquals(ore, DisguiseBlock.original(ctx.level(), pos).getBlock(), "it keeps the look of the ore");
    }

    private static int[] mine(TestContext ctx, BlockPos pos, Item tool) {
        ctx.player().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(tool));
        ctx.player().gameMode.destroyBlock(pos);
        return collect(ctx, pos);
    }

    /** Ramasse ce qui est tombé : le nombre d'objets, puis l'XP. */
    private static int[] collect(TestContext ctx, BlockPos pos) {
        AABB around = new AABB(pos).inflate(3);
        int[] loot = new int[2];
        for (ItemEntity item : ctx.level().getEntitiesOfClass(ItemEntity.class, around)) {
            loot[0] += item.getItem().getCount();
            item.discard();
        }
        for (ExperienceOrb orb : ctx.level().getEntitiesOfClass(ExperienceOrb.class, around)) {
            // Deux orbes identiques peuvent n'en faire qu'une : leur nombre n'est lisible que dans la sauvegarde.
            TagValueOutput saved = TagValueOutput.createWithoutContext(ProblemReporter.DISCARDING);
            orb.saveWithoutId(saved);
            loot[1] += orb.getValue() * saved.buildResult().getIntOr("Count", 1);
            orb.discard();
        }
        return loot;
    }

    private static TestResult testCooldowns(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect fast = StoneTests.stone(ctx, ModEffects.SHORT_COOLDOWN), frozen = StoneTests.stone(ctx, ModEffects.LONG_COOLDOWN);
            set(ctx, pos, Blocks.STONE);
            set(ctx, pos.east(), Blocks.HOPPER);
            h.assertTrue(frozen.isBlockNonApplicable(level, pos), "a machine nearby is not enough");
            h.assertTrue(fast.isBlockNonApplicable(level, pos.east()), "a hopper is not sped up");
            h.assertFalse(frozen.isBlockNonApplicable(level, pos.east()), "but can be frozen");
            set(ctx, pos.west(), Blocks.FURNACE);
            AbstractFurnaceBlockEntity furnace = (AbstractFurnaceBlockEntity) level.getBlockEntity(pos.west());
            HopperBlockEntity hopper = (HopperBlockEntity) level.getBlockEntity(pos.east());
            h.assertEquals(1, MachinePace.runs(level, furnace), "normal pace");
            fast.useOnBlock(level, pos.west(), 1, 0);
            h.assertEquals(2, MachinePace.runs(level, furnace), "twice as fast");
            h.assertEquals(1, MachinePace.runs(level, hopper), "the hopper keeps its pace");
            frozen.useOnBlock(level, pos.west(), 1, 0);
            h.assertEquals(0, MachinePace.runs(level, furnace), "the last stone wins");
            h.assertEquals(1, MachinePace.runs(level, hopper), "one machine at a time");
            frozen.useOnBlock(level, pos.east(), 1, 0);
            h.assertEquals(0, MachinePace.runs(level, hopper), "frozen hopper");
            MachinePace.apply(level, pos, 1, 0, false);
            h.assertEquals(1, MachinePace.runs(level, furnace), "it ends");
            return TestResult.pass();
        });
    }

    private static TestResult testReactivation(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.REACTIVATION);
            set(ctx, pos, Blocks.TRIAL_SPAWNER);
            TrialSpawner spawner = ((TrialSpawnerBlockEntity) level.getBlockEntity(pos)).getTrialSpawner();
            h.assertTrue(stone.isBlockNonApplicable(level, pos), "only a resting spawner");
            spawner.setState(level, TrialSpawnerState.COOLDOWN);
            h.assertFalse(stone.isBlockNonApplicable(level, pos), "a resting spawner");
            stone.useOnBlock(level, pos, 1, 0);
            h.assertEquals(TrialSpawnerState.WAITING_FOR_PLAYERS, spawner.getState(), "ready again");
            h.assertTrue(spawner.getStateData().isCooldownFinished(level), "no rest left");
            return TestResult.pass();
        });
    }

    private static TestResult testEmpathy(TestContext ctx) {
        ServerPlayer player = ctx.player();
        GlobalPos before = player.getAttached(ModAttachments.EMPATHY_FIRST);
        EmpathyLinks links = ctx.level().getAttached(ModAttachments.EMPATHY_LINKS);
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.EMPATHY);
            BlockPos doorA = pos.west(2), doorB = pos.east(2), lever = pos.north(2), lamp = pos.south(2);
            try {
                player.setAttached(ModAttachments.EMPATHY_FIRST, null);
                for (BlockPos door : List.of(doorA, doorB)) {
                    StoneTests.set(ctx, door, Blocks.IRON_DOOR.defaultBlockState());
                    StoneTests.set(ctx, door.above(), Blocks.IRON_DOOR.defaultBlockState().setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
                }
                h.assertTrue(stone.refuses(level, player, pos.below(), 0), "grass feels nothing");
                stone.useOnBlock(level, player, doorA.above(), Direction.UP, 1, 0);
                h.assertTrue(stone.refuses(level, player, doorA, 0), "both halves are the same door");
                stone.useOnBlock(level, player, doorB, Direction.UP, 1, 0);
                ((DoorBlock) Blocks.IRON_DOOR).setOpen(null, level, level.getBlockState(doorA), doorA, true);
                h.assertEquals(doorB, level.getAttached(ModAttachments.EMPATHY_LINKS).partners().get(doorA), "linked");
                h.assertTrue(isOpen(level, doorB), "the other door opens");
                h.assertTrue(isOpen(level, doorB.above()), "both of its halves");
                ((DoorBlock) Blocks.IRON_DOOR).setOpen(null, level, level.getBlockState(doorB), doorB, false);
                h.assertFalse(isOpen(level, doorA), "and the other way round");

                set(ctx, lever, Blocks.LEVER);
                set(ctx, lamp, Blocks.REDSTONE_LAMP);
                h.assertTrue(EmpathyLinks.link(level, lever, lamp), "linked");
                ((LeverBlock) Blocks.LEVER).pull(level.getBlockState(lever), level, lever, null);
                h.assertTrue(level.getBlockState(lamp).getValue(BlockStateProperties.LIT), "a lever lights a distant lamp");

                EmpathyLinks saved = EmpathyLinks.CODEC.encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, level.getAttached(ModAttachments.EMPATHY_LINKS))
                        .flatMap(tag -> EmpathyLinks.CODEC.parse(net.minecraft.nbt.NbtOps.INSTANCE, tag)).getOrThrow();
                h.assertEquals(level.getAttached(ModAttachments.EMPATHY_LINKS), saved, "saved with the world");

                level.setBlockAndUpdate(lamp, Blocks.AIR.defaultBlockState());
                h.assertFalse(level.getAttached(ModAttachments.EMPATHY_LINKS).partners().containsKey(lever), "a broken block ends the link");
                return TestResult.pass();
            } finally {
                // Sans butin : une moitié de porte retirée casserait l'autre, que le joueur ramasserait.
                for (BlockPos door : List.of(doorA, doorB))
                    for (BlockPos half : List.of(door.above(), door))
                        level.setBlock(half, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                level.setBlock(lever, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                player.setAttached(ModAttachments.EMPATHY_FIRST, before);
                level.setAttached(ModAttachments.EMPATHY_LINKS, links);
            }
        });
    }

    private static boolean isOpen(ServerLevel level, BlockPos pos) {
        return level.getBlockState(pos).getValue(BlockStateProperties.OPEN);
    }

    private static TestResult testNoInteraction(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.NO_INTERACTION);
            ModConfig cfg = ModConfig.get();
            int duration = cfg.no_interaction_stone_duration;
            try {
                cfg.no_interaction_stone_duration = 1;
                h.assertTrue(stone.isBlockNonApplicable(level, pos.below()), "nothing to seal");
                set(ctx, pos, Blocks.CHEST);
                set(ctx, pos.east(), Blocks.CHEST);
                h.assertEquals(InteractionResult.PASS, click(ctx, pos), "opens before");
                stone.useOnBlock(level, pos, 1, 0);
                h.assertEquals(InteractionResult.FAIL, click(ctx, pos), "sealed");
                h.assertEquals(InteractionResult.PASS, click(ctx, pos.below()), "the ground can still be used");
                h.assertEquals(InteractionResult.PASS, click(ctx, pos.east()), "the chest next to it opens");
                for (int y = 0; y < 2; y++)
                    StoneTests.set(ctx, pos.west().above(y), Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.HALF, y == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER));
                stone.useOnBlock(level, pos.west(), 1, 0);
                h.assertEquals(InteractionResult.FAIL, click(ctx, pos.west().above()), "both halves of a door");
                for (ChestType side : List.of(ChestType.LEFT, ChestType.RIGHT))
                    StoneTests.set(ctx, side == ChestType.LEFT ? pos.north(2) : pos.north(2).east(), Blocks.CHEST.defaultBlockState().setValue(ChestBlock.TYPE, side));
                stone.useOnBlock(level, pos.north(2), 1, 0);
                h.assertEquals(InteractionResult.FAIL, click(ctx, pos.north(2).east()), "both halves of a chest");
                h.assertTrue(SealedBlocks.isSealed(level, pos), "known as sealed");
                return TestResult.pass();
            } finally {
                cfg.no_interaction_stone_duration = duration;
            }
        });
    }

    private static InteractionResult click(TestContext ctx, BlockPos pos) {
        return UseBlockCallback.EVENT.invoker().interact(ctx.player(), ctx.level(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static TestResult testAsthma(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.ASTHMA);
            h.assertTrue(stone.isBlockNonApplicable(level, pos), "nothing burns");
            set(ctx, pos, Blocks.FIRE);
            set(ctx, pos.east(), Blocks.CAMPFIRE);
            StoneTests.set(ctx, pos.west(), Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true));
            stone.useOnBlock(level, pos.below(), 1, 0);
            h.assertTrue(level.getBlockState(pos).isAir(), "the fire on the block is out");
            h.assertTrue(level.getBlockState(pos.east()).getValue(BlockStateProperties.LIT), "one fire at a time");
            for (BlockPos lit : List.of(pos.east(), pos.west())) stone.useOnBlock(level, lit, 1, 0);
            h.assertFalse(level.getBlockState(pos.east()).getValue(BlockStateProperties.LIT), "the campfire too");
            h.assertFalse(level.getBlockState(pos.west()).getValue(BlockStateProperties.LIT), "and the candle");
            return TestResult.pass();
        });
    }

    private static TestResult testUnlit(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.ASTHMA);
            var copper = Blocks.COPPER_LANTERN;
            BlockState wall = Blocks.SOUL_WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.EAST);
            set(ctx, pos.west(), Blocks.STONE);

            // Allumé, éteint, puis ravivé au briquet.
            for (BlockState[] step : new BlockState[][]{
                    {Blocks.TORCH.defaultBlockState(), ModBlocks.UNLIT_TORCH.defaultBlockState(), Blocks.TORCH.defaultBlockState()},
                    {Blocks.SOUL_TORCH.defaultBlockState(), ModBlocks.UNLIT_TORCH.defaultBlockState(), Blocks.TORCH.defaultBlockState()},
                    {Blocks.COPPER_TORCH.defaultBlockState(), ModBlocks.UNLIT_TORCH.defaultBlockState(), Blocks.TORCH.defaultBlockState()},
                    {wall, ModBlocks.UNLIT_WALL_TORCH.withPropertiesOf(wall), Blocks.WALL_TORCH.withPropertiesOf(wall)},
                    {Blocks.LANTERN.defaultBlockState(), ModBlocks.UNLIT_LANTERN.defaultBlockState(), Blocks.LANTERN.defaultBlockState()},
                    {Blocks.SOUL_LANTERN.defaultBlockState(), ModBlocks.UNLIT_LANTERN.defaultBlockState(), Blocks.LANTERN.defaultBlockState()},
                    {copper.weathering().exposed().defaultBlockState(), unlitCopper(WeatherState.EXPOSED, false), copper.weathering().exposed().defaultBlockState()},
                    {copper.waxed().oxidized().defaultBlockState(), unlitCopper(WeatherState.OXIDIZED, true), copper.waxed().oxidized().defaultBlockState()}}) {
                StoneTests.set(ctx, pos, step[0]);
                h.assertFalse(stone.isBlockNonApplicable(level, pos), "it burns: " + step[0]);
                stone.useOnBlock(level, pos, 1, 0);
                h.assertEquals(step[1], level.getBlockState(pos), "smothered");
                h.assertEquals(0, step[1].getLightEmission(), "it gives no light");
                h.assertTrue(stone.isBlockNonApplicable(level, pos), "only once");
                ItemStack lighter = use(ctx, pos, Items.FLINT_AND_STEEL);
                h.assertEquals(step[2], level.getBlockState(pos), "lit again with a flint and steel");
                h.assertEquals(1, lighter.getDamageValue(), "which wears out");
            }

            for (Object[] step : new Object[][]{
                    {ModBlocks.UNLIT_LANTERN, Items.SOUL_TORCH, Blocks.SOUL_LANTERN}, {ModBlocks.UNLIT_LANTERN, Items.TORCH, Blocks.LANTERN},
                    {ModBlocks.UNLIT_LANTERN, Items.COPPER_TORCH, Blocks.LANTERN}, {ModBlocks.UNLIT_COPPER_LANTERN.weathering().unaffected(), Items.SOUL_TORCH, copper.weathering().unaffected()},
                    {ModBlocks.TORCH_STICK, Items.FLINT_AND_STEEL, Blocks.TORCH}}) {
                set(ctx, pos, (Block) step[0]);
                h.assertEquals(1, use(ctx, pos, (Item) step[1]).getCount(), "the flame is not used up");
                h.assertEquals(step[2], at(ctx, pos), step[0] + " lit with " + step[1]);
            }

            List<Block> unlitBlocks = new ArrayList<>(ModBlocks.UNLIT_COPPER_LANTERN.asList());
            unlitBlocks.addAll(List.of(ModBlocks.TORCH_STICK, ModBlocks.TORCH_STICK_WALL, ModBlocks.UNLIT_TORCH, ModBlocks.UNLIT_WALL_TORCH, ModBlocks.UNLIT_LANTERN));
            for (Block unlit : unlitBlocks)
                h.assertTrue(Block.getDrops(unlit.defaultBlockState(), level, pos, null, ctx.player(), ItemStack.EMPTY).getFirst().is(unlit.asItem()), unlit + " drops itself");
            return TestResult.pass();
        }));
    }

    private static TestResult testDrownedTorch(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            collect(ctx, pos); // D'autres tests laissent des objets au sol.
            for (Block torch : List.of(Blocks.TORCH, Blocks.SOUL_TORCH, Blocks.COPPER_TORCH)) {
                set(ctx, pos, torch);
                set(ctx, pos.above(), Blocks.WATER);
                level.getFluidState(pos.above()).tick(level, pos.above(), level.getBlockState(pos.above()));
                h.assertEquals(ModBlocks.UNLIT_TORCH.defaultBlockState(), level.getBlockState(pos), "flowing water puts it out: " + torch);
                set(ctx, pos.above(), Blocks.AIR);

                set(ctx, pos, torch);
                ((BucketItem) Items.WATER_BUCKET).emptyContents(null, level, pos, null);
                h.assertEquals(ModBlocks.UNLIT_TORCH.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true), level.getBlockState(pos), "and so does a bucket: " + torch);
                use(ctx, pos, Items.FLINT_AND_STEEL);
                h.assertTrue(at(ctx, pos) == ModBlocks.UNLIT_TORCH, "it cannot be lit under water");
                set(ctx, pos, Blocks.AIR);
            }
            h.assertEquals(0, collect(ctx, pos)[0], "nothing broke");

            set(ctx, pos, Blocks.REDSTONE_TORCH);
            set(ctx, pos.above(), Blocks.WATER);
            level.getFluidState(pos.above()).tick(level, pos.above(), level.getBlockState(pos.above()));
            h.assertTrue(at(ctx, pos) == Blocks.WATER, "a redstone torch still breaks");
            set(ctx, pos.above(), Blocks.AIR);
            set(ctx, pos, Blocks.AIR);
            collect(ctx, pos);
            return TestResult.pass();
        }));
    }

    private static BlockState unlitCopper(WeatherState oxidation, boolean waxed) {
        return (waxed ? ModBlocks.UNLIT_COPPER_LANTERN.waxed() : ModBlocks.UNLIT_COPPER_LANTERN.weathering()).pick(oxidation).defaultBlockState();
    }

    /** Éteinte, une lanterne de cuivre reste du cuivre : hache, rayon de miel, foudre, temps qui passe et pierres. */
    private static TestResult testUnlitCopper(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            BlockState hanging = unlitCopper(WeatherState.WEATHERED, false).setValue(LanternBlock.HANGING, true);
            set(ctx, pos.above(), Blocks.STONE);
            StoneTests.set(ctx, pos, hanging);
            use(ctx, pos, Items.HONEYCOMB);
            h.assertEquals(unlitCopper(WeatherState.WEATHERED, true).setValue(LanternBlock.HANGING, true), level.getBlockState(pos), "a honeycomb waxes it");
            use(ctx, pos, Items.IRON_AXE);
            h.assertEquals(hanging, level.getBlockState(pos), "an axe takes the wax off first");
            use(ctx, pos, Items.IRON_AXE);
            h.assertEquals(unlitCopper(WeatherState.EXPOSED, false).setValue(LanternBlock.HANGING, true), level.getBlockState(pos), "then one stage of oxidation");
            use(ctx, pos, ModItems.OXYDATION);
            h.assertEquals(hanging, level.getBlockState(pos), "an oxidation fragment puts it back");
            StoneTests.stone(ctx, ModEffects.SENESCENCE).useOnBlock(level, pos, 1, 0);
            h.assertTrue(at(ctx, pos) == ModBlocks.UNLIT_COPPER_LANTERN.weathering().oxidized(), "senescence oxidizes it");
            StoneTests.stone(ctx, ModEffects.REJUVENATION).useOnBlock(level, pos, 1, 0);
            h.assertEquals(hanging, level.getBlockState(pos), "rejuvenation cleans it");
            set(ctx, pos.above(), Blocks.AIR);

            BlockState fresh = unlitCopper(WeatherState.UNAFFECTED, false);
            StoneTests.set(ctx, pos, fresh);
            for (int i = 0; i < 5000 && level.getBlockState(pos) == fresh; i++) fresh.randomTick(level, pos, level.getRandom());
            h.assertEquals(unlitCopper(WeatherState.EXPOSED, false), level.getBlockState(pos), "time oxidizes it");
            h.assertFalse(unlitCopper(WeatherState.OXIDIZED, false).isRandomlyTicking() || unlitCopper(WeatherState.EXPOSED, true).isRandomlyTicking(), "not beyond the last stage, nor under wax");
            collect(ctx, pos);
            return TestResult.pass();
        }));
    }

    /** Clic droit sur le bloc avec cet objet, rendu ensuite. */
    private static ItemStack use(TestContext ctx, BlockPos pos, Item item) {
        ctx.player().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        fill(ctx.player(), pos);
        ItemStack used = ctx.player().getMainHandItem();
        ctx.player().setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        return used;
    }

    private static TestResult testBrainwashing(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.BRAINWASHING);
            set(ctx, pos, Blocks.LECTERN);
            h.assertTrue(stone.isBlockNonApplicable(level, pos), "nobody works here");
            Villager villager = h.spawnEntity(EntityTypes.VILLAGER, Vec3.ZERO);
            try {
                villager.setVillagerData(villager.getVillagerData().withProfession(level.registryAccess(), VillagerProfession.LIBRARIAN).withLevel(3));
                villager.getBrain().setMemory(MemoryModuleType.JOB_SITE, GlobalPos.of(level.dimension(), pos));
                MerchantOffers old = new MerchantOffers();
                villager.setOffers(old);
                h.assertFalse(stone.isBlockNonApplicable(level, pos), "a librarian works here");
                stone.useOnBlock(level, pos, 1, 0);
                h.assertTrue(villager.getOffers() != old && villager.getOffers().size() > 3, "trades of three levels: " + villager.getOffers().size());
                h.assertEquals(3, villager.getVillagerData().level(), "same level");
                return TestResult.pass();
            } finally {
                villager.discard();
            }
        });
    }

    private static TestResult testZombies(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            TerrainEffect stone = StoneTests.stone(ctx, ModEffects.ZOMBIE_CONTAGION);
            Difficulty difficulty = level.getDifficulty();
            AABB area = new AABB(pos).inflate(3);
            try {
                level.getServer().setDifficulty(Difficulty.PEACEFUL, true);
                h.assertTrue(stone.isBlockNonApplicable(level, pos.below()), "nothing in Peaceful");
                level.getServer().setDifficulty(Difficulty.NORMAL, true);
                set(ctx, pos.east(3), Blocks.STONE);
                h.assertTrue(stone.isBlockNonApplicable(level, pos.east(3)), "not from stone");
                stone.useOnBlock(level, pos.below(), 1, 0);
                h.assertEquals(1, level.getEntitiesOfClass(Zombie.class, area).size(), "one zombie");
                level.getEntitiesOfClass(Zombie.class, area).forEach(Zombie::discard);
                set(ctx, pos.below(), Blocks.SAND);
                stone.useOnBlock(level, pos.below(), 1, 0);
                h.assertEquals(1, level.getEntitiesOfClass(Husk.class, area).size(), "a husk from the sand");
                return TestResult.pass();
            } finally {
                level.getEntitiesOfClass(Zombie.class, area).forEach(Zombie::discard);
                level.getServer().setDifficulty(difficulty, true);
            }
        });
    }
}
