package com.matibi.potionsnrituals.command.test.tests;

import com.matibi.potionsnrituals.command.test.TestContext;
import com.matibi.potionsnrituals.command.test.TestRegistry;
import com.matibi.potionsnrituals.command.test.TestResult;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.custom.ResonanceEffect;
import com.matibi.potionsnrituals.particle.RingParticleOptions;
import com.matibi.potionsnrituals.particle.RingStyle;
import com.matibi.potionsnrituals.particle.SparkStyle;
import io.netty.buffer.Unpooled;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Les cercles de lumière : ce qui est envoyé, et combien de fois. */
public final class ParticleTests {

    static {
        TestRegistry.register("ring_survives_network_and_command", ParticleTests::testCodecs);
        TestRegistry.register("ring_and_particles_can_each_be_left_out", ParticleTests::testNone);
        TestRegistry.register("resonance_sends_few_rings", ParticleTests::testResonance);
        TestRegistry.register("config_unknown_ring_keeps_default", ParticleTests::testConfig);
    }

    private static TestResult testCodecs(TestContext ctx) {
        var h = ctx.helper();
        for (RingStyle ring : RingStyle.values())
            for (SparkStyle spark : SparkStyle.values()) {
                ParticleOptions sent = new RingParticleOptions(spark, ring, 0x123456, 0xFEDCBA, 0.25F)
                        .radius(1, 6).width(0.5F).lasting(33).sparks(7, 1.5F).following(ctx.player(), 1.25F);
                var buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), ctx.player().registryAccess());
                ParticleTypes.STREAM_CODEC.encode(buf, sent);
                h.assertEquals(sent, ParticleTypes.STREAM_CODEC.decode(buf), "network " + ring + " " + spark);
                h.assertEquals(0, buf.readableBytes(), "nothing left to read");
                var ops = ctx.player().registryAccess().createSerializationContext(NbtOps.INSTANCE);
                var tag = ParticleTypes.CODEC.encodeStart(ops, sent).getOrThrow();
                h.assertEquals(sent, ParticleTypes.CODEC.parse(ops, tag).getOrThrow(), "command " + ring + " " + spark);
            }
        return TestResult.pass();
    }

    private static TestResult testNone(TestContext ctx) {
        var h = ctx.helper();
        h.assertTrue(new RingParticleOptions(SparkStyle.NONE, RingStyle.NONE, 0, 0, 0).isEmpty(), "nothing to draw");
        h.assertTrue(new RingParticleOptions(SparkStyle.DUST, RingStyle.NONE, 0, 0, 0).sparks(0, 1).isEmpty(), "no ring, zero particles");
        h.assertFalse(new RingParticleOptions(SparkStyle.DUST, RingStyle.NONE, 0, 0, 0).isEmpty(), "particles alone");
        h.assertFalse(new RingParticleOptions(SparkStyle.NONE, RingStyle.LINE, 0, 0, 0).isEmpty(), "ring alone");
        for (RingStyle ring : RingStyle.values())
            h.assertEquals(ring == RingStyle.NONE, ring.texture() == null, ring + " has a picture");
        for (SparkStyle spark : SparkStyle.values())
            h.assertEquals(spark == SparkStyle.NONE, spark.create(0xFFFFFF, 1, Vec3.ZERO) == null, spark + " makes a particle");
        return TestResult.pass();
    }

    private static TestResult testResonance(TestContext ctx) {
        var h = ctx.helper();
        ModConfig config = ModConfig.get();
        RingStyle pulse = config.pulse_ring, orbit = config.orbit_ring;
        SparkStyle pulseSpark = config.pulse_particle, orbitSpark = config.orbit_particle;
        int period = config.pulse_period, count = config.pulse_particles;
        try {
            config.pulse_ring = RingStyle.TRAIL;
            config.orbit_ring = RingStyle.COMETS;
            config.pulse_particle = config.orbit_particle = SparkStyle.NONE;
            config.pulse_period = 24;
            h.assertEquals(5 + 12, sent(ctx), "one per wave, two orbits a second, over 6 seconds");
            config.orbit_ring = RingStyle.NONE;
            h.assertEquals(5, sent(ctx), "no orbit");
            config.pulse_ring = RingStyle.NONE;
            h.assertEquals(0, sent(ctx), "nothing at all");
            config.pulse_particle = SparkStyle.DUST;
            config.pulse_particles = 10;
            h.assertEquals(5, sent(ctx), "particles without a ring");
        } finally {
            config.pulse_ring = pulse;
            config.orbit_ring = orbit;
            config.pulse_particle = pulseSpark;
            config.orbit_particle = orbitSpark;
            config.pulse_period = period;
            config.pulse_particles = count;
        }
        return TestResult.pass();
    }

    /** Envois en 120 ticks. */
    private static int sent(TestContext ctx) {
        int sent = 0;
        for (int tick = 0; tick < 120; tick++)
            sent += ResonanceEffect.rings(ctx.player(), 0, 4, List.of(), tick).size();
        return sent;
    }

    private static TestResult testConfig(TestContext ctx) {
        var h = ctx.helper();
        ModConfig read = ModConfig.parse("""
                {"pulse_ring": "runes", "orbit_ring": "square", "shockwave_particle": "none"}""");
        h.assertEquals(RingStyle.RUNES, read.pulse_ring, "a known name");
        h.assertEquals(ModConfig.defaults().orbit_ring, read.orbit_ring, "an unknown name");
        h.assertEquals(SparkStyle.NONE, read.shockwave_particle, "no particles");
        h.assertTrue(read.toFile().contains("\"pulse_ring\": \"runes\""), "names stay readable in the file");
        return TestResult.pass();
    }
}
