package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.OreBlocks;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.ritual.RitualManager;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/** Interdits, et réglages ajoutés avec eux : durée de chaque potion, exceptions, blocs lumineux et piles. */
public final class BanTests {

    private BanTests() {}

    static {
        TestRegistry.register("banned_effect_is_refused_and_removed", BanTests::testEffect);
        TestRegistry.register("banned_effect_takes_its_potions", BanTests::testDerived);
        TestRegistry.register("banned_potion_covers_every_version", BanTests::testPotion);
        TestRegistry.register("banned_artifact_does_nothing", BanTests::testArtifact);
        TestRegistry.register("banned_reward_stops_the_ritual", BanTests::testRitual);
        TestRegistry.register("blocked_breakable_potions_cannot_be_obtained", BanTests::testBlockedBreakables);
        TestRegistry.register("each_potion_can_have_its_duration", BanTests::testDurations);
        TestRegistry.register("masking_and_counter_effect_exceptions", BanTests::testExceptions);
        TestRegistry.register("ore_blocks_are_read", BanTests::testOreBlocks);
        TestRegistry.register("stack_sizes_follow_the_config", BanTests::testStacks);
        TestRegistry.register("small_stone_stacks_lose_nothing", BanTests::testStones);
    }

    /** Remet les réglages d'origine, même si le test échoue. */
    private static TestResult with(TestContext ctx, Runnable test) {
        ModConfig config = ModConfig.get();
        String before = config.toJson();
        List<String> effects = config.banned_effects, potions = config.banned_potions, items = config.banned_items;
        List<String> masking = config.masking_exceptions, counter = config.counter_effect_exceptions, blocks = config.ore_blocks;
        List<String> durations = config.potion_durations;
        try {
            ctx.helper().clearEffects();
            test.run();
        } finally {
            config.banned_effects = effects;
            config.banned_potions = potions;
            config.banned_items = items;
            config.masking_exceptions = masking;
            config.counter_effect_exceptions = counter;
            config.ore_blocks = blocks;
            config.potion_durations = durations;
            ctx.helper().clearEffects();
            ctx.helper().clearInventory();
        }
        ctx.helper().assertEquals(before, config.toJson(), "the config is back");
        return TestResult.pass();
    }

    private static ItemStack stack(Item item, Holder<Potion> potion) {
        return PotionContents.createItemStack(item, potion);
    }

    private static boolean crafts(TestContext ctx, CraftingInput input) {
        return ctx.server().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, ctx.helper().level()).isPresent();
    }

    private static CraftingInput stones(ItemStack potion) {
        List<ItemStack> grid = new ArrayList<>();
        for (int i = 0; i < 9; i++) grid.add(i == 4 ? potion : new ItemStack(ModItems.ALCHEMICAL_STONE));
        return CraftingInput.of(3, 3, grid);
    }

    private static TestResult testEffect(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            h.giveEffect(MobEffects.SPEED, 200);
            h.giveEffect(ModEffects.WEIGHT, 200);
            ModConfig.get().banned_effects = List.of("minecraft:speed", "weight", "unknown", "not an id");
            Bans.enforce(ctx.server());
            h.assertFalse(ctx.player().hasEffect(MobEffects.SPEED), "a running vanilla effect stops");
            h.assertFalse(ctx.player().hasEffect(ModEffects.WEIGHT), "a running effect of the mod stops");
            h.giveEffect(MobEffects.SPEED, 200);
            h.assertFalse(ctx.player().hasEffect(MobEffects.SPEED), "it cannot come back");
            h.giveEffect(MobEffects.STRENGTH, 200);
            h.assertTrue(ctx.player().hasEffect(MobEffects.STRENGTH), "the others still work");
        });
    }

    private static TestResult testDerived(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            CraftingInput stones = stones(stack(Items.POTION, ModPotions.ACID));
            h.assertTrue(crafts(ctx, stones), "acid stones exist");
            ModConfig.get().banned_effects = List.of("acid");
            for (Item item : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.TIPPED_ARROW, ModItems.BREAKABLE_POTION, ModItems.ALCHEMICAL_STONE))
                h.assertTrue(Bans.isBanned(stack(item, ModPotions.ACID)), item + " of acid is banned");
            h.assertFalse(Bans.isBanned(stack(Items.POTION, Potions.SWIFTNESS)), "swiftness is not");
            h.assertFalse(Bans.isBanned(stack(Items.POTION, Potions.WATER)), "water is not");
            h.assertFalse(crafts(ctx, stones), "no more acid stones");

            ItemStack potion = stack(Items.POTION, ModPotions.ACID);
            ctx.player().setItemInHand(InteractionHand.MAIN_HAND, potion);
            h.assertEquals(InteractionResult.FAIL, potion.use(h.level(), ctx.player(), InteractionHand.MAIN_HAND), "it cannot be drunk");
            h.assertFalse(potion.get(DataComponents.POTION_CONTENTS).hasEffects(), "it is empty");

            PotionContents mix = PotionContents.EMPTY.withEffectAdded(new MobEffectInstance(ModEffects.ACID, 100))
                    .withEffectAdded(new MobEffectInstance(MobEffects.SPEED, 100));
            List<MobEffectInstance> left = new ArrayList<>();
            mix.forEachEffect(left::add, 1f);
            h.assertEquals(1, left.size(), "a mix only loses its banned effect");
            h.assertTrue(left.getFirst().is(MobEffects.SPEED), "and keeps the other");
        });
    }

    private static TestResult testPotion(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            ModConfig.get().banned_potions = List.of("minecraft:swiftness");
            for (Holder<Potion> potion : List.of(Potions.SWIFTNESS, Potions.LONG_SWIFTNESS, Potions.STRONG_SWIFTNESS))
                h.assertTrue(Bans.isPotionBanned(potion), potion.getRegisteredName() + " is banned");
            h.assertFalse(Bans.isPotionBanned(Potions.STRENGTH), "strength is not");
            h.giveEffect(MobEffects.SPEED, 200);
            h.assertTrue(ctx.player().hasEffect(MobEffects.SPEED), "the effect itself is allowed");
        });
    }

    private static TestResult testArtifact(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            ItemStack stone = new ItemStack(ModItems.PHILOSOPHERS_STONE);
            MerchantOffer offer = new MerchantOffer(new ItemCost(Items.EMERALD), new ItemStack(ModItems.SYRINGE), 5, 1, 0.05f);
            h.assertFalse(offer.isOutOfStock(), "the villager sells a syringe");
            ModConfig.get().banned_items = List.of("philosophers_stone", "lock", "syringe");
            ctx.player().setItemInHand(InteractionHand.MAIN_HAND, stone);
            h.assertEquals(InteractionResult.FAIL, stone.use(h.level(), ctx.player(), InteractionHand.MAIN_HAND), "the stone does nothing");
            h.assertEquals(1, stone.getCount(), "and is not eaten");
            h.assertFalse(ctx.player().hasEffect(ModEffects.AGELESS), "no eternal life");
            h.assertTrue(Bans.isItemBanned(ModItems.KEY), "the key follows the lock");
            h.assertTrue(offer.isOutOfStock(), "the villager is out of syringes");
            ModConfig.get().banned_items = List.of();
            h.assertFalse(offer.isOutOfStock(), "and sells them again once allowed");
        });
    }

    /** Une potion cassable bloquée ne sort ni de l'alambic, ni d'un mélange, ni du mode créatif. */
    private static TestResult testBlockedBreakables(TestContext ctx) {
        ModConfig config = ModConfig.get();
        List<String> before = config.breakable_blocked_effects;
        try {
            return with(ctx, () -> {
                var h = ctx.helper();
                Item breakable = ModItems.BREAKABLE_POTION;
                ItemStack shard = new ItemStack(Items.AMETHYST_SHARD), apple = new ItemStack(Items.GOLDEN_APPLE);
                h.assertTrue(brews(ctx, stack(Items.SPLASH_POTION, Potions.SWIFTNESS), shard), "swiftness has a breakable version");
                h.assertTrue(brews(ctx, stack(Items.SPLASH_POTION, ModPotions.PETRIFICATION), shard), "and petrification too");
                for (Holder<Potion> potion : List.of(ModPotions.DOUBLE_HEALTH, ModPotions.STRONG_DOUBLE_HEALTH)) {
                    h.assertFalse(brews(ctx, stack(Items.SPLASH_POTION, potion), shard), potion.getRegisteredName() + " has none");
                    h.assertTrue(Bans.isUnobtainable(stack(breakable, potion)), potion.getRegisteredName() + " is hidden");
                    h.assertFalse(Bans.isUnobtainable(stack(Items.SPLASH_POTION, potion)), "its splash version is not");
                }
                h.assertFalse(brews(ctx, stack(breakable, Potions.STRONG_HEALING), apple), "not from another breakable potion");
                h.assertTrue(brews(ctx, stack(Items.POTION, Potions.STRONG_HEALING), apple), "but it can still be drunk");

                h.assertTrue(crafts(ctx, CraftingInput.of(2, 1, List.of(stack(breakable, Potions.SWIFTNESS), stack(breakable, Potions.STRENGTH)))), "breakable potions mix");
                h.assertFalse(crafts(ctx, CraftingInput.of(2, 1, List.of(stack(breakable, Potions.SWIFTNESS), stack(breakable, ModPotions.DOUBLE_HEALTH)))), "not with a blocked one");

                config.breakable_blocked_effects = List.of();
                h.assertTrue(brews(ctx, stack(Items.SPLASH_POTION, ModPotions.DOUBLE_HEALTH), shard), "allowed again by the config");
                config.breakable_blocked_effects = before;
            });
        } finally {
            config.breakable_blocked_effects = before;
        }
    }

    private static boolean brews(TestContext ctx, ItemStack potion, ItemStack reagent) {
        return ctx.server().getRecipeManager().getRecipeFor(RecipeType.BREWING, new BrewingInput(potion, reagent), ctx.helper().level()).isPresent();
    }

    private static TestResult testRitual(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            var quill = RitualManager.getAllRituals().get(ModUtils.id("phoenix_quill_ritual"));
            var health = RitualManager.getAllRituals().get(ModUtils.id("potion_perm_health_ritual"));
            h.assertFalse(Bans.isRitualBanned(quill) || Bans.isRitualBanned(health), "both rituals are allowed");
            ModConfig.get().banned_items = List.of("phoenix_quill");
            ModConfig.get().banned_effects = List.of("perm_health");
            h.assertTrue(Bans.isRitualBanned(quill), "no quill, no ritual");
            h.assertTrue(Bans.isRitualBanned(health), "no permanent health, no ritual");
        });
    }

    private static int lasts(Holder<Potion> potion) {
        return new PotionContents(potion).getAllEffects().iterator().next().getDuration();
    }

    private static TestResult testDurations(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            ModConfig.get().potion_durations = List.of();
            int giant = lasts(ModPotions.GIANT), longGiant = lasts(ModPotions.LONG_GIANT), dwarf = lasts(ModPotions.DWARF);
            int strongSpeed = lasts(Potions.STRONG_SWIFTNESS);
            ModConfig.get().potion_durations = List.of("giant=400", "recall=60", "minecraft:swiftness=500", "nothing=5", "bad line");
            h.assertEquals(400, lasts(ModPotions.GIANT), "the chosen duration");
            h.assertEquals(400, lasts(ModPotions.STRONG_GIANT), "the strong version lasted as long, and still does");
            h.assertEquals(longGiant, lasts(ModPotions.LONG_GIANT), "the long version has its own");
            h.assertEquals(dwarf, lasts(ModPotions.DWARF), "the others do not move");
            h.assertEquals(500, lasts(Potions.SWIFTNESS), "Minecraft potions too");
            h.assertEquals(strongSpeed, lasts(Potions.STRONG_SWIFTNESS), "a strong version with another duration has its own");
            new PotionContents(ModPotions.RECALL).applyToLivingEntity(ctx.player(), 1f);
            int left = ctx.player().getEffect(ModEffects.RECALL).getDuration();
            h.assertTrue(left >= 60 && left < 200, "drinking it gives the chosen duration, " + left);
            ctx.player().removeEffect(ModEffects.RECALL);
            ModConfig.get().potion_durations = List.of();
            h.assertEquals(giant, lasts(ModPotions.GIANT), "back to its own duration");
        });
    }

    private static TestResult testExceptions(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            ModConfig.get().masking_exceptions = List.of("minecraft:speed");
            h.giveEffect(MobEffects.SPEED, 200);
            h.giveEffect(MobEffects.STRENGTH, 200);
            ModEffects.MASKING.value().applyInstantaneousEffect(h.level(), null, null, ctx.player(), 0, 1);
            h.assertTrue(ctx.player().getEffect(MobEffects.SPEED).isVisible(), "speed stays visible");
            h.assertFalse(ctx.player().getEffect(MobEffects.STRENGTH).isVisible(), "strength is hidden");
            h.clearEffects();

            ModConfig.get().counter_effect_exceptions = List.of("minecraft:speed");
            h.giveEffect(ModEffects.COUNTER_EFFECT, 200);
            h.giveEffect(MobEffects.SPEED, 200);
            h.giveEffect(MobEffects.STRENGTH, 200);
            h.assertTrue(ctx.player().hasEffect(MobEffects.SPEED), "speed gets through");
            h.assertFalse(ctx.player().hasEffect(MobEffects.STRENGTH), "strength does not");
        });
    }

    private static TestResult testOreBlocks(TestContext ctx) {
        return with(ctx, () -> {
            var h = ctx.helper();
            ModConfig.get().ore_blocks = List.of("minecraft:spawner=#12AB34", "minecraft:chest", "nothing=#FFFFFF", "bad line =");
            h.assertEquals(2, OreBlocks.of(ModConfig.get()).size(), "only real blocks are kept");
            h.assertEquals(0x12AB34, OreBlocks.glow(Blocks.SPAWNER), "the chosen color");
            h.assertEquals(0xFFFFFF, OreBlocks.glow(Blocks.CHEST), "white without a color");
            h.assertEquals(ModConfig.local().iron_color, OreBlocks.glow(Blocks.DEEPSLATE_IRON_ORE), "ores keep theirs");
        });
    }

    private static TestResult testStacks(TestContext ctx) {
        var h = ctx.helper();
        ModConfig config = ModConfig.get();
        h.assertEquals(config.max_potion_stack, new ItemStack(Items.POTION).getMaxStackSize(), "drinkable");
        h.assertEquals(config.max_splash_potion_stack, new ItemStack(Items.SPLASH_POTION).getMaxStackSize(), "splash");
        h.assertEquals(config.max_lingering_potion_stack, new ItemStack(Items.LINGERING_POTION).getMaxStackSize(), "lingering");
        h.assertEquals(config.breakable_potion_stack, new ItemStack(ModItems.BREAKABLE_POTION).getMaxStackSize(), "breakable");
        h.assertEquals(config.alchemical_stone_stack, new ItemStack(ModItems.ALCHEMICAL_STONE).getMaxStackSize(), "stone");
        return TestResult.pass();
    }

    /** Une recette donne toujours 8 pierres, même quand une pile en contient moins. */
    private static TestResult testStones(TestContext ctx) {
        var h = ctx.helper();
        CraftingInput input = stones(stack(Items.POTION, ModPotions.ACID));
        var recipe = ctx.server().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, h.level()).orElseThrow().value();
        int total = recipe.assemble(input).getCount();
        for (ItemStack left : recipe.getRemainingItems(input))
            if (left.is(ModItems.ALCHEMICAL_STONE)) total += left.getCount();
        h.assertEquals(8, total, "eight stones");
        return TestResult.pass();
    }
}
