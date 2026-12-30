package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlock;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlockEntity;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.datacomponent.ImbuedEffect;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.datacomponent.ReturnLocation;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.effect.custom.PregnantEffect;
import com.matibi.potionsnrituals.effect.helper.HeldEffects;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.item.custom.talisman.AlchemicalBagItem;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.network.ModNetworking;
import com.matibi.potionsnrituals.network.QuillPricePayload;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.util.AttributeUtils;
import com.matibi.potionsnrituals.util.CombinationUtils;
import com.matibi.potionsnrituals.util.CommandPricing;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import net.minecraft.server.permissions.PermissionSet;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/** Un test par bug corrigé, pour qu'il ne revienne pas. */
public final class RegressionTests {

    static {
        TestRegistry.register("cauldron_refuses_charged_stones", RegressionTests::testChargedStone);
        TestRegistry.register("saved_stone_stacks_with_a_new_one", RegressionTests::testStoneStacking);
        TestRegistry.register("ghost_walk_survives_removal", RegressionTests::testGhostWalkRemoval);
        TestRegistry.register("quill_price_reads_the_real_command", RegressionTests::testQuillPrice);
        TestRegistry.register("quill_is_paid_even_in_creative", RegressionTests::testQuillPayment);
        TestRegistry.register("quill_clone_pays_what_it_copies", RegressionTests::testQuillClone);
        TestRegistry.register("infinity_takes_its_full_price", RegressionTests::testInfinityPrice);
        TestRegistry.register("infinity_ignores_cheating_effects", RegressionTests::testInfinityRefusals);
        TestRegistry.register("strong_potions_fill_fewer_arrows_and_stones", RegressionTests::testAmounts);
        TestRegistry.register("berserk_waits_for_its_aftermath", RegressionTests::testBerserkExhaustion);
        TestRegistry.register("elixirs_can_only_be_drunk", RegressionTests::testElixirForms);
        TestRegistry.register("double_health_waits_until_it_is_spent", RegressionTests::testDoubleHealthOnce);
        TestRegistry.register("holding_death_withers", RegressionTests::testHeldDeath);
        TestRegistry.register("mighty_potions_weigh_on_the_hand", RegressionTests::testHeldPowers);
        TestRegistry.register("toxic_items_and_miasma_do_not_fight", RegressionTests::testHeldAndMiasma);
        TestRegistry.register("giants_always_swing", RegressionTests::testGiantSwing);
        TestRegistry.register("age_bonus_applies_once", RegressionTests::testAgeBonusOnce);
        TestRegistry.register("freezing_spares_waterlogged_blocks", RegressionTests::testFreezing);
        TestRegistry.register("unstable_always_explodes", RegressionTests::testUnstable);
        TestRegistry.register("resurrection_anchor_is_saved", RegressionTests::testResurrectionAnchor);
        TestRegistry.register("youth_keeps_xp_fractions", RegressionTests::testXpFractions);
        TestRegistry.register("horcrux_block_may_weather", RegressionTests::testHorcruxWeathering);
        TestRegistry.register("asthma_stops_at_zero", RegressionTests::testAsthma);
        TestRegistry.register("only_a_full_pregnancy_gives_birth", RegressionTests::testPregnancy);
        TestRegistry.register("childless_pregnancy_is_a_miscarriage", RegressionTests::testMiscarriage);
        TestRegistry.register("thrown_trident_applies_imbue", RegressionTests::testThrownTrident);
        TestRegistry.register("bag_leaves_its_own_room", RegressionTests::testBagOut);
    }

    private static void useOn(ServerPlayer player, ItemStack stack, BlockPos pos) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        player.gameMode.useItemOn(player, player.level(), player.getMainHandItem(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
    }

    private static void instant(ServerPlayer player, Holder<MobEffect> effect) {
        effect.value().applyInstantaneousEffect(player.level(), null, null, player, 0, 1.0);
    }

    private static TestResult testChargedStone(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ctx.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            useOn(ctx.player(), AlchemicalStone.getItemStack(ModAlchemicalStone.ALCHEMIST), pos);
            ctx.helper().assertTrue(ctx.level().getBlockState(pos).is(Blocks.CAULDRON), "the cauldron stays empty");
            ctx.helper().assertEquals(1, ctx.player().getMainHandItem().getCount(), "the stone is kept");
            return TestResult.pass();
        }));
    }

    /** Une pierre relue depuis la sauvegarde doit rester identique à une pierre neuve, sinon elles ne s'empilent plus. */
    private static TestResult testStoneStacking(TestContext ctx) {
        var ops = RegistryOps.create(NbtOps.INSTANCE, ctx.level().registryAccess());
        for (AlchemicalStone stone : ModAlchemicalStone.ALCHEMICAL_STONE_REGISTRY) {
            ItemStack fresh = AlchemicalStone.getItemStack(stone.effect(), stone.amplifier());
            ItemStack saved = ItemStack.CODEC.parse(ops, ItemStack.CODEC.encodeStart(ops, fresh).getOrThrow()).getOrThrow();
            ctx.helper().assertTrue(ItemStack.isSameItemSameComponents(fresh, saved), stone.id() + " still stacks once saved");
        }
        return TestResult.pass();
    }

    private static TestResult testGhostWalkRemoval(TestContext ctx) {
        List<Holder<MobEffect>> others = List.of(MobEffects.SPEED, MobEffects.STRENGTH, MobEffects.GLOWING, MobEffects.RESISTANCE);
        for (int count = 0; count <= others.size(); count++) {
            Cow cow = ctx.helper().spawnLiving(EntityTypes.COW, new Vec3(2, 0, 0));
            cow.addEffect(new MobEffectInstance(ModEffects.GHOST_WALK, 200));
            cow.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 1200));
            others.subList(0, count).forEach(effect -> cow.addEffect(new MobEffectInstance(effect, 200)));
            cow.remove(Entity.RemovalReason.KILLED);
            ctx.helper().assertTrue(cow.getActiveEffects().isEmpty(), "effects are cleared");
        }
        return TestResult.pass();
    }

    private static TestResult testQuillPrice(TestContext ctx) {
        ServerPlayer player = ctx.player();
        float max = player.getMaxHealth();
        Map<String, Float> prices = Map.of(
                "gamemode creative @s", 1.0F,
                "execute as @s[name=!\" run say x\"] run gamemode creative @s", 1.0F,
                "execute as @s run say x", 0.1F,
                "execute as @s run tp @s ~ ~ ~", 0.6F,
                "return run kill @s", 1.0F,
                "give @s diamond", 0.5F,
                "give @s diamond[custom_name=\"a b\"] 6400", 10.5F,
                "execute as @s run give @s diamond 6400", 10.5F,
                "function #minecraft:tick", 1.0F,
                "say command_block", 1.0F);
        prices.forEach((command, multiplier) -> {
            float paid = CommandPricing.cost(player, command, ItemTests.parse(ctx, command));
            ctx.helper().assertTrue(Math.abs(paid - max * multiplier) < 0.01F, "price of " + command + ": " + paid);
            ctx.helper().assertEquals(paid, CommandPricing.cost(player, command), "displayed price of " + command);
        });

        // Ici le texte trompe la saisie : seul compte ce que le serveur exécute.
        String twisted = "execute unless score \"a o matches 1 run give @s stone[custom_name='\" run say x'] 6400";
        ctx.helper().assertTrue(CommandPricing.cost(player, twisted, ItemTests.parse(ctx, twisted)) > max, "the server is not fooled");
        return TestResult.pass();
    }

    private static TestResult testQuillPayment(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        int levels = player.experienceLevel;
        float progress = player.experienceProgress, max = player.getMaxHealth();
        return AgingTests.withRestoredAging(player, () -> MiasmaTests.inSurvival(ctx, () -> {
            try {
                // Berserk retient la mort à un demi-cœur : on voit qu'elle a eu lieu sans perdre l'inventaire.
                player.addEffect(new MobEffectInstance(ModEffects.BERSERK, 1000));
                for (String mode : List.of("creative", "spectator")) {
                    player.setGameMode(GameType.SURVIVAL);
                    player.setHealth(max);
                    player.damageCooldownTime = 0;
                    player.setExperienceLevels(ModConfig.get().xp_command_price);
                    player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PHOENIX_QUILL));
                    ModNetworking.useQuill(player, "/gamemode " + mode);
                    h.assertEquals(mode, player.gameMode().getName(), "the command ran");
                    h.assertEquals(1.0F, player.getHealth(), mode + " does not dodge the price");
                    h.assertTrue(player.getAbilities().invulnerable, mode + " protects again afterwards");
                }

                player.setGameMode(GameType.SURVIVAL);
                player.setExperienceLevels(ModConfig.get().xp_command_price);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PHOENIX_QUILL));
                ModNetworking.useQuill(player, "/tp @s ~ ~ ~");
                h.assertEquals(max * 0.5F, player.getMaxHealth(), "a cheaper command takes its share");

                AttributeUtils.changeHealthBy(player, 2.0F - player.getMaxHealth());
                player.setHealth(2.0F);
                player.damageCooldownTime = 0;
                player.setExperienceLevels(ModConfig.get().xp_command_price);
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PHOENIX_QUILL));
                ModNetworking.useQuill(player, "/tp @s ~ ~ ~");
                h.assertEquals(1.0F, player.getHealth(), "the last heart cannot pay: death");
            } finally {
                AttributeUtils.changeHealthBy(player, max - player.getMaxHealth());
                player.setExperienceLevels(levels);
                player.experienceProgress = progress;
            }
            return TestResult.pass();
        }));
    }

    /** Ce qu'un coffre contient est jugé comme si c'était écrit dans la commande. */
    private static TestResult testQuillClone(TestContext ctx) {
        ServerPlayer player = ctx.player();
        ServerLevel level = ctx.level();
        var h = ctx.helper();
        int levels = player.experienceLevel;
        float progress = player.experienceProgress, max = player.getMaxHealth();
        BlockPos from = player.blockPosition().above(20), to = from.east(3);
        String clone = "clone " + at(from) + " " + at(from) + " " + at(to);
        ItemStack hidden = new ItemStack(Items.SHULKER_BOX);
        hidden.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(ModItems.PHOENIX_QUILL))));
        ItemStack full = new ItemStack(Items.SHULKER_BOX);
        full.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(List.of(new ItemStack(Items.DIRT, 64))));
        return AgingTests.withRestoredAging(player, () -> MiasmaTests.inSurvival(ctx, () -> {
            try {
                h.assertEquals(0.5F, paid(ctx, clone, from, to, List.of(new ItemStack(Items.DIRT, 63))), "a few items change nothing");
                h.assertTrue(level.getBlockState(to).is(Blocks.CHEST), "the chest is copied");
                h.assertEquals(0.7F, paid(ctx, clone, from, to, List.of(new ItemStack(Items.DIRT, 64), new ItemStack(Items.DIRT, 64))), "each stack costs as with /give");
                h.assertEquals(0.6F, paid(ctx, clone, from, to, List.of(full)), "even inside a shulker box");
                h.assertEquals(0.7F, paid(ctx, "execute as @s run " + clone, from, to, List.of(full)), "even behind /execute");
                h.assertEquals(0.5F, paid(ctx, clone + " replace move", from, to, List.of(new ItemStack(Items.DIRT, 64))), "moving copies nothing");

                for (ItemStack forbidden : List.of(new ItemStack(ModItems.PHOENIX_QUILL), hidden)) {
                    h.assertEquals(0.0F, paid(ctx, clone, from, to, List.of(forbidden)), "a refused copy is free");
                    h.assertTrue(player.getMainHandItem().is(ModItems.PHOENIX_QUILL), "the quill is kept");
                    h.assertEquals(ModConfig.get().xp_command_price, player.experienceLevel, "so are the levels");
                    h.assertTrue(level.getBlockState(to).isAir(), "and nothing is copied");
                    h.assertEquals(0.0F, paid(ctx, "execute as @s run " + clone, from, to, List.of(forbidden)), "free behind /execute too");
                    h.assertTrue(level.getBlockState(to).isAir(), "nor behind /execute");
                }
                paid(ctx, clone + " replace move", from, to, List.of(new ItemStack(ModItems.PHOENIX_QUILL)));
                h.assertTrue(level.getBlockState(to).is(Blocks.CHEST) && level.getBlockState(from).isAir(), "a chest of quills can be moved");

                String item = "item replace block " + at(to) + " container.0 from block " + at(from) + " container.0";
                for (ItemStack forbidden : List.of(new ItemStack(ModItems.PHOENIX_QUILL), hidden)) {
                    h.assertEquals(0.0F, paid(ctx, item, from, to, List.of(forbidden), true), "/item is refused too");
                    h.assertTrue(((ChestBlockEntity) level.getBlockEntity(to)).isEmpty(), "nothing moves from chest to chest");
                }
                h.assertEquals(0.5F, paid(ctx, item, from, to, List.of(new ItemStack(Items.DIRT, 64)), true), "/item keeps its price");
                h.assertFalse(((ChestBlockEntity) level.getBlockEntity(to)).isEmpty(), "and copies the rest");

                h.assertTrue(quote(player, "execute summon minecraft:pig run " + clone).unsure(), "a price that cannot be known is announced as such");
                h.assertFalse(quote(player, clone).unsure(), "the others are known");
                chest(level, from, List.of(new ItemStack(ModItems.PHOENIX_QUILL)));
                h.assertTrue(quote(player, clone).refused(), "a refused content is announced");

                // Un opérateur, sans la Plume, copie ce qu'il veut.
                chest(level, from, List.of(new ItemStack(ModItems.PHOENIX_QUILL)));
                level.removeBlockEntity(to);
                level.setBlockAndUpdate(to, Blocks.AIR.defaultBlockState());
                level.getServer().getCommands().performPrefixedCommand(player.createCommandSourceStack().withPermission(PermissionSet.ALL_PERMISSIONS), clone);
                h.assertTrue(level.getBlockState(to).is(Blocks.CHEST), "commands typed without the quill are free");
            } finally {
                for (BlockPos pos : List.of(from, to)) {
                    level.removeBlockEntity(pos);
                    level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                }
                player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                AttributeUtils.changeHealthBy(player, max - player.getMaxHealth());
                player.setExperienceLevels(levels);
                player.experienceProgress = progress;
            }
            return TestResult.pass();
        }));
    }

    private static QuillPricePayload quote(ServerPlayer player, String command) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PHOENIX_QUILL));
        return ModNetworking.quillPrice(player, command);
    }

    private static String at(BlockPos pos) {
        return pos.getX() + " " + pos.getY() + " " + pos.getZ();
    }

    private static void chest(ServerLevel level, BlockPos pos, List<ItemStack> content) {
        level.removeBlockEntity(pos);
        level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
        var chest = (ChestBlockEntity) level.getBlockEntity(pos);
        for (int i = 0; i < content.size(); i++) chest.setItem(i, content.get(i).copy());
    }

    /** Copie un coffre avec la Plume et rend la part de vie max payée. */
    private static float paid(TestContext ctx, String command, BlockPos from, BlockPos to, List<ItemStack> content) {
        return paid(ctx, command, from, to, content, false);
    }

    private static float paid(TestContext ctx, String command, BlockPos from, BlockPos to, List<ItemStack> content, boolean target) {
        ServerPlayer player = ctx.player();
        chest(ctx.level(), from, content);
        ctx.level().removeBlockEntity(to);
        ctx.level().setBlockAndUpdate(to, Blocks.AIR.defaultBlockState());
        if (target) chest(ctx.level(), to, List.of());
        player.setExperienceLevels(ModConfig.get().xp_command_price);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.PHOENIX_QUILL));
        double before = player.getAttributeValue(Attributes.MAX_HEALTH);
        BlockState untouched = ctx.level().getBlockState(to);
        QuillPricePayload quote = ModNetworking.quillPrice(player, command);
        ctx.helper().assertTrue(ctx.level().getBlockState(to) == untouched && player.getMainHandItem().is(ModItems.PHOENIX_QUILL), "asking the price does nothing");
        ModNetworking.useQuill(player, command);
        double lost = before - player.getAttributeValue(Attributes.MAX_HEALTH);
        AttributeUtils.changeHealthBy(player, lost);
        float share = Math.round(lost / before * 100) / 100F;
        ctx.helper().assertEquals(quote.refused() ? 0 : Math.round(quote.cost() / before * 100) / 100F, share, "the price shown is the price paid");
        return share;
    }

    private static TestResult testInfinityPrice(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        return MiasmaTests.inSurvival(ctx, () -> {
            float max = player.getMaxHealth();
            double price = ModConfig.get().max_health_lost_per_effect;
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 1000));
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, 1000));
            try {
                h.assertFalse(AttributeUtils.canLoseHealth(player, max), "spending every heart is deadly");

                ModConfig.get().max_health_lost_per_effect = max;
                // Un effet que Contre-effet refuserait ne compte pas dans le prix.
                player.addEffect(new MobEffectInstance(ModEffects.COUNTER_EFFECT, 1000));
                instant(player, ModEffects.INFINITY);
                h.assertEquals(max, player.getMaxHealth(), "refused effects are free");
                player.removeEffect(ModEffects.COUNTER_EFFECT);

                ModConfig.get().max_health_lost_per_effect = (max - 2.0) / 2.0;
                instant(player, ModEffects.INFINITY);
                h.assertEquals(-1, player.getEffect(MobEffects.SPEED).getDuration(), "the last heart is enough to live");
                h.assertEquals(2.0F, player.getMaxHealth(), "and the full price is paid");
            } finally {
                ModConfig.get().max_health_lost_per_effect = price;
                AttributeUtils.changeHealthBy(player, max - player.getMaxHealth());
            }
            return TestResult.pass();
        });
    }

    private static TestResult testInfinityRefusals(TestContext ctx) {
        ServerPlayer player = ctx.player();
        return MiasmaTests.inSurvival(ctx, () -> {
            float max = player.getMaxHealth();
            for (Holder<MobEffect> effect : List.of(ModEffects.XP_LIFE, ModEffects.PURIFICATION)) {
                player.addEffect(new MobEffectInstance(effect, 1000));
                instant(player, ModEffects.INFINITY);
                ctx.helper().assertTrue(player.getEffect(effect).getDuration() > 0, effect.getRegisteredName() + " stays finite");
            }
            ctx.helper().assertEquals(max, player.getMaxHealth(), "and costs nothing");
            return TestResult.pass();
        });
    }

    private static TestResult testAmounts(TestContext ctx) {
        var h = ctx.helper();
        ServerPlayer player = ctx.player();
        Map<Holder<Potion>, int[]> expected = Map.of(
                ModPotions.RESURRECTION, new int[]{1, 1}, ModPotions.DEATH, new int[]{8, 0}, ModPotions.GIANT, new int[]{64, 8});
        var recipes = ctx.level().getServer().getRecipeManager();
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            expected.forEach((potion, amounts) -> {
                for (Item dipped : List.of(Items.ARROW, ModItems.ALCHEMICAL_STONE)) {
                    boolean arrow = dipped == Items.ARROW;
                    int most = amounts[arrow ? 0 : 1];
                    if (most == 0) continue;
                    Item filled = arrow ? Items.TIPPED_ARROW : ModItems.ALCHEMICAL_STONE;
                    ItemStack before = player.getMainHandItem();
                    ctx.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                    useOn(player, PotionContents.createItemStack(Items.POTION, potion), pos);
                    int size = arrow ? 64 : 8;
                    useOn(player, new ItemStack(dipped, size), pos);
                    h.assertEquals(size - most, player.getMainHandItem().is(dipped) && !player.getMainHandItem().getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects()
                            ? player.getMainHandItem().getCount() : 0, potion.getRegisteredName() + " in a cauldron, " + dipped);
                    player.getInventory().clearOrCountMatchingItems(stack -> stack.is(filled) && stack.has(DataComponents.POTION_CONTENTS), false, -1, player.inventoryMenu.getCraftSlots());
                    player.setItemInHand(InteractionHand.MAIN_HAND, before);

                    List<ItemStack> grid = new ArrayList<>(Collections.nCopies(9, new ItemStack(dipped)));
                    grid.set(4, PotionContents.createItemStack(arrow ? Items.LINGERING_POTION : Items.POTION, potion));
                    CraftingInput input = CraftingInput.of(3, 3, grid);
                    var recipe = recipes.getRecipeFor(RecipeType.CRAFTING, input, ctx.level()).orElseThrow().value();
                    int crafted = recipe.assemble(input).getCount();
                    h.assertEquals(Math.min(8, most), crafted, potion.getRegisteredName() + " at a crafting table, " + dipped);
                    h.assertEquals(8 - crafted, recipe.getRemainingItems(input).stream().filter(stack -> stack.is(dipped)).mapToInt(ItemStack::getCount).sum(), "the others are kept");
                }
            });
            return TestResult.pass();
        }));
    }

    private static TestResult testElixirForms(TestContext ctx) {
        var h = ctx.helper();
        ServerPlayer player = ctx.player();
        var recipes = ctx.level().getServer().getRecipeManager();
        for (Holder<Potion> elixir : List.of(ModPotions.PERM_HEALTH, ModPotions.PERM_SPEED, ModPotions.PERM_STRENGTH)) {
            String name = elixir.getRegisteredName();
            ItemStack drink = PotionContents.createItemStack(Items.POTION, elixir), splash = PotionContents.createItemStack(Items.SPLASH_POTION, elixir);
            h.assertFalse(Bans.isUnobtainable(drink), name + " can be drunk");
            for (Item form : List.of(Items.SPLASH_POTION, Items.LINGERING_POTION, ModItems.BREAKABLE_POTION, Items.TIPPED_ARROW))
                h.assertTrue(Bans.isUnobtainable(PotionContents.createItemStack(form, elixir)), name + " has no " + form);
            Map.of(Items.GUNPOWDER, drink, Items.DRAGON_BREATH, splash, Items.AMETHYST_SHARD, splash).forEach((reagent, bottle) ->
                    h.assertTrue(recipes.getRecipeFor(RecipeType.BREWING, new BrewingInput(bottle, new ItemStack(reagent)), ctx.level()).isEmpty(), name + " with " + reagent));
            List<ItemStack> grid = new ArrayList<>(Collections.nCopies(9, new ItemStack(Items.ARROW)));
            grid.set(4, PotionContents.createItemStack(Items.LINGERING_POTION, elixir));
            h.assertTrue(recipes.getRecipeFor(RecipeType.CRAFTING, CraftingInput.of(3, 3, grid), ctx.level()).isEmpty(), name + " on arrows");
        }
        h.assertTrue(recipes.getRecipeFor(RecipeType.BREWING, new BrewingInput(PotionContents.createItemStack(Items.POTION, ModPotions.GIANT),
                new ItemStack(Items.GUNPOWDER)), ctx.level()).isPresent(), "other potions can still be thrown");
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            ctx.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            useOn(player, PotionContents.createItemStack(Items.POTION, ModPotions.PERM_HEALTH), pos);
            useOn(player, new ItemStack(Items.ARROW, 64), pos);
            h.assertEquals(64, player.getMainHandItem().getCount(), "a cauldron of elixir dips no arrow");
            return TestResult.pass();
        }));
    }

    private static TestResult testDoubleHealthOnce(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        return MiasmaTests.inSurvival(ctx, () -> {
            ItemStack potion = PotionContents.createItemStack(Items.POTION, ModPotions.STRONG_DOUBLE_HEALTH);
            player.setItemInHand(InteractionHand.MAIN_HAND, potion);
            player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 1000));
            instant(player, ModEffects.DOUBLE_HEALTH);
            float full = player.getAbsorptionAmount();
            h.assertEquals(player.getMaxHealth() * ModConfig.get().double_health_bonus, full, "a golden apple does not prevent it");

            player.setAbsorptionAmount(1.0F);
            instant(player, ModEffects.DOUBLE_HEALTH);
            h.assertEquals(1.0F, player.getAbsorptionAmount(), "not while a heart remains");
            player.gameMode.useItem(player, player.level(), potion, InteractionHand.MAIN_HAND);
            h.assertFalse(player.isUsingItem(), "the potion is kept");

            player.removeEffect(MobEffects.ABSORPTION);
            player.setAbsorptionAmount(0.0F);
            player.gameMode.useItem(player, player.level(), potion, InteractionHand.MAIN_HAND);
            h.assertTrue(player.isUsingItem(), "then it can be drunk again");
            player.stopUsingItem();
            instant(player, ModEffects.DOUBLE_HEALTH);
            h.assertEquals(full, player.getAbsorptionAmount(), "for its full effect");
            return TestResult.pass();
        });
    }

    private static TestResult testHeldDeath(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        return MiasmaTests.inSurvival(ctx, () -> {
            float max = player.getMaxHealth();
            for (Item form : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, ModItems.BREAKABLE_POTION, Items.TIPPED_ARROW)) {
                hold(player, PotionContents.createItemStack(form, ModPotions.DEATH));
                MobEffectInstance wither = player.getEffect(MobEffects.WITHER);
                h.assertTrue(wither != null && wither.isInfiniteDuration() && wither.isAmbient(), form + " withers");
                hold(player, ItemStack.EMPTY);
                h.assertFalse(player.hasEffect(MobEffects.WITHER), "until it is put away");
            }
            hold(player, PotionContents.createItemStack(Items.POTION, ModPotions.RESURRECTION));
            h.assertFalse(player.hasEffect(MobEffects.WITHER), "other potions are harmless");

            hold(player, PotionContents.createItemStack(Items.POTION, ModPotions.DEATH));
            instant(player, ModEffects.INFINITY);
            h.assertEquals(max, player.getMaxHealth(), "Infinity does not count it");
            hold(player, ItemStack.EMPTY);
            h.assertFalse(player.hasEffect(MobEffects.WITHER), "nor makes it last");

            player.addEffect(new MobEffectInstance(MobEffects.WITHER, 1000));
            hold(player, PotionContents.createItemStack(Items.POTION, ModPotions.DEATH));
            hold(player, ItemStack.EMPTY);
            h.assertTrue(player.hasEffect(MobEffects.WITHER), "a real Wither is not cured");
            player.removeEffect(MobEffects.WITHER);

            player.addEffect(new MobEffectInstance(ModEffects.PURIFICATION, 1000));
            hold(player, PotionContents.createItemStack(Items.POTION, ModPotions.DEATH));
            h.assertFalse(player.hasEffect(MobEffects.WITHER), "Purification protects");
            return TestResult.pass();
        });
    }

    private static TestResult testHeldPowers(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        return MiasmaTests.inSurvival(ctx, () -> {
            Map.of(ModPotions.INFINITY, ModEffects.SENESCENCE, ModPotions.ZEUS, ModEffects.HYDROPHOBIA, ModPotions.MIDAS, ModEffects.WEIGHT,
                    ModPotions.GHOST_WALK, MobEffects.WEAKNESS, ModPotions.XP_LIFE, ModEffects.XP_REDUCTION).forEach((potion, malus) -> {
                hold(player, PotionContents.createItemStack(Items.POTION, potion));
                h.assertTrue(player.hasEffect(malus), potion.getRegisteredName() + " gives " + malus.getRegisteredName());
                hold(player, ItemStack.EMPTY);
                h.assertTrue(player.getActiveEffects().isEmpty(), "and nothing once put away");
            });
            return TestResult.pass();
        });
    }

    private static TestResult testHeldAndMiasma(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        return MiasmaTests.inSurvival(ctx, () -> {
            Map.of(ModPotions.ACID, MobEffects.POISON, ModPotions.UNSTABLE, ModEffects.CLUMSINESS, ModPotions.COLD, MobEffects.MINING_FATIGUE).forEach((potion, malus) -> {
                String name = malus.getRegisteredName();
                MiasmaManager.set(player, 0.0F);
                hold(player, PotionContents.createItemStack(Items.POTION, potion));
                MiasmaManager.update(player);
                h.assertTrue(player.hasEffect(malus), "the Miasma leaves " + name + " to the held item");
                MiasmaManager.set(player, MiasmaManager.MAX);
                hold(player, ItemStack.EMPTY);
                h.assertTrue(player.hasEffect(malus), "the held item leaves " + name + " to the Miasma");
                MiasmaManager.set(player, 0.0F);
                MiasmaManager.update(player);
                h.assertFalse(player.hasEffect(malus), name + " ends once nothing wants it");
            });
            return TestResult.pass();
        });
    }

    private static void hold(ServerPlayer player, ItemStack stack) {
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        HeldEffects.update(player);
    }

    private static TestResult testBerserkExhaustion(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        return MiasmaTests.inSurvival(ctx, () -> {
            ItemStack potion = PotionContents.createItemStack(Items.POTION, ModPotions.LONG_BERSERK);
            player.addEffect(new MobEffectInstance(ModEffects.BERSERK, 100));
            player.addEffect(new MobEffectInstance(ModEffects.BERSERK, 1000, 1));
            h.assertEquals(100, player.getEffect(ModEffects.BERSERK).getDuration(), "rage is not extended");
            instant(player, ModEffects.MASKING);
            h.assertFalse(player.getEffect(ModEffects.BERSERK).isVisible(), "Masking still hides it");
            player.setItemInHand(InteractionHand.MAIN_HAND, potion);
            player.gameMode.useItem(player, player.level(), potion, InteractionHand.MAIN_HAND);
            h.assertFalse(player.isUsingItem(), "the potion is kept");

            player.removeAllEffects();
            player.addEffect(new MobEffectInstance(ModEffects.AFTERMATH, 100));
            player.addEffect(new MobEffectInstance(ModEffects.BERSERK, 100));
            h.assertFalse(player.hasEffect(ModEffects.BERSERK), "nor taken during its aftermath");
            player.removeAllEffects();
            player.addEffect(new MobEffectInstance(ModEffects.BERSERK, 100));
            h.assertTrue(player.hasEffect(ModEffects.BERSERK), "but it is afterwards");
            return TestResult.pass();
        });
    }

    private static TestResult testGiantSwing(TestContext ctx) {
        ServerPlayer player = ctx.player();
        return MiasmaTests.inSurvival(ctx, () -> {
            double normal = player.getAttributeValue(Attributes.ATTACK_SPEED);
            player.addEffect(new MobEffectInstance(ModEffects.GIANT, 100, 3));
            double giant = player.getAttributeValue(Attributes.ATTACK_SPEED), least = normal * ModConfig.get().giant_attack_speed_min;
            ctx.helper().assertTrue(Math.abs(giant - least) < 0.001, "attack speed " + giant + ", expected " + least);
            return TestResult.pass();
        });
    }

    private static TestResult testAgeBonusOnce(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        return AgingTests.withRestoredAging(player, () -> MiasmaTests.inSurvival(ctx, () -> {
            AgingManager.breakAgeless(player);
            AgingManager.setAge(player, AgingManager.matureEnd() + 10);
            player.removeAllEffects();
            float bonus = AgingManager.potionDurationMultiplier(player);
            h.assertTrue(bonus > 1.0F, "an old player has a bonus");

            player.addEffect(new MobEffectInstance(MobEffects.SPEED, 1000));
            int once = player.getEffect(MobEffects.SPEED).getDuration();
            h.assertEquals((int) (1000 * bonus), once, "a drunk potion gets the bonus");
            instant(player, ModEffects.MASKING);
            instant(player, ModEffects.MASKING);
            h.assertEquals(once, player.getEffect(MobEffects.SPEED).getDuration(), "Masking keeps the duration");

            player.removeAllEffects();
            player.addEffect(new MobEffectInstance(MobEffects.SPEED, ModConfig.get().reactivation_max_duration / 2));
            instant(player, ModEffects.REACTIVATION);
            h.assertTrue(player.getEffect(MobEffects.SPEED).getDuration() <= ModConfig.get().reactivation_max_duration, "Reactivation respects its limit");
            return TestResult.pass();
        }));
    }

    private static TestResult testFreezing(TestContext ctx) {
        return MiasmaTests.onPlatform(ctx, pos -> {
            ServerLevel level = ctx.level();
            BlockState chest = Blocks.CHEST.defaultBlockState().setValue(BlockStateProperties.WATERLOGGED, true);
            level.setBlock(pos, chest, 2);
            level.setBlock(pos.north(), Blocks.WATER.defaultBlockState(), 2);
            ((TerrainEffect) MobEffects.FREEZING.value()).useOnBlock(level, pos, 1, 0);
            ctx.helper().assertTrue(level.getBlockState(pos).is(Blocks.CHEST), "a waterlogged chest stays");
            ctx.helper().assertTrue(level.getBlockState(pos.north()).is(Blocks.BRITTLE_ICE), "a water source freezes, brittle at the edge");
            return TestResult.pass();
        });
    }

    private static TestResult testUnstable(TestContext ctx) {
        var h = ctx.helper();
        List<Holder<MobEffect>> others = List.of(MobEffects.SPEED, MobEffects.POISON, ModEffects.GIANT, ModEffects.ACID, ModEffects.LOVE);
        ItemStack unstable = PotionContents.createItemStack(Items.POTION, ModPotions.UNSTABLE);
        int fuse = ModConfig.get().unstable_cauldron_fuse;
        return MiasmaTests.onPlatform(ctx, pos -> MiasmaTests.inSurvival(ctx, () -> {
            for (Holder<MobEffect> other : others) {
                ctx.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                useOn(ctx.player(), PotionContents.createItemStack(Items.POTION, Holder.direct(
                        new net.minecraft.world.item.alchemy.Potion("test", new MobEffectInstance(other, 600)))), pos);
                h.assertFalse(ctx.level().getBlockState(pos).is(Blocks.CAULDRON), "the first potion is poured");
                useOn(ctx.player(), unstable.copy(), pos);
                h.assertTrue(ctx.player().getMainHandItem().isEmpty(), "the potion is used up");
                h.assertTrue(cauldronHolds(ctx, pos, ModPotions.UNSTABLE), "it becomes an Unstable potion with " + other.getRegisteredName());
                tickCauldron(ctx, pos, fuse);
                h.assertFalse(ctx.level().getBlockState(pos).isAir(), "it only smokes at first");
                tickCauldron(ctx, pos, 1);
                h.assertTrue(ctx.level().getBlockState(pos).isAir(), "then it explodes with " + other.getRegisteredName());
            }
            ctx.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            useOn(ctx.player(), unstable.copy(), pos);
            tickCauldron(ctx, pos, fuse);
            useOn(ctx.player(), unstable.copy(), pos);
            h.assertFalse(ctx.level().getBlockState(pos).isAir(), "not yet");
            tickCauldron(ctx, pos, 1);
            h.assertTrue(ctx.level().getBlockState(pos).isAir(), "it explodes when poured alone, and more of it does not delay it");

            Inventory inventory = ctx.player().getInventory();
            List<ItemStack> kept = new ArrayList<>();
            for (int slot = 0; slot < inventory.getContainerSize(); slot++) kept.add(inventory.getItem(slot));
            try {
                for (ItemStack tool : List.of(new ItemStack(Items.GLASS_BOTTLE), new ItemStack(ModItems.ALCHEMICAL_STONE), new ItemStack(Items.ARROW))) {
                    ctx.level().setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
                    useOn(ctx.player(), unstable.copy(), pos);
                    tickCauldron(ctx, pos, fuse);
                    inventory.clearContent();
                    useOn(ctx.player(), tool, pos);
                    h.assertTrue(inventory.contains(stack -> BrewingCauldronBlock.isUnstable(stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).getAllEffects())), "saved with " + tool);
                    tickCauldron(ctx, pos, 2);
                    h.assertTrue(ctx.level().getBlockState(pos).is(Blocks.CAULDRON), "an emptied cauldron is safe");
                }
            } finally {
                for (int slot = 0; slot < kept.size(); slot++) inventory.setItem(slot, kept.get(slot));
            }

            useOn(ctx.player(), unstable.copy(), pos);
            tickCauldron(ctx, pos, fuse);
            BlockEntity saved = ctx.level().getBlockEntity(pos);
            BlockEntity loaded = BlockEntity.loadStatic(pos, saved.getBlockState(), saved.saveWithFullMetadata(ctx.level().registryAccess()), ctx.level().registryAccess());
            ctx.level().setBlockEntity(loaded);
            tickCauldron(ctx, pos, 1);
            h.assertTrue(ctx.level().getBlockState(pos).isAir(), "the fuse survives a reload");
            ctx.level().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(8)).forEach(ItemEntity::discard);

            // L'ordre des effets d'un mélange suit celui des potions : le premier choisit la pierre chargée.
            var mixed = CombinationUtils.combineEffect(List.of(new MobEffectInstance(ModEffects.ACID, 600), new MobEffectInstance(MobEffects.SPEED, 600)));
            h.assertTrue(mixed.getFirst().is(ModEffects.ACID), "the order is kept");
            return TestResult.pass();
        }));
    }

    private static boolean cauldronHolds(TestContext ctx, BlockPos pos, Holder<Potion> potion) {
        return ctx.level().getBlockEntity(pos) instanceof BrewingCauldronBlockEntity cauldron && cauldron.getPotionContents().is(potion);
    }

    /** Fait vieillir le chaudron, tant qu'il est là. */
    private static void tickCauldron(TestContext ctx, BlockPos pos, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            BlockState state = ctx.level().getBlockState(pos);
            if (!(ctx.level().getBlockEntity(pos) instanceof BrewingCauldronBlockEntity cauldron)) return;
            state.getTicker(ctx.level(), ModBlockEntities.BREWING_CAULDRON).tick(ctx.level(), pos, state, cauldron);
        }
    }

    private static TestResult testResurrectionAnchor(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        Vec3 origin = player.position();
        BlockPos anchor = player.blockPosition().offset(6, 0, 0);
        h.assertTrue(ModAttachments.RESURRECTION_ANCHOR.isPersistent(), "the anchor is saved with the player");
        try {
            h.clearEffects();
            TerrainEffect resurrection = (TerrainEffect) ModEffects.RESURRECTION.value();
            resurrection.useOnBlock(ctx.level(), player, anchor, Direction.UP, -1, 0);
            h.assertNotNull(player.getAttached(ModAttachments.RESURRECTION_ANCHOR), "the stone sets an anchor");
            player.removeEffect(ModEffects.RESURRECTION);
            h.assertNull(player.getAttached(ModAttachments.RESURRECTION_ANCHOR), "no effect, no anchor");

            resurrection.useOnBlock(ctx.level(), player, anchor, Direction.UP, -1, 0);
            AgingTests.lethalHit(ctx);
            h.assertTrue(player.isAlive(), "Resurrection saves the player");
            h.assertTrue(player.position().distanceTo(Vec3.atCenterOf(anchor)) < 2.0, "back at the anchor");
            h.assertNull(player.getAttached(ModAttachments.RESURRECTION_ANCHOR), "the anchor is used up");
            return TestResult.pass();
        } finally {
            h.clearEffects();
            player.setHealth(player.getMaxHealth());
            h.setPlayerPos(origin);
        }
    }

    private static TestResult testXpFractions(TestContext ctx) {
        ServerPlayer player = ctx.player();
        return AgingTests.withRestoredAging(player, () -> {
            ctx.helper().clearEffects();
            AgingManager.breakAgeless(player);
            AgingManager.setAge(player, 0);
            int before = player.totalExperience;
            for (int i = 0; i < 20; i++) player.giveExperiencePoints(1);
            int gained = player.totalExperience - before;
            player.giveExperiencePoints(-gained);
            float expected = 20 * AgingManager.xpMultiplier(player);
            ctx.helper().assertTrue(Math.abs(gained - expected) <= 1.0F, "20 orbs of one point give " + gained);
            return TestResult.pass();
        });
    }

    private static TestResult testHorcruxWeathering(TestContext ctx) {
        Map<String, String> natural = Map.of(
                "minecraft:copper_block", "minecraft:oxidized_copper",
                "minecraft:waxed_exposed_copper", "minecraft:exposed_copper",
                "minecraft:grass_block", "minecraft:dirt",
                "minecraft:crimson_nylium", "minecraft:netherrack",
                "minecraft:red_concrete_powder", "minecraft:red_concrete",
                "minecraft:tube_coral_block", "minecraft:dead_tube_coral_block");
        natural.forEach((from, to) -> ctx.helper().assertTrue(HorcruxManager.isNaturalChange(from, to), from + " may become " + to));
        for (String to : List.of("minecraft:air", "minecraft:stone", "minecraft:cut_copper", "minecraft:water"))
            ctx.helper().assertFalse(HorcruxManager.isNaturalChange("minecraft:copper_block", to), "destroyed when replaced by " + to);
        ctx.helper().assertFalse(HorcruxManager.isNaturalChange("minecraft:grass_block", "minecraft:air"), "a mined block is destroyed");
        return TestResult.pass();
    }

    private static TestResult testAsthma(TestContext ctx) {
        ServerPlayer player = ctx.player();
        return MiasmaTests.inSurvival(ctx, () -> {
            int air = player.getAirSupply();
            boolean ground = player.onGround();
            try {
                player.addEffect(new MobEffectInstance(ModEffects.ASTHMA, 200));
                player.setAirSupply(10);
                for (int i = 0; i < 10; i++) {
                    player.setOnGround(false);
                    player.doTick();
                    ctx.helper().assertTrue(player.getAirSupply() >= 0, "air never drops below 0: " + player.getAirSupply());
                }
                return TestResult.pass();
            } finally {
                player.setAirSupply(air);
                player.setOnGround(ground);
            }
        });
    }

    private static TestResult testPregnancy(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        AABB around = player.getBoundingBox().inflate(3);
        ctx.level().getEntitiesOfClass(Cow.class, around).forEach(Entity::discard);
        return MiasmaTests.inSurvival(ctx, () -> {
            player.setAttached(ModAttachments.PREGNANCY_CHILD, EntityTypes.COW);
            player.addEffect(new MobEffectInstance(ModEffects.PREGNANT, 200));
            player.removeAllEffects();
            h.assertEquals(0, ctx.level().getEntitiesOfClass(Cow.class, around).size(), "milk ends it without a birth");
            h.assertNull(player.getAttached(ModAttachments.PREGNANCY_CHILD), "nothing is left of it");

            player.setAttached(ModAttachments.PREGNANCY_CHILD, EntityTypes.COW);
            player.addEffect(new MobEffectInstance(ModEffects.PREGNANT, 2));
            for (int i = 0; i < 4; i++) player.doTick();
            List<Cow> calves = ctx.level().getEntitiesOfClass(Cow.class, around);
            calves.forEach(Entity::discard);
            h.assertEquals(1, calves.size(), "a full term gives birth");
            h.assertTrue(calves.getFirst().isBaby(), "to a baby");
            return TestResult.pass();
        });
    }

    /** Une part de grossesse prise à la seringue n'emporte pas le petit : il reste à sa mère, et ne naît qu'une fois. */
    private static TestResult testMiscarriage(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        String pregnant = ModEffects.PREGNANT.value().getDescriptionId();
        return MiasmaTests.inSurvival(ctx, () -> {
            player.setAttached(ModAttachments.PREGNANCY_CHILD, EntityTypes.COW);
            player.addEffect(new MobEffectInstance(ModEffects.PREGNANT, 1000));
            h.assertEquals(pregnant, nameKey(player), "a real pregnancy keeps its name");

            ItemStack syringe = new ItemStack(ModItems.SYRINGE);
            player.setItemInHand(InteractionHand.MAIN_HAND, syringe);
            syringe.use(player.level(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(player.getEffect(ModEffects.PREGNANT).getDuration() < 1000, "the syringe takes a part");
            h.assertEquals(pregnant, nameKey(player), "the mother keeps her child");

            player.removeAllEffects();
            syringe.use(player.level(), player, InteractionHand.MAIN_HAND);
            h.assertTrue(player.hasEffect(ModEffects.PREGNANT), "the part is injected");
            h.assertEquals(pregnant + ".childless", nameKey(player), "without a child it is a miscarriage");
            return TestResult.pass();
        });
    }

    private static String nameKey(ServerPlayer player) {
        return ((net.minecraft.network.chat.contents.TranslatableContents) PregnantEffect.nameFor(player).getContents()).getKey();
    }

    private static TestResult testThrownTrident(TestContext ctx) {
        LivingEntity cow = ctx.helper().spawnLiving(EntityTypes.COW, new Vec3(3, 20, 0));
        ItemStack stack = new ItemStack(Items.TRIDENT);
        stack.set(ModDataComponents.IMBUED_EFFECT, new ImbuedEffect(MobEffects.POISON, 5, 0));
        ThrownTrident trident = new ThrownTrident(ctx.level(), ctx.player(), stack);
        try {
            trident.setPos(cow.getX() - 1.5, cow.getY() + 0.7, cow.getZ());
            trident.setDeltaMovement(1.5, 0, 0);
            ctx.level().addFreshEntity(trident);
            for (int i = 0; i < 3 && !cow.hasEffect(MobEffects.POISON); i++) trident.tick();
            ctx.helper().assertTrue(cow.hasEffect(MobEffects.POISON), "the thrown trident poisons");
            ctx.helper().assertEquals(4, trident.getWeaponItem().get(ModDataComponents.IMBUED_EFFECT).hitsRemaining(), "one hit is used");
            return TestResult.pass();
        } finally {
            cow.discard();
            trident.discard();
        }
    }

    private static TestResult testBagOut(TestContext ctx) {
        ServerPlayer player = ctx.player();
        var h = ctx.helper();
        Vec3 origin = player.position();
        ServerLevel pocket = ctx.level().getServer().getLevel(ModDimensions.POCKET_DIMENSION);
        List<ItemStack> saved = new java.util.ArrayList<>();
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) saved.add(player.getInventory().getItem(slot).copy());
        try {
            h.clearInventory();
            for (int id : new int[]{7, 8}) {
                ItemStack bag = new ItemStack(ModItems.ALCHEMICAL_BAG);
                bag.set(ModDataComponents.BAG_ID, id);
                bag.set(ModDataComponents.RETURN_LOCATION, new ReturnLocation(ctx.level().dimension(), origin.x, origin.y, origin.z));
                player.getInventory().setItem(id, bag);
            }
            player.getInventory().setItem(0, new ItemStack(Items.DIAMOND));
            player.setPosRaw(7002.5, 101, 2.5);
            AlchemicalBagItem.sendBagOut(pocket, player);
            player.setPosRaw(origin.x, origin.y, origin.z);

            h.assertTrue(player.getInventory().getItem(7).isEmpty(), "the bag of this room leaves the inventory");
            h.assertFalse(player.getInventory().getItem(8).isEmpty(), "another bag stays");
            h.assertFalse(player.getInventory().getItem(0).isEmpty(), "other items stay");
            List<ItemEntity> bags = ctx.level().getEntitiesOfClass(ItemEntity.class, new AABB(origin, origin).inflate(3),
                    item -> item.getItem().is(ModItems.ALCHEMICAL_BAG));
            bags.forEach(ItemEntity::discard);
            h.assertEquals(1, bags.size(), "the bag waits at the entrance");
            return TestResult.pass();
        } finally {
            player.setPosRaw(origin.x, origin.y, origin.z);
            for (int slot = 0; slot < saved.size(); slot++) player.getInventory().setItem(slot, saved.get(slot));
        }
    }
}
