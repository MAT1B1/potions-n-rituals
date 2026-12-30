package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestHelper;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.helper.ActiveEffectHandler;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

/** Bénédiction de Chronos : rien ne bouge ni ne change dans la bulle, et tout reprend après elle. */
public final class ChronosTests {
    private static final int TICKS = 30;
    /** Quelqu'un d'autre a arrêté le temps : le joueur du test est alors figé comme le reste. */
    private static final UUID SOMEONE = new UUID(7, 7);

    static {
        TestRegistry.registerAsync("chronos_stops_every_entity", ChronosTests::testFreeze);
        TestRegistry.registerAsync("chronos_nothing_can_be_hurt", ChronosTests::testUntouchable);
        TestRegistry.registerAsync("chronos_blocks_cannot_change", ChronosTests::testBlocks);
        TestRegistry.registerAsync("chronos_mechanisms_wait", ChronosTests::testMechanisms);
        TestRegistry.registerAsync("chronos_outside_changes_catch_up", ChronosTests::testCatchUp);
        TestRegistry.register("chronos_spares_caster_bosses_mounts_and_own_shots", ChronosTests::testSpared);
        TestRegistry.register("chronos_cooldowns", ChronosTests::testCooldowns);
    }

    private ChronosTests() {}

    private static boolean frozen(Entity entity) {
        return entity.level().tickRateManager().isEntityFrozen(entity);
    }

    /** Loin du sol : tout ce qui n'est pas figé tombe. */
    private static Vec3 high(TestContext ctx) {
        return ctx.player().position().add(0, 30, 0);
    }

    private static void open(TestContext ctx, int ticks) {
        TimeBubbles.open(ctx.level(), ctx.player().getUUID(), high(ctx), 8, ticks);
    }

    /** Une erreur levée plus tard n'est plus rattrapée par la commande : elle devient ici un échec du test. */
    private static void finish(Consumer<TestResult> cb, Runnable cleanup, Runnable checks) {
        TestResult result = TestResult.pass();
        try {
            checks.run();
        } catch (TestHelper.TestAssertionError error) {
            result = TestResult.fail(error.getMessage());
        }
        cleanup.run();
        cb.accept(result);
    }

    /** Une dalle vide en l'air, rendue telle qu'elle était à la fin. */
    private static Runnable clear(ServerLevel level, BlockPos center) {
        List<BlockPos> zone = BlockPos.betweenClosedStream(center.offset(-12, -2, -3), center.offset(12, 3, 3)).map(BlockPos::immutable).toList();
        List<BlockState> before = zone.stream().map(level::getBlockState).toList();
        Runnable wipe = () -> zone.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS));
        wipe.run();
        return () -> {
            wipe.run();
            for (int i = 0; i < zone.size(); i++) level.setBlock(zone.get(i), before.get(i), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        };
    }

    private static void testFreeze(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper h = ctx.helper();
        var pig = h.spawnEntity(EntityTypes.PIG, new Vec3(3, 30, 0));
        var far = h.spawnEntity(EntityTypes.PIG, new Vec3(12, 30, 0));
        var arrow = h.spawnEntity(EntityTypes.ARROW, new Vec3(0, 30, 3));
        var tnt = h.spawnEntity(EntityTypes.TNT, new Vec3(-3, 30, 0));
        var sand = h.spawnEntity(EntityTypes.FALLING_BLOCK, new Vec3(-3, 30, 3));
        List<Entity> all = List.of(pig, far, arrow, tnt, sand);
        arrow.setDeltaMovement(0, 0, -0.5);
        double pigY = pig.getY(), farY = far.getY();
        Vec3 arrowAt = arrow.position(), sandAt = sand.position();
        int fuse = tnt.getFuse();
        open(ctx, TICKS);

        h.waitTicks(TICKS / 2, () -> {
            double pigLater = pig.getY(), farLater = far.getY();
            Vec3 arrowLater = arrow.position(), sandLater = sand.position();
            int fuseLater = tnt.getFuse();
            h.waitTicks(TICKS, () -> finish(cb, () -> all.forEach(Entity::discard), () -> {
                h.assertEquals(pigY, pigLater, "a frozen pig hangs in the air");
                h.assertEquals(arrowAt, arrowLater, "so does an arrow");
                h.assertEquals(sandAt, sandLater, "and a falling block");
                h.assertEquals(fuse, fuseLater, "a primed TNT stops counting");
                h.assertTrue(farLater < farY - 1, "a pig outside the bubble falls");
                h.assertTrue(pig.getY() < pigY - 1, "the pig falls once time resumes");
                h.assertTrue(arrow.isRemoved() || arrow.position().distanceTo(arrowAt) > 1, "and the arrow flies on");
                h.assertTrue(tnt.getFuse() < fuse, "and the TNT counts again");
            }));
        });
    }

    private static void testUntouchable(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper h = ctx.helper();
        ServerLevel level = ctx.level();
        var pig = h.spawnLiving(EntityTypes.PIG, new Vec3(3, 30, 0));
        var stand = h.spawnEntity(EntityTypes.ARMOR_STAND, new Vec3(-2, 30, 0));
        var boat = h.spawnEntity(EntityTypes.OAK_BOAT, new Vec3(0, 30, 3));
        var item = h.spawnEntity(EntityTypes.ITEM, new Vec3(0, 30, -3));
        item.setItem(new ItemStack(Items.DIAMOND));
        List<Entity> all = List.of(pig, stand, boat, item);
        float health = pig.getHealth();
        var hit = level.damageSources().playerAttack(ctx.player());
        open(ctx, TICKS);
        h.waitTicks(3, () -> {
            Vec3 speed = pig.getDeltaMovement();
            for (Entity entity : all) entity.hurtServer(level, hit, 1000);
            level.explode(null, pig.getX(), pig.getY(), pig.getZ() + 1, 4, Level.ExplosionInteraction.TNT);
            pig.push(2, 0.5, 0);
            boolean poisoned = pig.addEffect(new MobEffectInstance(MobEffects.POISON, 100));
            InteractionResult ride = ctx.player().interactOn(boat, InteractionHand.MAIN_HAND, Vec3.ZERO);
            float during = pig.getHealth();
            Vec3 pushed = pig.getDeltaMovement();
            boolean alive = all.stream().noneMatch(Entity::isRemoved);
            h.waitTicks(TICKS, () -> {
                pig.hurtServer(level, hit, 2);
                float after = pig.getHealth();
                finish(cb, () -> all.forEach(Entity::discard), () -> {
                    h.assertEquals(health, during, "neither a hit nor an explosion hurts a frozen mob");
                    h.assertTrue(alive, "stand, boat and item survive too");
                    h.assertEquals(speed, pushed, "nothing pushes it");
                    h.assertFalse(poisoned, "no effect reaches it");
                    h.assertEquals(InteractionResult.PASS, ride, "a frozen boat does not answer");
                    h.assertTrue(after < health, "it can be hurt again once time resumes");
                });
            });
        });
    }

    private static void testBlocks(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper h = ctx.helper();
        ServerLevel level = ctx.level();
        BlockPos center = BlockPos.containing(high(ctx));
        Runnable restore = clear(level, center);
        BlockPos stone = center.east(2), chest = center.west(2), lava = center.south(2);
        level.setBlockAndUpdate(stone, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(chest, Blocks.CHEST.defaultBlockState());
        TimeBubbles.open(level, ctx.player().getUUID(), Vec3.atCenterOf(center), 8, TICKS);

        ItemStack held = ctx.player().getMainHandItem();
        boolean broken = ctx.player().gameMode.destroyBlock(stone);
        boolean destroyed = level.destroyBlock(stone, true);
        boolean placed = level.setBlockAndUpdate(lava, Blocks.LAVA.defaultBlockState());
        level.explode(null, center.getX() + 0.5, center.getY() + 0.5, center.getZ() + 0.5, 4, Level.ExplosionInteraction.TNT);
        ItemStack dirt = new ItemStack(Items.DIRT, 5);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(chest), Direction.UP, chest, false);
        InteractionResult opened = ctx.player().gameMode.useItemOn(ctx.player(), level, dirt, InteractionHand.MAIN_HAND, hit);
        boolean unchanged = level.getBlockState(stone).is(Blocks.STONE) && level.getBlockState(chest).is(Blocks.CHEST) && level.getBlockState(lava).isAir();
        boolean noDrop = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(center).inflate(8)).isEmpty();
        boolean menuClosed = ctx.player().containerMenu == ctx.player().inventoryMenu;
        h.waitTicks(TICKS + 2, () -> {
            boolean after = level.destroyBlock(stone, false);
            finish(cb, restore, () -> {
                h.assertFalse(broken || destroyed, "a block cannot be broken, even by the caster");
                h.assertFalse(placed, "nor placed");
                h.assertTrue(unchanged, "an explosion changes nothing either");
                h.assertTrue(noDrop, "and nothing drops");
                h.assertEquals(InteractionResult.PASS, opened, "a chest does not answer");
                h.assertTrue(menuClosed && dirt.getCount() == 5, "no menu, no item spent");
                h.assertTrue(held == ctx.player().getMainHandItem(), "the hand is untouched");
                h.assertTrue(after, "the block breaks again once time resumes");
            });
        });
    }

    private static void testMechanisms(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper h = ctx.helper();
        ServerLevel level = ctx.level();
        BlockPos center = BlockPos.containing(high(ctx));
        Runnable restore = clear(level, center);
        BlockPos sand = center.east(2), furnace = center.west(3);
        level.setBlockAndUpdate(furnace, Blocks.FURNACE.defaultBlockState());
        var machine = (AbstractFurnaceBlockEntity) level.getBlockEntity(furnace);
        machine.setItem(0, new ItemStack(Items.IRON_ORE, 8));
        machine.setItem(1, new ItemStack(Items.COAL, 8));
        // Posé sur du vide : il devrait tomber deux ticks plus tard.
        level.setBlockAndUpdate(sand, Blocks.SAND.defaultBlockState());
        TimeBubbles.open(level, ctx.player().getUUID(), Vec3.atCenterOf(center), 8, TICKS);
        h.waitTicks(TICKS / 2, () -> {
            boolean hanging = level.getBlockState(sand).is(Blocks.SAND);
            int coal = machine.getItem(1).getCount();
            h.waitTicks(TICKS, () -> {
                boolean fell = level.getBlockState(sand).isAir();
                int burnt = machine.getItem(1).getCount();
                finish(cb, () -> {
                    machine.clearContent();
                    restore.run();
                }, () -> {
                    h.assertTrue(hanging, "sand does not fall");
                    h.assertEquals(8, coal, "a furnace does not light");
                    h.assertTrue(fell, "the sand falls once time resumes");
                    h.assertEquals(7, burnt, "and the furnace lights");
                });
            });
        });
    }

    /** Bulle à l'ouest : le courant et le piston arrivent de dehors. */
    private static void testCatchUp(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper h = ctx.helper();
        ServerLevel level = ctx.level();
        BlockPos center = BlockPos.containing(high(ctx)), lamp = center, power = center.east(), torch = center.north(2), support = torch.east();
        Runnable restore = clear(level, center);
        BlockPos piston = center.south(2).east(), pushed = piston.west();
        level.setBlockAndUpdate(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
        level.setBlockAndUpdate(support, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(torch, Blocks.WALL_TORCH.defaultBlockState().setValue(net.minecraft.world.level.block.WallTorchBlock.FACING, Direction.WEST));
        level.setBlockAndUpdate(pushed, Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(piston, Blocks.PISTON.defaultBlockState().setValue(PistonBaseBlock.FACING, Direction.WEST));
        // Le bord passe entre x = 0 et x = 1.
        TimeBubbles.open(level, ctx.player().getUUID(), Vec3.atCenterOf(center).add(-5.6, 0, 0), 6, TICKS);
        List<Boolean> edge = new ArrayList<>(List.of(TimeBubbles.holds(level, lamp), TimeBubbles.holds(level, power), TimeBubbles.holds(level, piston)));
        level.setBlockAndUpdate(power, Blocks.REDSTONE_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(piston.east(), Blocks.REDSTONE_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(support, Blocks.AIR.defaultBlockState());
        h.waitTicks(TICKS / 2, () -> {
            boolean dark = !level.getBlockState(lamp).getValue(RedstoneLampBlock.LIT);
            boolean hanging = level.getBlockState(torch).is(Blocks.WALL_TORCH);
            boolean still = level.getBlockState(pushed).is(Blocks.STONE) && !level.getBlockState(piston).getValue(PistonBaseBlock.EXTENDED);
            h.waitTicks(TICKS, () -> {
                boolean lit = level.getBlockState(lamp).getValue(RedstoneLampBlock.LIT);
                boolean gone = level.getBlockState(torch).isAir();
                boolean moved = level.getBlockState(pushed.west()).is(Blocks.STONE);
                finish(cb, restore, () -> {
                    h.assertEquals(List.of(true, false, false), edge, "the edge is where the test needs it");
                    h.assertTrue(dark, "a frozen lamp ignores the power outside");
                    h.assertTrue(hanging, "a frozen torch outlives its wall");
                    h.assertTrue(still, "a piston cannot push into the bubble");
                    h.assertTrue(lit, "the lamp lights once time resumes");
                    h.assertTrue(gone, "the torch falls");
                    h.assertTrue(moved, "and the piston pushes");
                });
            });
        });
    }

    private static TestResult testSpared(TestContext ctx) {
        TestHelper h = ctx.helper();
        var wither = h.spawnEntity(EntityTypes.WITHER, new Vec3(0, 30, 0));
        var mine = h.spawnEntity(EntityTypes.ARROW, new Vec3(1, 30, 0));
        var theirs = h.spawnEntity(EntityTypes.ARROW, new Vec3(2, 30, 0));
        var horse = h.spawnEntity(EntityTypes.HORSE, new Vec3(0, 0, 0));
        List<Entity> all = List.of(wither, mine, theirs, horse);
        try {
            mine.setOwner(ctx.player());
            theirs.setOwner(wither);
            open(ctx, 1000);
            h.assertFalse(frozen(wither), "a boss keeps moving");
            h.assertFalse(frozen(mine), "so do the caster's own arrows");
            h.assertTrue(frozen(theirs), "but not the others");

            TimeBubbles.open(ctx.level(), ctx.player().getUUID(), ctx.player().position(), 8, 1000);
            h.assertFalse(frozen(theirs), "a new bubble replaces the old one");
            h.assertFalse(frozen(ctx.player()), "the caster is free");
            h.assertTrue(frozen(horse), "a horse alone stops");
            ctx.player().startRiding(horse, true, false);
            h.assertFalse(frozen(horse), "the caster's mount moves");

            TimeBubbles.open(ctx.level(), SOMEONE, ctx.player().position(), 8, 1000);
            h.assertTrue(frozen(ctx.player()) && frozen(horse), "another player stops, mount included");
            return TestResult.pass();
        } finally {
            for (UUID caster : List.of(SOMEONE, ctx.player().getUUID()))
                TimeBubbles.open(ctx.level(), caster, ctx.player().position(), 0, 0);
            ctx.player().stopRiding();
            all.forEach(Entity::discard);
        }
    }

    private static TestResult testCooldowns(TestContext ctx) {
        TestHelper h = ctx.helper();
        ModConfig config = ModConfig.get();
        var chronos = (ActiveEffect) ModEffects.CHRONOS_BENEDICTION.value();
        h.assertEquals(config.chronos_cooldown, ActiveEffectHandler.cooldownTicks(ctx.player(), chronos, 0), "usual cooldown");
        h.giveEffect(ModEffects.SHORT_COOLDOWN, 200);
        h.assertEquals(config.chronos_short_cooldown, ActiveEffectHandler.cooldownTicks(ctx.player(), chronos, 0), "with Short Cooldown");
        h.clearEffects();
        h.giveEffect(ModEffects.LONG_COOLDOWN, 200);
        h.assertEquals(config.chronos_long_cooldown, ActiveEffectHandler.cooldownTicks(ctx.player(), chronos, 0), "with Long Cooldown");
        h.clearEffects();
        return TestResult.pass();
    }
}
