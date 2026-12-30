package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.block.custom.MiasmaticResidueBlock;
import com.matibi.potionsnrituals.block.custom.spectral.SpectralBlockEntity;
import com.matibi.potionsnrituals.block.custom.StalagmiteBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestHelper;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.MagnetBlocks;
import com.matibi.potionsnrituals.effect.helper.RedstoneAura;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.recipe.AlchemicalStoneRecipe;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Ce que les pierres alchimiques font au terrain. */
public final class StoneTests {

    static {
        TestRegistry.register("purification_stone_cleans_the_ground", StoneTests::testPurification);
        TestRegistry.register("rejuvenation_stone_repairs_blocks", StoneTests::testRejuvenation);
        TestRegistry.register("glowing_stone_lights_a_block", StoneTests::testGlowing);
        TestRegistry.register("masking_stone_opens_a_wall", StoneTests::testMasking);
        TestRegistry.registerAsync("activation_stone_powers_a_block", StoneTests::testActivation);
        TestRegistry.register("magnetism_stone_attracts_items", StoneTests::testMagnetism);
        TestRegistry.register("timed_stones_tell_their_duration", StoneTests::testDurations);
        TestRegistry.register("zeus_stone_strikes_the_block", StoneTests::testZeus);
        TestRegistry.register("thorns_stone_raises_stalagmites", StoneTests::testThorns);
        TestRegistry.register("unstable_stone_primes_a_block", StoneTests::testUnstable);
        TestRegistry.register("dispenser_uses_stones", StoneTests::testDispenser);
        TestRegistry.register("freezing_stone_aims_at_water", StoneTests::testAimAtWater);
        TestRegistry.register("hydrophobia_stone_absorbs_water", StoneTests::testHydrophobia);
    }

    static TerrainEffect stone(TestContext ctx, Holder<MobEffect> effect) {
        TerrainEffect stone = TerrainEffect.of(effect);
        ctx.helper().assertTrue(stone != null, effect.getRegisteredName() + " has a stone");
        return stone;
    }

    static void set(TestContext ctx, BlockPos pos, BlockState state) {
        ctx.level().setBlock(pos, state, Block.UPDATE_CLIENTS);
    }

    private static TestResult testPurification(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = stone(ctx, ModEffects.PURIFICATION);
            BlockPos ground = pos.below();
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, ground), "clean ground keeps the stone");

            set(ctx, ground, Blocks.COARSE_DIRT.defaultBlockState());
            set(ctx, pos, ModBlocks.MIASMATIC_RESIDUE.defaultBlockState().setValue(MiasmaticResidueBlock.LAYERS, 8));
            set(ctx, ground.east(), Blocks.COARSE_DIRT.defaultBlockState());
            set(ctx, pos.east(), Blocks.STONE.defaultBlockState());
            stone.useOnBlock(level, ground, 1, 0);
            ctx.helper().assertTrue(level.getBlockState(pos).isAir(), "the deposit is gone");
            ctx.helper().assertTrue(level.getBlockState(ground).is(Blocks.COARSE_DIRT), "the deposit first, the soil needs another stone");
            stone.useOnBlock(level, ground, 1, 0);
            ctx.helper().assertTrue(level.getBlockState(ground).is(Blocks.GRASS_BLOCK), "then the soil is green again");
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, ground.east()), "no grass under a solid block");
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, ground), "nothing is left to clean");
            return TestResult.pass();
        });
    }

    private static TestResult testRejuvenation(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = stone(ctx, ModEffects.REJUVENATION);
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, pos.below()), "nothing is worn");
            Block[] worn = {Blocks.GRAVEL, Blocks.COBBLESTONE, Blocks.CRACKED_STONE_BRICKS, Blocks.SAND};
            Block[] repaired = {Blocks.COBBLESTONE, Blocks.STONE, Blocks.STONE_BRICKS, Blocks.SAND};
            for (int i = 0; i < worn.length; i++) set(ctx, pos.offset(i - 2, 0, 1), worn[i].defaultBlockState());
            BlockState copper = Blocks.LIGHTNING_ROD.weathering().unaffected().defaultBlockState();
            set(ctx, pos, copper);
            stone(ctx, ModEffects.SENESCENCE).useOnBlock(level, pos, 1, 0);
            ctx.helper().assertFalse(level.getBlockState(pos).equals(copper), "Senescence oxidizes the rod");

            stone.useOnBlock(level, pos, 1, 0);
            ctx.helper().assertEquals(copper, level.getBlockState(pos), "Rejuvenation undoes it");
            for (int i = 0; i < worn.length; i++) {
                stone.useOnBlock(level, pos.offset(i - 2, 0, 1), 1, 0);
                ctx.helper().assertTrue(level.getBlockState(pos.offset(i - 2, 0, 1)).is(repaired[i]), worn[i] + " becomes " + repaired[i]);
            }
            return TestResult.pass();
        });
    }

    private static TestResult testGlowing(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = stone(ctx, MobEffects.GLOWING);
            set(ctx, pos, Blocks.STONE.defaultBlockState());
            set(ctx, pos.north(), Blocks.WATER.defaultBlockState());
            stone.useOnBlock(level, pos, 1, 0);
            ctx.helper().assertEquals(15, level.getBlockState(pos.above()).getLightEmission(), "light above");
            ctx.helper().assertTrue(level.getBlockState(pos.north()).getValue(LightBlock.WATERLOGGED), "the water stays");
            ctx.helper().assertTrue(level.getBlockState(pos.below()).is(Blocks.GRASS_BLOCK), "its neighbour is untouched");
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, pos), "already lit");

            level.setBlockAndUpdate(pos.above(2), Blocks.STONE.defaultBlockState());
            ctx.helper().assertTrue(level.getBlockState(pos.above()).is(ModBlocks.STONE_GLOW), "another neighbour changes nothing");
            level.removeBlock(pos, false);
            ctx.helper().assertTrue(level.getBlockState(pos.above()).isAir(), "no block, no light");
            ctx.helper().assertTrue(level.getBlockState(pos.north()).is(Blocks.WATER), "the water comes back");
            return TestResult.pass();
        });
    }

    private static TestResult testMasking(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = stone(ctx, ModEffects.MASKING);
            // Mur de 3 d'épaisseur vers le sud, touché sur sa face nord.
            for (BlockPos wall : BlockPos.betweenClosed(pos.offset(-2, 0, 0), pos.offset(2, 2, 2)))
                set(ctx, wall, Blocks.STONE.defaultBlockState());
            BlockPos hit = pos.above(), chest = pos.east(), torch = hit.north(), stairs = hit.south();
            BlockState turned = Blocks.OAK_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.WEST);
            set(ctx, chest, Blocks.CHEST.defaultBlockState());
            set(ctx, torch, Blocks.WALL_TORCH.defaultBlockState().setValue(WallTorchBlock.FACING, Direction.NORTH));
            set(ctx, stairs, turned);
            set(ctx, pos.above(3), Blocks.SAND.defaultBlockState());
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, chest), "a chest keeps the stone");

            stone.useOnBlock(level, null, hit, Direction.NORTH, 1, 0);
            ctx.helper().assertTrue(level.getBlockState(hit).is(ModBlocks.SPECTRAL), "the block lets you through");
            ctx.helper().assertTrue(level.getBlockState(stairs).equals(turned), "the one behind stays");
            for (BlockPos opened : List.of(stairs, pos)) stone.useOnBlock(level, null, opened, Direction.NORTH, 1, 0);
            ctx.helper().assertTrue(level.getBlockState(chest).is(Blocks.CHEST), "a chest stays");
            ctx.helper().assertTrue(level.getBlockState(pos.offset(2, 1, 0)).is(Blocks.STONE), "out of range");
            level.updateNeighborsAt(hit, Blocks.STONE);
            level.getBlockState(torch).updateNeighbourShapes(level, torch, Block.UPDATE_ALL);
            ctx.helper().assertTrue(level.getBlockState(torch).is(Blocks.WALL_TORCH), "the torch holds on");
            ctx.helper().assertTrue(level.getBlockState(pos.above(3)).is(Blocks.SAND), "the sand holds on");

            BlockEntity saved = BlockEntity.loadStatic(stairs, level.getBlockState(stairs),
                    level.getBlockEntity(stairs).saveWithFullMetadata(level.registryAccess()), level.registryAccess());
            ctx.helper().assertTrue(saved instanceof SpectralBlockEntity spectral && spectral.original().equals(turned), "the block survives a save");

            Cow cow = ctx.helper().spawnLiving(EntityTypes.COW, Vec3.atBottomCenterOf(pos).subtract(ctx.player().position()));
            close(ctx, pos);
            ctx.helper().assertTrue(level.getBlockState(pos).is(ModBlocks.SPECTRAL), "the wall waits for the cow");
            cow.discard();
            for (BlockPos wall : BlockPos.betweenClosed(pos.offset(-2, 0, 0), pos.offset(2, 2, 2))) close(ctx, wall);
            ctx.helper().assertTrue(level.getBlockState(pos).is(Blocks.STONE), "then closes");
            ctx.helper().assertEquals(turned, level.getBlockState(stairs), "the stairs still face west");
            return TestResult.pass();
        });
    }

    private static void close(TestContext ctx, BlockPos pos) {
        BlockState state = ctx.level().getBlockState(pos);
        if (state.is(ModBlocks.SPECTRAL)) state.tick(ctx.level(), pos, ctx.level().getRandom());
    }

    private static void testActivation(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        ServerLevel level = ctx.level();
        BlockPos block = helper.player().blockPosition().above(5).immutable(), lamp = block.east();
        ModConfig cfg = ModConfig.get();
        int before = cfg.activation_stone_duration;
        BlockState oldBlock = level.getBlockState(block), oldLamp = level.getBlockState(lamp);
        level.setBlockAndUpdate(block, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
        cfg.activation_stone_duration = 6;
        stone(ctx, ModEffects.ACTIVATION).useOnBlock(level, block, 1, 0);
        cfg.activation_stone_duration = before;
        boolean lit = level.getBlockState(lamp).getValue(BlockStateProperties.LIT);
        helper.waitTicks(16, () -> {
            boolean stillLit = level.getBlockState(lamp).getValue(BlockStateProperties.LIT);
            boolean stillPowered = RedstoneAura.isPowered(level, block);
            level.setBlockAndUpdate(lamp, oldLamp);
            level.setBlockAndUpdate(block, oldBlock);
            helper.assertTrue(lit, "the lamp next to the block lights up");
            helper.assertFalse(stillLit || stillPowered, "and goes out afterwards");
            cb.accept(TestResult.pass());
        });
    }

    private static TestResult testMagnetism(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TestHelper h = ctx.helper();
            ModConfig cfg = ModConfig.get();
            TerrainEffect stone = stone(ctx, ModEffects.MAGNETISM);
            int duration = cfg.magnetism_stone_duration;
            float range = cfg.magnetism_stone_range, perLevel = cfg.magnetism_stone_range_per_level;
            BlockPos magnet = pos.east(2);
            set(ctx, magnet, Blocks.STONE.defaultBlockState());
            Vec3 start = Vec3.atBottomCenterOf(pos.west(2));
            ItemEntity item = new ItemEntity(level, start.x, start.y, start.z, new ItemStack(Items.APPLE), 0.0, 0.0, 0.0);
            level.addFreshEntity(item);
            try {
                h.assertTrue(stone.isBlockNonApplicable(level, magnet.above()), "air keeps the stone");
                cfg.magnetism_stone_duration = 60;
                cfg.magnetism_stone_range = 2;
                cfg.magnetism_stone_range_per_level = 3;
                stone.useOnBlock(level, magnet, 1, 0);
                run(level, item, 20);
                h.assertTrue(item.position().distanceTo(start) < 0.1, "too far for a normal stone");

                stone.useOnBlock(level, magnet, 1, 1);
                h.assertFalse(MagnetBlocks.isMagnet(level, magnet.west()), "strong: still a single block");
                run(level, item, 59);
                h.assertTrue(MagnetBlocks.isMagnet(level, magnet), "the new stone gives its whole time");
                h.assertEquals(magnet.above(), item.blockPosition(), "a strong one brings it on top of the block");
                run(level, item, 2);
                h.assertFalse(MagnetBlocks.isMagnet(level, magnet), "then it stops");

                set(ctx, magnet, Blocks.HOPPER.defaultBlockState());
                for (Vec3 from : List.of(start, Vec3.atBottomCenterOf(magnet.north()), Vec3.atBottomCenterOf(magnet.south(2).east()))) {
                    ItemEntity dropped = new ItemEntity(level, from.x, from.y, from.z, new ItemStack(Items.APPLE), 0.0, 0.0, 0.0);
                    level.addFreshEntity(dropped);
                    stone.useOnBlock(level, magnet, 1, 1);
                    for (int tick = 0; tick < 59 && !dropped.isRemoved(); tick++) run(level, dropped, 1);
                    boolean collected = dropped.isRemoved();
                    dropped.discard();
                    h.assertTrue(collected, "an item from " + from + " goes round the rim of a hopper, which takes it: " + dropped.position());
                }

                stone.useOnBlock(level, magnet, 1, 0);
                set(ctx, magnet, Blocks.AIR.defaultBlockState());
                run(level, item, 1);
                h.assertFalse(MagnetBlocks.isMagnet(level, magnet), "breaking the block frees the items");
                return TestResult.pass();
            } finally {
                item.discard();
                cfg.magnetism_stone_duration = duration;
                cfg.magnetism_stone_range = range;
                cfg.magnetism_stone_range_per_level = perLevel;
            }
        });
    }

    private static void run(ServerLevel level, ItemEntity item, int ticks) {
        for (int i = 0; i < ticks; i++) {
            item.tick();
            MagnetBlocks.tick(level);
        }
    }

    private static TestResult testDurations(TestContext ctx) {
        ModConfig cfg = ModConfig.get();
        Map<Holder<MobEffect>, Integer> timed = Map.of(
                ModEffects.ACTIVATION, cfg.activation_stone_duration, ModEffects.MASKING, cfg.masking_passage_duration,
                ModEffects.THORNS, cfg.thorns_stone_duration, ModEffects.CLUMSINESS, cfg.clumsiness_stone_duration,
                ModEffects.SHORT_COOLDOWN, cfg.short_cooldown_stone_duration, ModEffects.LONG_COOLDOWN, cfg.long_cooldown_stone_duration,
                ModEffects.NO_INTERACTION, cfg.no_interaction_stone_duration, ModEffects.MAGNETISM, cfg.magnetism_stone_duration);
        for (AlchemicalStone stone : ModAlchemicalStone.ALCHEMICAL_STONE_REGISTRY)
            ctx.helper().assertEquals(timed.getOrDefault(stone.effect(), 0), stone(ctx, stone.effect()).durationOnBlock(), stone.id() + ": duration shown");
        return TestResult.pass();
    }

    private static TestResult testZeus(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            stone(ctx, ModEffects.ZEUS_BENEDICTION).useOnBlock(level, ctx.player(), pos.below(), Direction.UP, 1, 0);
            ctx.helper().assertTrue(bolts(level, pos).isEmpty(), "time to step back");
            for (int tick = 0; tick <= ModConfig.get().zeus_stone_delay; tick++) TickManager.flush(ctx.server());
            List<LightningBolt> bolts = bolts(level, pos);
            bolts.forEach(LightningBolt::discard);
            ctx.helper().assertEquals(1, bolts.size(), "one bolt");
            ctx.helper().assertEquals(Vec3.atBottomCenterOf(pos), bolts.getFirst().position(), "on top of the block, where a rod catches it");
            return TestResult.pass();
        });
    }

    private static List<LightningBolt> bolts(ServerLevel level, BlockPos pos) {
        return level.getEntitiesOfClass(LightningBolt.class, new AABB(pos).inflate(2));
    }

    private static TestResult testThorns(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = stone(ctx, ModEffects.THORNS);
            set(ctx, pos.east(), Blocks.SHORT_GRASS.defaultBlockState());
            set(ctx, pos.west(), Blocks.WATER.defaultBlockState());
            set(ctx, pos.north(), Blocks.STONE.defaultBlockState());
            stone.useOnBlock(level, pos.below(), 1, 0);
            ctx.helper().assertFalse(level.getBlockState(pos).getValue(StalagmiteBlock.TIP), "two blocks high in the middle");
            ctx.helper().assertTrue(level.getBlockState(pos.above()).getValue(StalagmiteBlock.TIP), "with a tip");
            ctx.helper().assertTrue(level.getBlockState(pos.south()).isAir(), "one stalagmite for one stone");
            ctx.helper().assertTrue(level.getBlockTicks().hasScheduledTick(pos, ModBlocks.STALAGMITE), "it will crumble by itself");
            level.getBlockState(pos).tick(level, pos, level.getRandom());
            ctx.helper().assertTrue(level.getBlockState(pos).isAir(), "and leaves nothing");

            stone.useOnBlock(level, pos.below(), 1, 1);
            ctx.helper().assertTrue(level.getBlockState(pos.south()).getValue(StalagmiteBlock.STRONG), "a strong stone raises more around");
            ctx.helper().assertTrue(level.getBlockState(pos.east()).is(ModBlocks.STALAGMITE), "through the grass");
            ctx.helper().assertTrue(level.getBlockState(pos.west()).is(Blocks.WATER), "not in water");
            ctx.helper().assertTrue(level.getBlockState(pos.north().above()).is(ModBlocks.STALAGMITE), "each column has its own height");
            ctx.helper().assertTrue(level.getBlockState(pos.offset(2, 0, 0)).isAir(), "out of range");
            return TestResult.pass();
        });
    }

    private static TestResult testUnstable(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = stone(ctx, ModEffects.UNSTABLE);
            for (Block refused : List.of(Blocks.CHEST, Blocks.OBSIDIAN, Blocks.BEDROCK)) {
                set(ctx, pos, refused.defaultBlockState());
                ctx.helper().assertTrue(stone.isBlockNonApplicable(level, pos), refused + " keeps the stone");
            }
            // À l'établi, sans le risque du chaudron qui explose.
            List<ItemStack> grid = new ArrayList<>(Collections.nCopies(9, new ItemStack(ModItems.ALCHEMICAL_STONE)));
            grid.set(4, PotionContents.createItemStack(Items.POTION, ModPotions.STRONG_UNSTABLE));
            ctx.helper().assertTrue(ItemStack.matches(AlchemicalStone.getItemStack(ModEffects.UNSTABLE, 1, 8),
                    new AlchemicalStoneRecipe().assemble(CraftingInput.of(3, 3, grid))), "eight stones from the crafting table");

            BlockState bookshelf = Blocks.BOOKSHELF.defaultBlockState();
            set(ctx, pos, bookshelf);
            ctx.helper().assertFalse(stone.isBlockNonApplicable(level, pos), "a bookshelf is fine");
            stone.useOnBlock(level, ctx.player(), pos, Direction.UP, 1, 0);
            List<PrimedTnt> tnt = level.getEntitiesOfClass(PrimedTnt.class, new AABB(pos).inflate(1));
            tnt.forEach(PrimedTnt::discard);
            ctx.helper().assertTrue(level.getBlockState(pos).isAir(), "the block is gone");
            ctx.helper().assertEquals(1, tnt.size(), "one lit TNT");
            ctx.helper().assertEquals(bookshelf, tnt.getFirst().getBlockState(), "it looks like the block");
            ctx.helper().assertEquals(ModConfig.get().unstable_stone_fuse, tnt.getFirst().getFuse(), "its fuse");
            ctx.helper().assertEquals(ctx.player(), tnt.getFirst().getOwner(), "its owner");
            return TestResult.pass();
        });
    }

    private static TestResult testDispenser(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            BlockPos target = pos.east();
            level.setBlockAndUpdate(pos, Blocks.DISPENSER.defaultBlockState().setValue(DispenserBlock.FACING, Direction.EAST));
            DispenserBlockEntity dispenser = (DispenserBlockEntity) level.getBlockEntity(pos);
            ItemStack gold = AlchemicalStone.getItemStack(ModEffects.ALCHEMIST, 0, 3);

            ctx.helper().assertEquals(3, dispense(ctx, dispenser, gold), "nothing in front, the stone is kept");
            set(ctx, target, Blocks.COAL_BLOCK.defaultBlockState());
            ctx.helper().assertEquals(2, dispense(ctx, dispenser, gold), "one stone used");
            ctx.helper().assertTrue(level.getBlockState(target).is(Blocks.GOLD_BLOCK), "on the block in front");
            ctx.helper().assertEquals(1, dispense(ctx, dispenser, AlchemicalStone.getItemStack(ModEffects.RESURRECTION, 0)), "Resurrection needs a player");

            for (BlockPos wall : BlockPos.betweenClosed(target.offset(0, 0, -1), target.offset(2, 2, 1))) set(ctx, wall, Blocks.STONE.defaultBlockState());
            ctx.helper().assertEquals(0, dispense(ctx, dispenser, AlchemicalStone.getItemStack(ModEffects.MASKING, 0)), "a passage");
            ctx.helper().assertTrue(level.getBlockState(target).is(ModBlocks.SPECTRAL), "in front of the dispenser");
            ctx.helper().assertTrue(level.getBlockState(pos).is(Blocks.DISPENSER), "which stays");

            ctx.helper().assertEquals(0, dispense(ctx, dispenser, new ItemStack(ModItems.ALCHEMICAL_STONE)), "an empty stone is thrown");
            List<ItemEntity> thrown = level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(3), item -> item.getItem().is(ModItems.ALCHEMICAL_STONE));
            thrown.forEach(ItemEntity::discard);
            ctx.helper().assertEquals(1, thrown.size(), "as an item");
            dispenser.clearContent();
            return TestResult.pass();
        });
    }

    /** Déclenche le distributeur comme la redstone, et rend le nombre de pierres qu'il lui reste. */
    private static int dispense(TestContext ctx, DispenserBlockEntity dispenser, ItemStack stones) {
        dispenser.setItem(0, stones.copyWithCount(dispenser.getItem(0).isEmpty() || !ItemStack.isSameItemSameComponents(dispenser.getItem(0), stones)
                ? stones.getCount() : dispenser.getItem(0).getCount()));
        dispenser.getBlockState().tick(ctx.level(), dispenser.getBlockPos(), ctx.level().getRandom());
        return dispenser.getItem(0).getCount();
    }

    private static TestResult testAimAtWater(TestContext ctx) {
        ServerPlayer player = ctx.player();
        Vec3 origin = player.position();
        float yaw = player.getYRot(), pitch = player.getXRot();
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            BlockPos pool = pos.east(2).below();
            BlockHitResult ground = new BlockHitResult(Vec3.atCenterOf(pos.north(2).below()), Direction.UP, pos.north(2).below(), false);
            ItemStack frost = AlchemicalStone.getItemStack(MobEffects.FREEZING, 0, 2);
            ItemStack gauntlet = new ItemStack(ModItems.GAUNTLET);
            gauntlet.set(DataComponents.POTION_CONTENTS, frost.get(DataComponents.POTION_CONTENTS));
            try {
                ctx.helper().setPlayerPos(pos);
                player.lookAt(EntityAnchorArgument.Anchor.EYES, Vec3.atCenterOf(pool).add(0, 0.3, 0));

                ctx.helper().assertTrue(freezes(ctx, pool, frost, null), "in sight, no block clicked");
                ctx.helper().assertTrue(freezes(ctx, pool, frost, ground), "rather than the block clicked behind");
                ctx.helper().assertTrue(frost.isEmpty(), "one stone each time");
                ctx.helper().assertTrue(freezes(ctx, pool, gauntlet, null), "with the gauntlet too");
                ctx.helper().assertFalse(freezes(ctx, pool, AlchemicalStone.getItemStack(ModEffects.ACID, 0), null), "other stones do not aim at water");

                ItemStack kept = AlchemicalStone.getItemStack(MobEffects.FREEZING, 0);
                player.lookAt(EntityAnchorArgument.Anchor.EYES, player.getEyePosition().add(0, 5, 0));
                ctx.helper().assertFalse(freezes(ctx, pool, kept, null), "not in sight");
                ctx.helper().assertEquals(1, kept.getCount(), "the stone is kept");
                return TestResult.pass();
            } finally {
                player.getCooldowns().removeCooldown(BuiltInRegistries.ITEM.getKey(ModItems.GAUNTLET));
                ctx.helper().setPlayerPos(origin);
                player.setYRot(yaw);
                player.setXRot(pitch);
            }
        }));
    }

    /** Remplit le bassin, utilise l'objet (dans le vide si rien n'est touché) et dit si l'eau a gelé. */
    private static boolean freezes(TestContext ctx, BlockPos pool, ItemStack stack, @Nullable BlockHitResult touched) {
        set(ctx, pool, Blocks.WATER.defaultBlockState());
        ctx.player().setItemInHand(InteractionHand.MAIN_HAND, stack);
        if (touched == null) stack.use(ctx.level(), ctx.player(), InteractionHand.MAIN_HAND);
        else stack.useOn(new UseOnContext(ctx.player(), InteractionHand.MAIN_HAND, touched));
        return ctx.level().getBlockState(pool).is(Blocks.ICE);
    }

    private static TestResult testHydrophobia(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = stone(ctx, ModEffects.HYDROPHOBIA);
            ctx.helper().assertTrue(stone.targetWater(), "aims at water");
            ctx.helper().assertTrue(stone.refuses(level, null, pos.below(), 0), "nothing to absorb on dry land");

            BlockPos far = pos.west(3);
            for (BlockPos pool : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1))) set(ctx, pool, Blocks.WATER.defaultBlockState());
            set(ctx, pos.east(), Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true));
            set(ctx, pos.north(), Blocks.SEAGRASS.defaultBlockState());
            set(ctx, far, Blocks.WATER.defaultBlockState());
            ctx.helper().assertFalse(stone.refuses(level, null, pos.below(), 0), "water next to the block");
            stone.useOnBlock(level, pos, 1, 0);
            level.getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(4)).forEach(ItemEntity::discard);
            for (BlockPos pool : BlockPos.betweenClosed(pos.offset(-1, 0, -1), pos.offset(1, 0, 1)))
                ctx.helper().assertTrue(level.getFluidState(pool).isEmpty(), "the pool is dry");
            ctx.helper().assertTrue(level.getBlockState(pos.east()).is(Blocks.CHEST), "the chest stays");
            ctx.helper().assertTrue(level.getBlockState(far).is(Blocks.WATER), "other water is not reached");
            return TestResult.pass();
        });
    }
}
