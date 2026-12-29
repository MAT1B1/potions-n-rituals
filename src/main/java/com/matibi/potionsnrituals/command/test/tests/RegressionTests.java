package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlock;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlockEntity;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.datacomponent.ImbuedEffect;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.datacomponent.ReturnLocation;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.effect.custom.PregnantEffect;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.ModAlchemicalStone;
import com.matibi.potionsnrituals.item.custom.talisman.AlchemicalBagItem;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.util.CombinationUtils;
import com.matibi.potionsnrituals.util.CommandPricing;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.matibi.potionsnrituals.world.dimension.ModDimensions;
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
import net.minecraft.world.entity.animal.cow.Cow;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Un test par bug corrigé, pour qu'il ne revienne pas. */
public final class RegressionTests {

    static {
        TestRegistry.register("cauldron_refuses_charged_stones", RegressionTests::testChargedStone);
        TestRegistry.register("saved_stone_stacks_with_a_new_one", RegressionTests::testStoneStacking);
        TestRegistry.register("ghost_walk_survives_removal", RegressionTests::testGhostWalkRemoval);
        TestRegistry.register("quill_price_reads_the_real_command", RegressionTests::testQuillPrice);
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
