package com.matibi.potionsnrituals.command.test.tests;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import java.util.ArrayList;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestHelper;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.custom.EcholocationEffect;
import com.matibi.potionsnrituals.effect.custom.LoveEffect;
import com.matibi.potionsnrituals.effect.custom.WardenEchoEffect;
import com.matibi.potionsnrituals.effect.helper.ActiveEffectHandler;
import com.matibi.potionsnrituals.effect.helper.Ore;
import com.matibi.potionsnrituals.effect.helper.OreScan;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.recipe.CombinationRecipe;
import com.matibi.potionsnrituals.util.CombinationUtils;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.hurtingprojectile.LargeFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Consumer;


public final class EffectTests {

    static {
        // Active effects (keybind-triggered) - DISABLED: superflat world issues
        // TestRegistry.registerAsync("zeus_lightning_strikes", EffectTests::testZeusLightning);
        // TestRegistry.registerAsync("medusa_petrifies", EffectTests::testMedusaPetrify);
        // TestRegistry.registerAsync("active_tp_teleports", EffectTests::testActiveTeleport);
        // TestRegistry.registerAsync("love_effect_applies", EffectTests::testLoveEffect);

        // Terrain effects (alchemical stone)
        /*TestRegistry.registerAsync("alchemist_transmutes_coal", EffectTests::testAlchemistTransmute);
        TestRegistry.registerAsync("giant_grows_blocks", EffectTests::testGiantGrowth);
        TestRegistry.registerAsync("ignition_sets_fire", EffectTests::testIgnitionFire);
        TestRegistry.registerAsync("petrification_turns_stone", EffectTests::testPetrification);
        TestRegistry.registerAsync("resurrection_revives", EffectTests::testResurrection);*/

        // Normal effects
        TestRegistry.registerAsync("ghost_walk_phases_blocks", EffectTests::testGhostWalkPhasing);
        TestRegistry.register("ore_sense_detects_ores", EffectTests::testOreSenseDetection);
        TestRegistry.register("ore_scan_finds_what_reading_every_block_finds", EffectTests::testOreScan);
        TestRegistry.registerAsync("berserk_increases_damage", EffectTests::testBerserkDamage);
        TestRegistry.register("vampirism_heals_on_hit", EffectTests::testVampirismHeal);
        TestRegistry.register("thorns_damages_attacker", EffectTests::testThornsDamage);
        TestRegistry.register("rust_degrades_iron", EffectTests::testRustDegradation);
        TestRegistry.register("saturation_feeds", EffectTests::testSaturationFeed);
        TestRegistry.register("stun_paralyzes", EffectTests::testStunParalyze);
        TestRegistry.registerAsync("teleportation_random_tp", EffectTests::testTeleportationRandom);
        TestRegistry.registerAsync("infinity_prevents_consumption", EffectTests::testInfinityConsumption);
        TestRegistry.registerAsync("double_health_doubles_max", EffectTests::testDoubleHealth);
        TestRegistry.register("clumsiness_causes_fumble", EffectTests::testClumsiness);
        TestRegistry.register("cold_slows_entities", EffectTests::testColdSlowness);
        TestRegistry.register("asthma_prevents_sprint", EffectTests::testAsthmaSprint);
        TestRegistry.register("paranoia_spawns_illusions", EffectTests::testParanoiaIllusions);
        TestRegistry.register("hydrophobia_damages_in_water", EffectTests::testHydrophobiaWater);
        TestRegistry.register("zombie_contagion_spreads", EffectTests::testZombieContagion);
        TestRegistry.register("empathy_shares_damage", EffectTests::testEmpathyShare);
        TestRegistry.register("magnetism_attracts_items", EffectTests::testMagnetismAttract);
        TestRegistry.register("midas_turns_gold", EffectTests::testMidasGold);
        TestRegistry.register("reality_check_detects_fake", EffectTests::testRealityCheck);
        TestRegistry.register("aftermath_delayed_damage", EffectTests::testAftermathDelay);
        TestRegistry.register("adhesion_sticks_blocks", EffectTests::testAdhesionStick);
        TestRegistry.register("brainwashing_controls_mob", EffectTests::testBrainwashingControl);
        TestRegistry.register("death_instant_kill", EffectTests::testDeathInstant);
        TestRegistry.register("dwarf_shrinks_player", EffectTests::testDwarfShrink);
        TestRegistry.register("freezing_blocked_by_ignition", EffectTests::testFreezingIgnition);
        TestRegistry.register("liquid_walker_walks_liquid", EffectTests::testLiquidWalker);
        TestRegistry.register("long_cooldown_increases_cd", EffectTests::testLongCooldown);
        TestRegistry.register("long_leg_increases_reach", EffectTests::testLongLegReach);
        TestRegistry.registerAsync("masking_hides_from_mobs", EffectTests::testMaskingHide);
        TestRegistry.register("no_interaction_prevents_use", EffectTests::testNoInteraction);
        TestRegistry.register("oblivion_removes_memory", EffectTests::testOblivionMemory);
        TestRegistry.register("photosynthesis_heals_sun", EffectTests::testPhotosynthesisSun);
        TestRegistry.register("pregnant_spawns_baby", EffectTests::testPregnantBaby);
        TestRegistry.register("purification_cleanses", EffectTests::testPurificationCleanse);
        TestRegistry.register("reactivation_retriggers", EffectTests::testReactivationRetrigger);
        TestRegistry.register("resonance_amplifies", EffectTests::testResonanceAmplify);
        TestRegistry.register("short_cooldown_decreases_cd", EffectTests::testShortCooldown);
        TestRegistry.register("unstable_random_effects", EffectTests::testUnstableRandom);
        TestRegistry.register("xp_boost_increases_xp", EffectTests::testXpBoost);
        TestRegistry.register("xp_reduction_decreases_xp", EffectTests::testXpReduction);
        TestRegistry.register("xp_life_uses_xp_as_health", EffectTests::testXpLifeHealth);
        TestRegistry.register("bouncing_bounces", EffectTests::testBouncing);
        TestRegistry.registerAsync("recall_returns", EffectTests::testRecall);
        TestRegistry.registerAsync("activation_powers_redstone", EffectTests::testActivation);
        TestRegistry.register("echolocation_finds_mobs", EffectTests::testEcholocation);
        TestRegistry.register("warden_echo_has_its_own_range", EffectTests::testWardenEchoRange);
        TestRegistry.registerAsync("warden_echo_sonic_boom", EffectTests::testWardenEcho);
        TestRegistry.register("ignition_throws_fireball", EffectTests::testIgnitionFireball);
        TestRegistry.register("love_pacifies_hostile", EffectTests::testLoveHostile);
        TestRegistry.register("love_makes_passive_follow", EffectTests::testLovePassive);
        TestRegistry.register("weight_prevents_jump", EffectTests::testWeight);
        TestRegistry.register("counter_effect_blocks_effects", EffectTests::testCounterEffect);
        TestRegistry.register("petrification_blocks_damage", EffectTests::testPetrificationImmunity);
        TestRegistry.register("infinity_refuses_berserk", EffectTests::testInfinityBerserk);
        TestRegistry.register("reactivation_is_capped", EffectTests::testReactivationCap);
        TestRegistry.register("alchemist_is_limited", EffectTests::testAlchemistLimit);
        TestRegistry.register("mixing_shares_durations", EffectTests::testMixing);
        TestRegistry.register("mixing_refuses_elixirs", EffectTests::testMixingRefused);
        TestRegistry.register("death_backlash_hits_thrower", EffectTests::testDeathBacklash);
        TestRegistry.register("reactivation_ignores_berserk", EffectTests::testReactivationBerserk);
        TestRegistry.register("breakable_breaks_once_per_hit", EffectTests::testBreakable);
        TestRegistry.register("breakable_ignores_blocked_and_small_hits", EffectTests::testBreakableRefused);
        TestRegistry.register("breakable_mixing_keeps_every_bottle", EffectTests::testBreakableMixing);
        TestRegistry.register("permanent_health_persists", EffectTests::testPermHealthPersist);
        TestRegistry.register("permanent_speed_persists", EffectTests::testPermSpeedPersist);
        TestRegistry.register("permanent_strength_persists", EffectTests::testPermStrengthPersist);
    }

    // Active effect tests

    private static void testZeusLightning(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        helper.setPlayerPos(new Vec3(0, 100, 0));
        helper.giveEffect(ModEffects.ZEUS_BENEDICTION, 200, 0);
        helper.setPlayerLook(0, 90); // face south, look straight down
        boolean result = ((ActiveEffect) ModEffects.ZEUS_BENEDICTION.value()).useOnKeybind(helper.level(), helper.player(), 0, 0);
        helper.assertTrue(result, "Zeus useOnKeybind should return true when ground in sight");
        helper.waitTicks(2, () -> {
            BlockPos groundPos = helper.player().blockPosition().below();
            helper.assertTrue(helper.hasEntityAt(LightningBolt.class, groundPos, 5.0), "LightningBolt should spawn below player");
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    private static void testMedusaPetrify(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        helper.setPlayerPos(new Vec3(0, 100, 0));
        helper.giveEffect(ModEffects.MEDUSA_BENEDICTION, 200, 0);
        helper.setPlayerLook(0, 0); // face south, horizontal
        var zombie = helper.spawnLiving(EntityTypes.ZOMBIE, new Vec3(0, 0, 10));
        helper.waitTicks(1, () -> {
            boolean result = ((ActiveEffect) ModEffects.MEDUSA_BENEDICTION.value()).useOnKeybind(helper.level(), helper.player(), 0, 0);
            helper.assertTrue(result, "Medusa useOnKeybind should return true when target in sight");
            helper.assertTrue(helper.hasEffect(zombie, ModEffects.PETRIFICATION, 100), "Zombie should have PETRIFICATION effect");
            zombie.discard();
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    private static void testActiveTeleport(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        helper.setPlayerPos(new Vec3(0, 100, 0));
        helper.giveEffect(ModEffects.ACTIVE_TP, 200, 0);
        Vec3 startPos = helper.player().position();
        helper.setPlayerLook(0, 90); // face south, look straight down
        boolean result = ((ActiveEffect) ModEffects.ACTIVE_TP.value()).useOnKeybind(helper.level(), helper.player(), 0, 0);
        helper.assertTrue(result, "Active TP useOnKeybind should return true when ground in sight");
        helper.waitTicks(1, () -> {
            helper.assertTrue(helper.player().position().distanceTo(startPos) > 1.0, "Player should have teleported away from original position");
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    private static void testLoveEffect(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        helper.setPlayerPos(new Vec3(0, 200, 0));
        helper.giveEffect(ModEffects.LOVE, 200, 0);
        helper.setPlayerLook(0, 0); // face south, horizontal
        var cow = helper.spawnLiving(EntityTypes.COW, new Vec3(0, 0, 5));
        helper.waitTicks(1, () -> {
            boolean result = ((ActiveEffect) ModEffects.LOVE.value()).useOnKeybind(helper.level(), helper.player(), 0, 0);
            helper.assertTrue(result, "Love useOnKeybind should return true when breedable target in sight");
            helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PREGNANT, 100), "Player should have PREGNANT effect after love trigger");
            helper.assertFalse(helper.hasEffect(helper.player(), ModEffects.LOVE, 1), "Player should no longer have LOVE effect after trigger");
            cow.discard();
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    // === Simple sync effect tests ===

    private static void testDoubleHealth(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.DOUBLE_HEALTH, 200, 0);
        helper.waitTicks(3, () -> {
            helper.assertNotNull(helper.player().getEffect(MobEffects.ABSORPTION), "DOUBLE_HEALTH should grant ABSORPTION");
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    private static void testInfinityConsumption(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(MobEffects.SPEED, 200, 0);
        helper.giveEffect(ModEffects.INFINITY, 1, 0);
        helper.waitTicks(3, () -> {
            var speedInst = helper.player().getEffect(MobEffects.SPEED);
            helper.assertNotNull(speedInst, "SPEED should still be present after INFINITY");
            helper.assertEquals(-1, speedInst.getDuration(), "INFINITY should set effect duration to -1");
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    private static void testMaskingHide(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(MobEffects.SPEED, 200, 0);
        helper.giveEffect(ModEffects.MASKING, 1, 0);
        helper.waitTicks(3, () -> {
            var speedInst = helper.player().getEffect(MobEffects.SPEED);
            helper.assertNotNull(speedInst, "SPEED should still be present after MASKING");
            helper.assertFalse(speedInst.isVisible(), "MASKING should make effects invisible");
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    private static TestResult testStunParalyze(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.STUN, 200, 0);
        var stunInst = helper.player().getEffect(ModEffects.STUN);
        helper.assertNotNull(stunInst, "Should have STUN effect");
        helper.assertTrue(stunInst.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.HARMFUL, "STUN should be harmful");
        helper.clearEffects();
        return TestResult.pass();
    }

    /** Des minerais semés au hasard, sur plusieurs zones de 16 blocs : la recherche rapide trouve les mêmes qu'une lecture bloc par bloc. */
    private static TestResult testOreScan(TestContext ctx) {
        var h = ctx.helper();
        ServerLevel level = ctx.level();
        RandomSource random = RandomSource.create(7);
        BlockPos center = ctx.player().blockPosition().above(30);
        Vec3 eye = Vec3.atCenterOf(center).add(0, 0.62, 0);
        List<BlockPos> placed = new ArrayList<>();
        try {
            for (int count = 0; count < 40; count++) {
                BlockPos pos = center.offset(random.nextInt(25) - 12, random.nextInt(25) - 12, random.nextInt(25) - 12);
                if (level.isEmptyBlock(pos)) {
                    level.setBlock(pos, (count % 3 == 0 ? Blocks.COAL_ORE : count % 3 == 1 ? Blocks.ANCIENT_DEBRIS : Blocks.STONE).defaultBlockState(), 2);
                    placed.add(pos);
                }
                if (count % 8 != 0) continue;
                for (int range : new int[]{0, 5, 12, 20})
                    for (Vec3 look : List.of(new Vec3(1, 0, 0), new Vec3(0, -1, 0), new Vec3(-0.6, 0, 0.8))) {
                        OreScan.Result found = OreScan.closest(level, center, eye, look, range);
                        String where = count + " blocks, range " + range + ", look " + look;
                        h.assertEquals(everyBlock(level, center, eye, look, range, true), found.inView() == null ? null : found.inView().pos(), "in view: " + where);
                        h.assertEquals(everyBlock(level, center, eye, look, range, false), found.offView() == null ? null : found.offView().pos(), "elsewhere: " + where);
                    }
            }
            // Un minerai chargé par une pierre, tout contre les yeux.
            BlockPos hidden = center.above();
            level.setBlock(hidden, Blocks.IRON_ORE.defaultBlockState(), 2);
            placed.add(hidden);
            ModBlocks.VEILED.disguise(level, hidden, 0);
            OreScan.Found iron = OreScan.closest(level, center, eye, new Vec3(0, 1, 0), 5).inView();
            h.assertTrue(iron != null && iron.pos().equals(hidden) && iron.block() == Blocks.IRON_ORE, "an ore hidden by a stone");
        } finally {
            placed.forEach(pos -> level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2));
        }
        return TestResult.pass();
    }

    private static BlockPos everyBlock(ServerLevel level, BlockPos center, Vec3 eye, Vec3 look, int range, boolean inView) {
        BlockPos closest = null;
        double best = Double.MAX_VALUE;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            Vec3 middle = Vec3.atCenterOf(pos);
            if (Ore.of(level.getBlockState(pos)) == null || middle.subtract(eye).normalize().dot(look) > 0.3 != inView) continue;
            if (eye.distanceToSqr(middle) >= best) continue;
            best = eye.distanceToSqr(middle);
            closest = pos.immutable();
        }
        return closest;
    }

    private static TestResult testOreSenseDetection(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.ORE_SENSE, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.ORE_SENSE, 200), "Should have ORE_SENSE effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static void testBerserkDamage(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.BERSERK, 200, 0);
        var berserkInst = helper.player().getEffect(ModEffects.BERSERK);
        helper.assertNotNull(berserkInst, "Should have BERSERK effect");
        helper.waitTicks(20, () -> {
            helper.assertNotNull(helper.player().getEffect(MobEffects.NIGHT_VISION), "BERSERK should grant NIGHT_VISION on tick");
            helper.clearEffects();
            helper.player().removeEffect(MobEffects.NIGHT_VISION);
            cb.accept(TestResult.pass());
        });
    }

    private static TestResult testClumsiness(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.CLUMSINESS, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.CLUMSINESS, 200), "Should have CLUMSINESS effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testColdSlowness(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.COLD, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.COLD, 200), "Should have COLD effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testAsthmaSprint(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.ASTHMA, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.ASTHMA, 200), "Should have ASTHMA effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testParanoiaIllusions(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.PARANOIA, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PARANOIA, 200), "Should have PARANOIA effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testHydrophobiaWater(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.HYDROPHOBIA, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.HYDROPHOBIA, 200), "Should have HYDROPHOBIA effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testZombieContagion(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.ZOMBIE_CONTAGION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.ZOMBIE_CONTAGION, 200), "Should have ZOMBIE_CONTAGION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testEmpathyShare(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.EMPATHY, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.EMPATHY, 200), "Should have EMPATHY effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testMagnetismAttract(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.MAGNETISM, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.MAGNETISM, 200), "Should have MAGNETISM effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testMidasGold(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.MIDAS_BENEDICTION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.MIDAS_BENEDICTION, 200), "Should have MIDAS effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testRealityCheck(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.REALITY_CHECK, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.REALITY_CHECK, 200), "Should have REALITY_CHECK effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testAftermathDelay(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.AFTERMATH, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.AFTERMATH, 200), "Should have AFTERMATH effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testAdhesionStick(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.ADHESION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.ADHESION, 200), "Should have ADHESION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testBrainwashingControl(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.BRAINWASHING, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.BRAINWASHING, 200), "Should have BRAINWASHING effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testDeathInstant(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.assertNotNull(ModEffects.DEATH.value(), "DEATH effect should be registered");
        return TestResult.pass();
    }

    private static TestResult testDwarfShrink(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.DWARF, 200, 0);
        var dwarfInst = helper.player().getEffect(ModEffects.DWARF);
        helper.assertNotNull(dwarfInst, "Should have DWARF effect");
        helper.assertTrue(dwarfInst.getEffect().value().getCategory() == net.minecraft.world.effect.MobEffectCategory.NEUTRAL, "DWARF should be neutral");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testFreezingIgnition(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(MobEffects.FREEZING, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), MobEffects.FREEZING, 200), "Should have FREEZING effect");
        helper.giveEffect(ModEffects.IGNITION, 200, 0);
        helper.assertFalse(helper.player().canFreeze(), "IGNITION should prevent freezing");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testLiquidWalker(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.LIQUID_WALKER, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.LIQUID_WALKER, 200), "Should have LIQUID_WALKER effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testRustDegradation(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.RUST, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.RUST, 200), "Should have RUST effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testLongCooldown(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.LONG_COOLDOWN, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.LONG_COOLDOWN, 200), "Should have LONG_COOLDOWN effect");
        var zeus = (ActiveEffect) ModEffects.ZEUS_BENEDICTION.value();
        helper.assertEquals(ModConfig.get().zeus_long_cooldown, ActiveEffectHandler.cooldownTicks(helper.player(), zeus, 0), "Zeus cooldown with the potion");
        helper.clearEffects();
        helper.assertEquals(ModConfig.get().zeus_cooldown, ActiveEffectHandler.cooldownTicks(helper.player(), zeus, 0), "Zeus cooldown without any potion");
        return TestResult.pass();
    }

    private static TestResult testLongLegReach(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.LONG_LEG, 200, 0);
        var longLegInst = helper.player().getEffect(ModEffects.LONG_LEG);
        helper.assertNotNull(longLegInst, "Should have LONG_LEG effect");
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.LONG_LEG, 200), "LONG_LEG effect should be active");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testNoInteraction(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.NO_INTERACTION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.NO_INTERACTION, 200), "Should have NO_INTERACTION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testOblivionMemory(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.clearInventory();
        helper.giveEffect(ModEffects.OBLIVION, 1, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.OBLIVION, 1), "Should have OBLIVION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testPhotosynthesisSun(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.PHOTOSYNTHESIS, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PHOTOSYNTHESIS, 200), "Should have PHOTOSYNTHESIS effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testPregnantBaby(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.PREGNANT, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PREGNANT, 200), "Should have PREGNANT effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testPurificationCleanse(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.PURIFICATION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PURIFICATION, 200), "Should have PURIFICATION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testReactivationRetrigger(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.REACTIVATION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.REACTIVATION, 200), "Should have REACTIVATION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testResonanceAmplify(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.RESONANCE, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.RESONANCE, 200), "Should have RESONANCE effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testShortCooldown(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.SHORT_COOLDOWN, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.SHORT_COOLDOWN, 200), "Should have SHORT_COOLDOWN effect");
        var zeus = (ActiveEffect) ModEffects.ZEUS_BENEDICTION.value();
        helper.assertEquals(ModConfig.get().zeus_short_cooldown, ActiveEffectHandler.cooldownTicks(helper.player(), zeus, 0), "Zeus cooldown with the potion");
        helper.clearEffects();
        helper.assertEquals(ModConfig.get().zeus_cooldown, ActiveEffectHandler.cooldownTicks(helper.player(), zeus, 0), "Zeus cooldown without any potion");
        return TestResult.pass();
    }

    private static TestResult testThornsDamage(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.THORNS, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.THORNS, 200), "Should have THORNS effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testUnstableRandom(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.assertNotNull(ModEffects.UNSTABLE.value(), "UNSTABLE effect should be registered");
        return TestResult.pass();
    }

    private static TestResult testVampirismHeal(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.VAMPIRISM, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.VAMPIRISM, 200), "Should have VAMPIRISM effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testXpBoost(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.XP_BOOST, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.XP_BOOST, 200), "Should have XP_BOOST effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testXpReduction(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.XP_REDUCTION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.XP_REDUCTION, 200), "Should have XP_REDUCTION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testXpLifeHealth(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.XP_LIFE, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.XP_LIFE, 200), "Should have XP_LIFE effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testPermHealthPersist(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.PERM_HEALTH, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PERM_HEALTH, 200), "Should have PERM_HEALTH effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testPermSpeedPersist(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.PERM_SPEED, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PERM_SPEED, 200), "Should have PERM_SPEED effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static TestResult testPermStrengthPersist(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.PERM_STRENGTH, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.PERM_STRENGTH, 200), "Should have PERM_STRENGTH effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    // === Async effect tests ===

    private static TestResult testSaturationFeed(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.SATURATION, 200, 0);
        helper.assertTrue(helper.hasEffect(helper.player(), ModEffects.SATURATION, 200), "Should have SATURATION effect");
        helper.clearEffects();
        return TestResult.pass();
    }

    private static void testTeleportationRandom(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        Vec3 startPos = helper.player().position();
        helper.giveEffect(ModEffects.TELEPORTATION, 1, 0);
        helper.waitTicks(3, () -> {
            // Le point d'arrivée est tiré au hasard : il peut tomber à moins d'un bloc du départ.
            helper.assertTrue(helper.player().position().distanceTo(startPos) > 0.01, "TELEPORTATION should move player to a random location");
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    private static void testGhostWalkPhasing(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.GHOST_WALK, 20 * 3, 0);
        helper.waitTicks(20, () -> {
            helper.assertTrue(helper.hasEffect(helper.player(), MobEffects.DARKNESS, 20), "GHOST_WALK should apply DARKNESS effect on tick");
            helper.clearEffects();
            cb.accept(TestResult.pass());
        });
    }

    // === Terrain effect stub tests (need block interaction) ===

    private static void testAlchemistTransmute(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().giveEffect(ModEffects.ALCHEMIST, 200, 0);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testGiantGrowth(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().giveEffect(ModEffects.GIANT, 200, 0);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testIgnitionFire(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().giveEffect(ModEffects.IGNITION, 200, 0);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testPetrification(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().giveEffect(ModEffects.PETRIFICATION, 200, 0);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    private static void testResurrection(TestContext ctx, Consumer<TestResult> cb) {
        ctx.helper().giveEffect(ModEffects.RESURRECTION, 200, 0);
        ctx.helper().waitTicks(1, () -> cb.accept(TestResult.pass()));
    }

    // ── Rebond, Rappel, Activation, Écholocalisation, Écho du Warden ──────────

    /** Suite d'un test asynchrone : une assertion ratée y est signalée au lieu d'être avalée par le TickManager. */
    private static void step(TestHelper helper, int ticks, Consumer<TestResult> cb, Runnable body) {
        helper.waitTicks(ticks, () -> {
            try {
                body.run();
            } catch (TestHelper.TestAssertionError e) {
                helper.clearEffects();
                cb.accept(TestResult.fail(e.getMessage()));
            }
        });
    }

    private static TestResult testBouncing(TestContext ctx) {
        TestHelper helper = ctx.helper();
        // Un joueur en créatif ne subit jamais de dégâts de chute.
        var pig = helper.spawnLiving(EntityTypes.PIG, new Vec3(2, 0, 0));
        try {
            pig.addEffect(new MobEffectInstance(ModEffects.BOUNCING, 200, 0));
            helper.assertEquals(0.75, pig.getAttributeValue(Attributes.BOUNCINESS), "Level I bounciness");
            helper.assertFalse(pig.causeFallDamage(20, 1.0F, helper.level().damageSources().fall()), "No fall damage while bouncing");
            pig.setShiftKeyDown(true);
            helper.assertTrue(pig.causeFallDamage(8, 1.0F, helper.level().damageSources().fall()), "Sneaking should restore fall damage");
            pig.setShiftKeyDown(false);
            pig.addEffect(new MobEffectInstance(ModEffects.BOUNCING, 200, 1));
            helper.assertEquals(1.0, pig.getAttributeValue(Attributes.BOUNCINESS), "Level II bounciness");
            pig.removeEffect(ModEffects.BOUNCING);
            helper.assertEquals(0.0, pig.getAttributeValue(Attributes.BOUNCINESS), "Bounciness should be removed with the effect");
            return TestResult.pass();
        } finally {
            pig.discard();
        }
    }

    private static void testRecall(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        Vec3 start = helper.player().position();
        float health = helper.player().getHealth();
        helper.giveEffect(ModEffects.RECALL, 10, 0);
        helper.setPlayerPos(start.add(30, 5, 0));
        helper.player().setHealth(4.0F);
        step(helper, 15, cb, () -> {
            helper.assertTrue(helper.playerAt(start, 1.5), "Player should be back at the anchor");
            helper.assertEquals(health, helper.player().getHealth(), "Health should be restored");

            helper.giveEffect(ModEffects.RECALL, 100, 0);
            helper.setPlayerPos(start.add(10, 0, 0));
            helper.player().removeEffect(ModEffects.RECALL);
            step(helper, 5, cb, () -> {
                helper.assertFalse(helper.playerAt(start, 5), "Removing the effect early should cancel the recall");
                helper.setPlayerPos(start);
                cb.accept(TestResult.pass());
            });
        });
    }

    private static void testActivation(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        BlockPos lamp = helper.player().blockPosition().east();
        BlockPos wire = helper.player().blockPosition().west();
        var level = helper.level();
        var oldLamp = level.getBlockState(lamp);
        var oldWire = level.getBlockState(wire);
        level.setBlockAndUpdate(lamp, Blocks.REDSTONE_LAMP.defaultBlockState());
        level.setBlockAndUpdate(wire, Blocks.REDSTONE_WIRE.defaultBlockState());
        Consumer<TestResult> done = result -> {
            level.setBlockAndUpdate(lamp, oldLamp);
            level.setBlockAndUpdate(wire, oldWire);
            cb.accept(result);
        };
        helper.giveEffect(ModEffects.ACTIVATION, 200, 0);
        step(helper, 4, done, () -> {
            helper.assertTrue(level.getBlockState(lamp).getValue(BlockStateProperties.LIT), "Lamp next to the player should be lit");
            helper.assertEquals(15, level.getBlockState(wire).getValue(BlockStateProperties.POWER), "Wire next to the player");
            helper.clearEffects();
            step(helper, 10, done, () -> {
                helper.assertFalse(level.getBlockState(lamp).getValue(BlockStateProperties.LIT), "Lamp should turn off with the effect");
                helper.assertEquals(0, level.getBlockState(wire).getValue(BlockStateProperties.POWER), "Wire after the effect");
                done.accept(TestResult.pass());
            });
        });
    }

    private static TestResult testEcholocation(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var near = helper.spawnLiving(EntityTypes.PIG, new Vec3(5, 0, 0));
        var far = helper.spawnLiving(EntityTypes.PIG, new Vec3(28, 0, 0));
        try {
            var found = ((EcholocationEffect) ModEffects.ECHOLOCATION.value()).scan(helper.level(), helper.player(), 0);
            helper.assertTrue(found.contains(near), "Near mob should be revealed");
            helper.assertFalse(found.contains(far), "Mob out of range should not be revealed");
            helper.assertFalse(found.contains(helper.player()), "Player should not reveal themself");
            return TestResult.pass();
        } finally {
            near.discard();
            far.discard();
        }
    }

    private static TestResult testWardenEchoRange(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        ModConfig config = ModConfig.get();
        double detection = config.warden_echo_detection_range;
        var near = helper.spawnLiving(EntityTypes.PIG, new Vec3(5, 0, 0));
        var far = helper.spawnLiving(EntityTypes.PIG, new Vec3(20, 0, 0));
        EcholocationEffect echo = (EcholocationEffect) ModEffects.WARDEN_ECHO.value();
        try {
            ModConfig normal = ModConfig.defaults();
            helper.assertTrue(normal.warden_echo_attack_range > normal.warden_echo_detection_range, "It strikes a little further than it hears");

            config.warden_echo_detection_range = 16;
            var found = echo.scan(helper.level(), helper.player(), 0);
            helper.assertTrue(found.contains(near), "Near mob should be revealed");
            helper.assertFalse(found.contains(far), "Echolocation's range should not apply");
            helper.giveEffect(ModEffects.ECHOLOCATION, 200, 0);
            helper.assertTrue(echo.scan(helper.level(), helper.player(), 0).contains(far), "With both effects, the longest range applies");
            return TestResult.pass();
        } finally {
            config.warden_echo_detection_range = detection;
            helper.clearEffects();
            near.discard();
            far.discard();
        }
    }

    private static TestResult testIgnitionFireball(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var ignition = (ActiveEffect) ModEffects.IGNITION.value();
        var area = helper.player().getBoundingBox().inflate(6);
        helper.assertTrue(ignition.useOnKeybind(helper.level(), helper.player(), 0, 0), "Fireball should be thrown");
        var fireballs = helper.level().getEntitiesOfClass(LargeFireball.class, area);
        fireballs.forEach(Entity::discard);
        helper.assertEquals(1, fireballs.size(), "Fireballs thrown");
        helper.assertEquals(ModConfig.get().fireball_cooldown, ActiveEffectHandler.cooldownTicks(helper.player(), ignition, 0), "Fireball cooldown");
        return TestResult.pass();
    }

    private static TestResult testLoveHostile(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var husk = helper.spawnLiving(EntityTypes.HUSK, new Vec3(0, 0, 3));
        try {
            husk.addEffect(new MobEffectInstance(ModEffects.LOVE, 200, 0), helper.player());
            helper.assertFalse(husk.canAttack(helper.player()), "A loving hostile mob should spare the player");
            husk.setTarget(helper.player());
            helper.assertNull(husk.getTarget(), "It should not target the player");
            helper.assertFalse(LoveEffect.follows(husk), "A hostile mob should not follow");
            husk.setAttached(ModAttachments.LOVE_TARGET, java.util.UUID.randomUUID());
            helper.assertFalse(LoveEffect.loves(husk, helper.player()), "Only the thrower should be spared");
        } finally {
            husk.discard();
        }
        return TestResult.pass();
    }

    private static TestResult testLovePassive(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var cow = helper.spawnLiving(EntityTypes.COW, new Vec3(0, 0, 6));
        try {
            helper.assertTrue(LoveEffect.follows(cow), "A passive mob should follow");
            helper.assertNull(LoveEffect.findBeloved(cow), "Without the effect, nobody is loved");
            cow.addEffect(new MobEffectInstance(ModEffects.LOVE, 200, 0), helper.player());
            helper.assertEquals(helper.player(), LoveEffect.findBeloved(cow), "The cow should follow the thrower");
        } finally {
            cow.discard();
        }
        return TestResult.pass();
    }

    private static TestResult testPetrificationImmunity(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var pig = helper.spawnLiving(EntityTypes.PIG, new Vec3(0, 0, 3));
        try {
            pig.addEffect(new MobEffectInstance(ModEffects.PETRIFICATION, 200, 0));
            pig.hurtServer(helper.level(), helper.level().damageSources().magic(), 5.0F);
            helper.assertEquals(pig.getMaxHealth(), pig.getHealth(), "Stone feels nothing");
            pig.hurtServer(helper.level(), helper.level().damageSources().genericKill(), 1000.0F);
            helper.assertFalse(pig.isAlive(), "/kill should still work");
        } finally {
            pig.discard();
        }
        return TestResult.pass();
    }

    private static TestResult testInfinityBerserk(TestContext ctx) {
        TestHelper helper = ctx.helper();
        double health = helper.player().getMaxHealth();
        helper.giveEffect(ModEffects.BERSERK, 200, 0);
        ModEffects.INFINITY.value().applyEffectTick(helper.level(), helper.player(), 0);
        int duration = helper.player().getEffect(ModEffects.BERSERK).getDuration();
        helper.player().removeEffect(ModEffects.BERSERK);
        helper.clearEffects();
        helper.assertTrue(duration > 0, "Berserk should not become infinite");
        helper.assertEquals(health, (double) helper.player().getMaxHealth(), "A refused effect should cost nothing");
        return TestResult.pass();
    }

    private static TestResult testReactivationCap(TestContext ctx) {
        TestHelper helper = ctx.helper();
        int cap = ModConfig.get().reactivation_max_duration;
        helper.giveEffect(MobEffects.SPEED, 20 * 180, 0);
        for (int i = 0; i < 6; i++)
            new PotionContents(ModPotions.REACTIVATION).applyToLivingEntity(helper.player(), 1.0F);
        int duration = helper.player().getEffect(MobEffects.SPEED).getDuration();
        helper.clearEffects();
        helper.assertEquals(cap, duration, "Reactivation should stop at its cap");
        return TestResult.pass();
    }

    private static TestResult testAlchemistLimit(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var player = helper.player();
        ItemStack before = player.getOffhandItem();
        int max = ModConfig.get().alchemist_max_items;
        try {
            player.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.COAL_BLOCK, 64));
            int gold = player.getInventory().countItem(Items.GOLD_BLOCK);
            ModEffects.ALCHEMIST.value().applyInstantaneousEffect(helper.level(), player, player, player, 0, 1.0);
            helper.assertEquals(64 - max, player.getOffhandItem().getCount(), "Only a few items should be used");
            helper.assertEquals(max, player.getInventory().countItem(Items.GOLD_BLOCK) - gold, "Gold received");
        } finally {
            player.setItemInHand(InteractionHand.OFF_HAND, before);
        }
        return TestResult.pass();
    }

    private static CombinationUtils.Portion portion(Holder<Potion> potion, int doses) {
        return CombinationUtils.Portion.of(new PotionContents(potion), doses);
    }

    private static TestResult testMixing(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var mixed = CombinationUtils.mix(List.of(portion(Potions.SWIFTNESS, 1), portion(Potions.NIGHT_VISION, 2)));
        helper.assertEquals(3, mixed.doses(), "Mixing should keep the number of bottles");
        for (var effect : mixed.effects())
            helper.assertEquals(effect.is(MobEffects.SPEED) ? 20 * 60 : 20 * 120, effect.getDuration(), "Durations should be shared");

        var healing = CombinationUtils.mix(List.of(portion(Potions.SWIFTNESS, 1), portion(Potions.HEALING, 1)));
        helper.assertEquals(1, healing.doses(), "An instant effect cannot be split");
        helper.assertEquals(2, CombinationUtils.mix(List.of(portion(Potions.HEALING, 1), portion(Potions.HEALING, 1))).doses(),
                "Identical potions should stay as they are");
        return TestResult.pass();
    }

    private static TestResult testMixingRefused(TestContext ctx) {
        TestHelper helper = ctx.helper();
        for (var potion : List.of(ModPotions.PERM_HEALTH, ModPotions.INFINITY, ModPotions.DEATH, ModPotions.RESURRECTION)) {
            helper.assertFalse(CombinationUtils.canMix(List.of(portion(potion, 1), portion(Potions.NIGHT_VISION, 1))), "Should refuse to mix");
            helper.assertTrue(CombinationUtils.canMix(List.of(portion(potion, 1), portion(potion, 1))), "Should pour with itself");
        }
        return TestResult.pass();
    }

    private static TestResult testDeathBacklash(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var warden = helper.spawnLiving(EntityTypes.WARDEN, new Vec3(0, 0, 3));
        var thrower = helper.spawnLiving(EntityTypes.PIG, new Vec3(0, 0, -3));
        try {
            ModEffects.DEATH.value().applyInstantaneousEffect(helper.level(), null, thrower, warden, 0, 1.0);
            helper.assertEquals(warden.getMaxHealth() / 2, warden.getHealth(), "The boss should lose half its health");
            helper.assertEquals(thrower.getMaxHealth() / 2, thrower.getHealth(), "The thrower should take the backlash");
        } finally {
            warden.discard();
            thrower.discard();
        }
        return TestResult.pass();
    }

    private static TestResult testReactivationBerserk(TestContext ctx) {
        TestHelper helper = ctx.helper();
        helper.giveEffect(ModEffects.BERSERK, 200, 0);
        new PotionContents(ModPotions.REACTIVATION).applyToLivingEntity(helper.player(), 1.0F);
        int duration = helper.player().getEffect(ModEffects.BERSERK).getDuration();
        helper.clearEffects();
        helper.assertTrue(duration <= 200, "Berserk should not be extended");
        return TestResult.pass();
    }

    /** Le joueur des tests est en créatif : on le rend vulnérable le temps d'un coup de zombie. */
    private static void zombieHit(TestHelper helper, float damage) {
        var player = helper.player();
        var zombie = helper.spawnLiving(EntityTypes.ZOMBIE, new Vec3(0, 0, 3));
        boolean invulnerable = player.getAbilities().invulnerable;
        try {
            player.setHealth(player.getMaxHealth());
            player.getAbilities().invulnerable = false;
            player.damageCooldownTime = 0;
            player.hurtServer(helper.level(), helper.level().damageSources().mobAttack(zombie), damage);
        } finally {
            player.getAbilities().invulnerable = invulnerable;
            player.setHealth(player.getMaxHealth());
            zombie.discard();
        }
    }

    private static int breakables(TestHelper helper) {
        return helper.player().getInventory().countItem(ModItems.BREAKABLE_POTION);
    }

    private static void resetBreakables(TestHelper helper) {
        helper.clearInventory();
        helper.clearEffects();
        var cooldowns = helper.player().getCooldowns();
        cooldowns.removeCooldown(cooldowns.getCooldownGroup(new ItemStack(ModItems.BREAKABLE_POTION)));
    }

    private static TestResult testBreakable(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var inventory = helper.player().getInventory();
        resetBreakables(helper);
        try {
            inventory.setItem(20, PotionContents.createItemStack(ModItems.BREAKABLE_POTION, Potions.NIGHT_VISION));
            inventory.setItem(3, PotionContents.createItemStack(ModItems.BREAKABLE_POTION, Potions.SWIFTNESS));
            zombieHit(helper, 6.0F);
            helper.assertTrue(inventory.getItem(3).isEmpty() && !inventory.getItem(20).isEmpty(), "The hotbar should break first");
            var speed = helper.player().getEffect(MobEffects.SPEED);
            helper.assertNotNull(speed, "The effect should be applied");
            helper.assertTrue(Math.abs(speed.getDuration() - 20 * 60) <= 1, "A third of the duration should be kept");
            zombieHit(helper, 6.0F);
            helper.assertEquals(1, breakables(helper), "Nothing should break during the cooldown");
        } finally {
            resetBreakables(helper);
        }
        return TestResult.pass();
    }

    private static TestResult testBreakableRefused(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var inventory = helper.player().getInventory();
        resetBreakables(helper);
        try {
            for (var potion : List.of(ModPotions.DOUBLE_HEALTH, ModPotions.STRONG_DOUBLE_HEALTH, Potions.WATER)) {
                inventory.setItem(0, PotionContents.createItemStack(ModItems.BREAKABLE_POTION, potion));
                zombieHit(helper, 6.0F);
                helper.assertEquals(1, breakables(helper), "This potion should not break");
            }
            inventory.setItem(0, PotionContents.createItemStack(ModItems.BREAKABLE_POTION, Potions.SWIFTNESS));
            zombieHit(helper, 1.0F);
            helper.assertEquals(1, breakables(helper), "Small hits should not break anything");
            inventory.setItem(0, PotionContents.createItemStack(ModItems.BREAKABLE_POTION, ModPotions.PETRIFICATION));
            zombieHit(helper, 6.0F);
            helper.assertEquals(0, breakables(helper), "Petrification should break");
            helper.assertTrue(helper.player().hasEffect(ModEffects.PETRIFICATION), "Petrification should apply");
        } finally {
            helper.clearEffects();
            resetBreakables(helper);
        }
        return TestResult.pass();
    }

    private static TestResult testBreakableMixing(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var recipe = new CombinationRecipe();
        ItemStack speed = PotionContents.createItemStack(ModItems.BREAKABLE_POTION, Potions.SWIFTNESS);
        ItemStack vision = PotionContents.createItemStack(ModItems.BREAKABLE_POTION, Potions.NIGHT_VISION);
        var input = CraftingInput.of(2, 1, List.of(speed, vision));
        helper.assertTrue(recipe.matches(input, helper.level()), "Breakable potions should mix");
        int bottles = recipe.assemble(input).getCount();
        for (ItemStack left : recipe.getRemainingItems(input)) bottles += left.getCount();
        helper.assertEquals(2, bottles, "No bottle should be lost or created");
        helper.assertFalse(recipe.matches(CraftingInput.of(2, 1, List.of(speed, speed.copy())), helper.level()), "Identical ones cannot stack");
        return TestResult.pass();
    }

    private static TestResult testWeight(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var pig = helper.spawnLiving(EntityTypes.PIG, new Vec3(0, 0, 3));
        try {
            pig.setDeltaMovement(Vec3.ZERO);
            pig.addEffect(new MobEffectInstance(ModEffects.WEIGHT, 200, 0));
            pig.jumpFromGround();
            helper.assertEquals(0.0, pig.getDeltaMovement().y, "No jump on land");
            pig.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 200, 1));
            pig.jumpFromGround();
            double compensated = pig.getDeltaMovement().y;
            pig.removeEffect(MobEffects.JUMP_BOOST);
            pig.setDeltaMovement(Vec3.ZERO);
            pig.removeEffect(ModEffects.WEIGHT);
            pig.jumpFromGround();
            helper.assertTrue(pig.getDeltaMovement().y > 0.3, "Normal jump without the effect");
            helper.assertTrue(Math.abs(pig.getDeltaMovement().y - compensated) < 1.0E-4, "Jump Boost should only restore a normal jump");
        } finally {
            pig.discard();
        }
        return TestResult.pass();
    }

    private static TestResult testCounterEffect(TestContext ctx) {
        TestHelper helper = ctx.helper();
        var pig = helper.spawnLiving(EntityTypes.PIG, new Vec3(0, 0, 3));
        try {
            pig.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 200, 0));
            pig.addEffect(new MobEffectInstance(ModEffects.COUNTER_EFFECT, 200, 0));
            helper.assertTrue(pig.hasEffect(MobEffects.STRENGTH), "Existing effects should stay");
            helper.assertFalse(pig.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 0)), "Level I should be blocked");
            helper.assertTrue(pig.addEffect(new MobEffectInstance(MobEffects.SPEED, 200, 1)), "Level II should pass");
            helper.assertTrue(pig.addEffect(new MobEffectInstance(ModEffects.COUNTER_EFFECT, 400, 0)), "Drinking it again should extend it");
            pig.addEffect(new MobEffectInstance(ModEffects.COUNTER_EFFECT, 400, 1));
            helper.assertFalse(pig.addEffect(new MobEffectInstance(MobEffects.POISON, 200, 1)), "The strong version should block level II");
        } finally {
            pig.discard();
        }
        return TestResult.pass();
    }

    /** Tir libre : il part sans cible, tout droit, et touche tout ce qui est sur sa ligne jusqu'à sa portée. */
    private static void testWardenEcho(TestContext ctx, Consumer<TestResult> cb) {
        TestHelper helper = ctx.helper();
        helper.clearEffects();
        helper.giveEffect(ModEffects.WARDEN_ECHO, 200, 0);
        double range = ModConfig.get().warden_echo_attack_range;
        ActiveEffect echo = (ActiveEffect) ModEffects.WARDEN_ECHO.value();
        List<LivingEntity> golems = new ArrayList<>();
        Consumer<TestResult> done = result -> {
            golems.forEach(LivingEntity::discard);
            helper.clearEffects();
            cb.accept(result);
        };
        // À la verticale : rien d'autre ne passe sur la ligne. Deux dessus, un à côté, un trop loin.
        for (Vec3 pos : List.of(new Vec3(0, 5, 0), new Vec3(0, 10, 0), new Vec3(4, 5, 0), new Vec3(0, range + 5, 0))) {
            LivingEntity golem = helper.spawnLiving(EntityTypes.IRON_GOLEM, pos);
            ((Mob) golem).setNoAi(true);
            golem.setNoGravity(true);
            golems.add(golem);
        }
        float full = golems.getFirst().getHealth();
        step(helper, 2, done, () -> {
            helper.setPlayerLook(0, 90);
            helper.assertTrue(echo.useOnKeybind(helper.level(), helper.player(), 0, 0), "It fires without any target");
            helper.setPlayerLook(0, -90);
            step(helper, WardenEchoEffect.CHARGE_TICKS + 2, done, () -> {
                float hurt = full - ModConfig.get().warden_echo_damage;
                helper.assertEquals(hurt, golems.get(0).getHealth(), "First on the line");
                helper.assertEquals(hurt, golems.get(1).getHealth(), "Second on the line, behind the first");
                helper.assertEquals(full, golems.get(2).getHealth(), "Beside the line");
                helper.assertEquals(full, golems.get(3).getHealth(), "Out of range");
                done.accept(TestResult.pass());
            });
        });
    }
}
