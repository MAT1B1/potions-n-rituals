package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.book.BookValues;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.item.custom.talisman.GauntletItem;
import com.matibi.potionsnrituals.recipe.GauntletLoadRecipe;
import com.matibi.potionsnrituals.mixin.ParseBoxResultAccessor;
import com.matibi.potionsnrituals.util.CommandPricing;
import net.minecraft.commands.ParseContext;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class ItemTests {

    static {
        TestRegistry.register("gauntlet_refuses_resurrection", ItemTests::testGauntletRefusal);
        TestRegistry.register("gauntlet_wear_per_effect", ItemTests::testGauntletWear);
        TestRegistry.register("book_values_follow_config", ItemTests::testBookValues);
        TestRegistry.register("quill_cannot_write_quills", ItemTests::testQuillPricing);
        //TestRegistry.registerAsync("syringe_extracts_blood", ItemTests::testSyringeExtract);
        //TestRegistry.registerAsync("talisman_charges_souls", ItemTests::testTalismanCharge);
        TestRegistry.register("photosynthesis_stone_ripens_a_field", ItemTests::testPhotosynthesisStone);
        TestRegistry.register("levitation_stone_lifts_the_ground", ItemTests::testLevitationStone);
        TestRegistry.register("giant_has_no_stone", ItemTests::testGiantStone);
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

    private static TestResult testPhotosynthesisStone(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = TerrainEffect.of(ModEffects.PHOTOSYNTHESIS);
            ctx.helper().assertTrue(stone != null, "Photosynthesis has a stone");
            for (BlockPos soil : BlockPos.betweenClosed(pos.offset(-3, -1, -3), pos.offset(3, -1, 3)))
                level.setBlock(soil, Blocks.FARMLAND.defaultBlockState(), Block.UPDATE_CLIENTS);
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, pos.below()), "bare soil keeps the stone");

            BlockState[] crops = {Blocks.WHEAT.defaultBlockState(), Blocks.BEETROOTS.defaultBlockState(), Blocks.PITCHER_CROP.defaultBlockState(),
                    Blocks.MELON_STEM.defaultBlockState(), Blocks.TORCHFLOWER_CROP.defaultBlockState(), Blocks.POTATOES.defaultBlockState()};
            for (int i = 0; i < crops.length; i++)
                level.setBlock(pos.offset(i % 3 - 1, 0, i / 3), crops[i], Block.UPDATE_CLIENTS);
            level.setBlock(pos.offset(2, 0, 0), crops[0], Block.UPDATE_CLIENTS);

            ctx.helper().assertFalse(stone.isBlockNonApplicable(level, pos.below()), "the soil under a crop is enough");
            stone.useOnBlock(level, pos.below(), 1, 0);
            ctx.helper().assertTrue(stone.isBlockNonApplicable(level, pos.below()), "nothing is left to ripen");
            ctx.helper().assertEquals(7, level.getBlockState(pos.west()).getValue(CropBlock.AGE), "ripe wheat");
            ctx.helper().assertTrue(level.getBlockState(pos.offset(1, 1, 0)).is(Blocks.PITCHER_CROP), "the pitcher crop has its upper half");
            ctx.helper().assertTrue(level.getBlockState(pos.offset(0, 0, 1)).is(Blocks.TORCHFLOWER), "the torchflower has bloomed");
            ctx.helper().assertEquals(0, level.getBlockState(pos.offset(2, 0, 0)).getValue(CropBlock.AGE), "out of range");

            stone.useOnBlock(level, pos.below(), 1, 1);
            ctx.helper().assertEquals(7, level.getBlockState(pos.offset(2, 0, 0)).getValue(CropBlock.AGE), "the strong stone reaches further");
            return TestResult.pass();
        });
    }

    private static TestResult testLevitationStone(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            TerrainEffect stone = TerrainEffect.of(MobEffects.LEVITATION);
            ctx.helper().assertTrue(stone != null, "Levitation has a stone");
            BlockPos ground = pos.below(), chest = ground.east(), roofed = ground.west();
            level.setBlock(ground.below(), Blocks.GOLD_BLOCK.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(ground.below(2), Blocks.BEDROCK.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(chest, Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(roofed.above(3), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(ground.north(), Blocks.OBSIDIAN.defaultBlockState(), Block.UPDATE_CLIENTS);
            Cow cow = ctx.helper().spawnLiving(EntityTypes.COW, Vec3.atBottomCenterOf(pos).subtract(ctx.player().position()));
            double before = cow.getY();

            stone.useOnBlock(level, ground, 1, 0);
            ctx.helper().assertTrue(level.getBlockState(ground.above(3)).is(Blocks.GRASS_BLOCK), "the ground rises");
            ctx.helper().assertTrue(level.getBlockState(ground.above(2)).is(Blocks.GOLD_BLOCK), "with what is under it");
            ctx.helper().assertTrue(level.getBlockState(ground).isAir() && level.getBlockState(ground.below()).isAir(), "nothing is duplicated");
            ctx.helper().assertTrue(level.getBlockState(ground.below(2)).is(Blocks.BEDROCK), "bedrock stays");
            ctx.helper().assertTrue(level.getBlockState(chest).is(Blocks.CHEST), "a chest stays");
            ctx.helper().assertTrue(level.getBlockState(ground.north()).is(Blocks.OBSIDIAN), "obsidian stays");
            ctx.helper().assertTrue(level.getBlockState(roofed).is(Blocks.GRASS_BLOCK), "no room, no lift");
            ctx.helper().assertTrue(level.getBlockState(ground.offset(2, 0, 0)).is(Blocks.GRASS_BLOCK), "out of range");
            ctx.helper().assertEquals(before + 3, cow.getY(), "the cow rises with the ground");
            return TestResult.pass();
        });
    }

    private static TestResult testGiantStone(TestContext ctx) {
        ctx.helper().assertTrue(AlchemicalStone.getItemStack(ModEffects.GIANT, 0).isEmpty(), "Giant cannot be put in a stone");
        for (AlchemicalStone stone : ModAlchemicalStone.ALCHEMICAL_STONE_REGISTRY)
            ctx.helper().assertFalse(AlchemicalStone.getItemStack(stone.effect(), stone.amplifier()).isEmpty(), stone.id() + " exists");
        return TestResult.pass();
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
        for (String word : List.of("give @s potions-n-rituals:phoenix_quill", "give @s potions-n-rituals:PHILOSOPHERS_STONE",
                "setblock ~ ~ ~ repeating_command_block", "summon item ~ ~ ~ {Item:{id:\"potions-n-rituals:philosophers\\x5fstone\"}}",
                "summon item ~ ~ ~ {Item:{id:\"potions-n-rituals:phoenix\\N{LOW LINE}quill\"}}"))
            ctx.helper().assertTrue(CommandPricing.hasForbiddenWord(word, ModConfig.DEFAULT_QUILL_FORBIDDEN_WORDS), "refused: " + word);
        ctx.helper().assertFalse(CommandPricing.hasForbiddenWord("give @s feather", ModConfig.DEFAULT_QUILL_FORBIDDEN_WORDS), "a feather is not");
        ctx.helper().assertFalse(CommandPricing.hasForbiddenWord("give @s feather", List.of("", " ")), "an empty entry forbids nothing");

        for (String command : List.of("aging ageless true", "execute as @s run aging ageless true", "reload"))
            ctx.helper().assertTrue(isForbidden(ctx, command), "refused: " + command);
        for (String command : List.of("aging get", "aging set 0", "execute as @s run aging get", "tp @s ~ ~ ~", "miasma get"))
            ctx.helper().assertFalse(isForbidden(ctx, command), "allowed: " + command);
        ctx.helper().assertTrue(CommandPricing.isForbidden(parse(ctx, "tp @s ~ ~ ~"), List.of("teleport")), "an alias is its command");

        // Une config écrite avant les sous-commandes les reçoit une fois ; enlevées ensuite, elles ne reviennent pas.
        ModConfig old = new ModConfig();
        old.quill_forbidden_commands = new java.util.ArrayList<>(List.of("op", "my_command"));
        ctx.helper().assertTrue(old.upgrade(), "an old config is upgraded");
        ctx.helper().assertEquals(List.of("op", "my_command", "aging ageless"), old.quill_forbidden_commands, "the rest is kept");
        old.quill_forbidden_commands.remove("aging ageless");
        ctx.helper().assertFalse(old.upgrade(), "only once");
        ctx.helper().assertEquals(List.of("op", "my_command"), old.quill_forbidden_commands, "the player's choice stays");
        return TestResult.pass();
    }

    static com.mojang.brigadier.ParseResults<?> parse(TestContext ctx, String command) {
        var source = ctx.player().createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS);
        var result = ctx.level().getServer().getCommands().parseBox().parse(command, ParseContext.of(source));
        return ((ParseBoxResultAccessor) result).pnr$getParseResults();
    }

    private static boolean isForbidden(TestContext ctx, String command) {
        return CommandPricing.isForbidden(parse(ctx, command), ModConfig.DEFAULT_QUILL_FORBIDDEN_COMMANDS);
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