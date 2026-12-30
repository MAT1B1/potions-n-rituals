package com.matibi.potionsnrituals.particle;

import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.ParticleGroupRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/** Dessine et anime un {@link RingParticleOptions}. Le trait est fait de segments : il garde son épaisseur à tous les rayons. */
@Environment(EnvType.CLIENT)
public class RingParticle extends Particle {
    private static final ParticleRenderType GROUP = new ParticleRenderType(ModUtils.id("ring").toString(), "RG");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int MIN_SEGMENTS = 48, MAX_SEGMENTS = 512;
    private static final int MAX_SPARKS = 512;
    /** Ticks que met un cercle de taille fixe à apparaître et à disparaître. */
    private static final float FADE = 4;

    private RingParticleOptions options;
    private final @Nullable Entity followed;
    private double angle, lastAngle;
    /** Ticks depuis l'apparition, que prolonger le cercle ne remet pas à zéro. */
    private int shown = 0;

    private RingParticle(ClientLevel level, double x, double y, double z, RingParticleOptions options) {
        super(level, x, y, z);
        this.options = options;
        this.followed = options.entity() == RingParticleOptions.NOBODY ? null : level.getEntity(options.entity());
        this.lifetime = Math.max(1, options.duration());
        // Deux cercles qui se suivent tournent d'un même mouvement.
        this.angle = this.lastAngle = level.getGameTime() * (double) options.speed() % Mth.TWO_PI;
    }

    public static void register() {
        ParticleProviderRegistry.getInstance().register(ModParticles.RING, (options, level, x, y, z, _, _, _, _) -> {
            // Entité hors de vue de ce client : rien à suivre.
            if (options.entity() != RingParticleOptions.NOBODY && level.getEntity(options.entity()) == null) return null;
            return new RingParticle(level, x, y, z, options);
        });
        ParticleGroupRegistry.register(GROUP, Group::new);
        ParticleGroupRegistry.registerOrdering(ParticleRenderType.SINGLE_QUADS, GROUP);
    }

    @Override
    public @NonNull ParticleRenderType getGroup() {
        return GROUP;
    }

    @Override
    public void tick() {
        if (this.age++ >= this.lifetime || this.followed != null && this.followed.isRemoved()) {
            this.remove();
            return;
        }
        this.shown++;
        this.lastAngle = this.angle;
        // Un cercle ne tourne qu'une fois fermé : son départ quitterait les étoiles du tracé.
        if (this.traced(0) >= 1) this.angle += this.options.speed();
        this.spawnSparks();
        this.spawnTip();
    }

    /** Une étoile court au bout d'un cercle qui se trace. */
    private void spawnTip() {
        float traced = this.traced(0);
        if (traced >= 1) return;
        double tip = this.angle + Math.PI * 2 * traced, radius = this.radius(this.age);
        Vec3 pos = this.center(1).add(Math.cos(tip) * radius, 0.05, Math.sin(tip) * radius);
        this.level.addParticle(ParticleTypes.END_ROD, false, false, pos.x, pos.y, pos.z, 0, 0, 0);
    }

    private void spawnSparks() {
        int count = Math.min(this.options.particles(), MAX_SPARKS);
        if (this.options.particle() == SparkStyle.NONE || count <= 0) return;
        Vec3 center = this.center(1);
        float radius = this.radius(this.age), next = this.radius(this.age + 2);
        // Sur un cercle qui ne grandit pas, une lueur monte au lieu de s'éloigner.
        double rise = this.options.grows() ? 0 : 0.3;
        // Sur un cercle qui grandit, un nouveau départ à chaque tick : sinon elles dessineraient des rayons.
        double first = this.options.grows() ? this.random.nextDouble() * Math.PI * 2 : this.angle;
        double arc = Math.PI * 2 * this.traced(0);
        for (int i = 0; i < count; i++) {
            double direction = first + arc * i / count;
            Vec3 out = new Vec3(Math.cos(direction), 0, Math.sin(direction));
            Vec3 pos = center.add(out.scale(radius));
            ParticleOptions spark = this.options.particle().create(this.options.particleColor(), this.options.particleSize(),
                    center.add(out.scale(next)).add(0, rise, 0));
            if (spark != null) this.level.addParticle(spark, false, false, pos.x, pos.y, pos.z, 0, 0, 0);
        }
    }

    private Vec3 center(float partialTicks) {
        Vec3 base = this.followed != null ? this.followed.getPosition(partialTicks) : new Vec3(this.x, this.y, this.z);
        return base.add(0, this.options.height(), 0);
    }

    private float progress(float time) {
        return Math.clamp(time / this.lifetime, 0F, 1F);
    }

    /** Part du cercle déjà tracée. */
    private float traced(float partialTicks) {
        int sweep = this.options.sweep();
        return sweep <= 0 ? 1 : Math.min(1, (this.shown + partialTicks) / sweep);
    }

    /** Vite au départ, puis de plus en plus lentement. */
    private float radius(float time) {
        return Mth.lerp((float) Math.sin(progress(time) * Math.PI / 2), this.options.startRadius(), this.options.endRadius());
    }

    /** Un cercle qui grandit s'efface sur le dernier tiers de sa vie. */
    private float alpha(float time, float partialTicks) {
        if (this.options.grows()) return Math.min(1, (1 - progress(time)) * 3);
        return Math.clamp(Math.min((this.shown + partialTicks) / FADE, (this.lifetime - time) / FADE), 0F, 1F);
    }

    /** Un cercle qui grandit part d'une teinte claire. */
    private int color(float time, float alpha) {
        int color = this.options.ringColor();
        if (this.options.grows()) color = ARGB.srgbLerp(0.35F * (1 - progress(time)), 0xFF000000 | color, 0xFFFFFFFF);
        return ARGB.color(Math.round(alpha * 255), color);
    }

    private @Nullable Drawn extract(Frustum frustum, Vec3 camera, float partialTicks) {
        Identifier texture = this.options.ring().texture();
        float width = this.options.width();
        if (texture == null || width <= 0) return null;
        float time = Math.min(this.age + partialTicks, this.lifetime);
        float alpha = this.alpha(time, partialTicks), radius = this.radius(time);
        if (alpha <= 0.004F) return null;

        Vec3 center = this.center(partialTicks);
        if (!frustum.isVisible(new AABB(center, center).inflate(radius + width, 0.1, radius + width))) return null;
        // Le nombre de motifs suit le plus grand rayon : ils s'écartent avec le cercle au lieu d'apparaître en route.
        float widest = Math.max(this.options.startRadius(), this.options.endRadius());
        int tiles = Math.clamp(Math.round(Mth.TWO_PI * widest / width), 4, MAX_SEGMENTS);
        int cuts = Math.max(1, Math.ceilDiv(MIN_SEGMENTS, tiles));
        return new Drawn(texture, center.subtract(camera), radius, width, (float) Mth.lerp(partialTicks, this.lastAngle, this.angle),
                this.color(time, alpha), tiles, cuts, this.traced(partialTicks));
    }

    /** Ce qu'il faut pour dessiner un cercle sur une image. */
    private record Drawn(Identifier texture, Vec3 center, float radius, float width, float angle, int color, int tiles, int cuts, float traced) {
        void draw(PoseStack.Pose pose, VertexConsumer buffer) {
            float inner = Math.max(0, radius - width / 2), outer = radius + width / 2;
            int segments = tiles * cuts;
            float drawn = segments * traced;
            for (int i = 0; i < drawn; i++) {
                // Le dernier segment d'un cercle en train de se tracer est coupé.
                float part = Math.min(1, drawn - i);
                float from = angle + Mth.TWO_PI * i / segments, to = angle + Mth.TWO_PI * (i + part) / segments;
                float u0 = i % cuts / (float) cuts, u1 = u0 + part / cuts;
                // Une face vers le haut, une vers le bas : le cercle se voit aussi d'en dessous.
                vertex(pose, buffer, from, outer, u0, 0);
                vertex(pose, buffer, from, inner, u0, 1);
                vertex(pose, buffer, to, inner, u1, 1);
                vertex(pose, buffer, to, outer, u1, 0);

                vertex(pose, buffer, to, outer, u1, 0);
                vertex(pose, buffer, to, inner, u1, 1);
                vertex(pose, buffer, from, inner, u0, 1);
                vertex(pose, buffer, from, outer, u0, 0);
            }
        }

        private void vertex(PoseStack.Pose pose, VertexConsumer buffer, float direction, float distance, float u, float v) {
            buffer.addVertex(pose, Mth.cos(direction) * distance, 0, Mth.sin(direction) * distance).setColor(color).setUv(u, v)
                    .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT).setNormal(pose, 0, 1, 0);
        }
    }

    private static class Group extends ParticleGroup<RingParticle> {
        Group(ParticleEngine engine) {
            super(engine);
        }

        /** Un cercle de taille fixe déjà porté par cette entité est prolongé : deux superposés clignoteraient. */
        @Override
        public boolean add(@NonNull Particle particle) {
            if (particle instanceof RingParticle ring && ring.followed != null && !ring.options.grows())
                for (RingParticle old : this.particles)
                    if (old.followed == ring.followed && !old.options.grows() && old.isAlive()) {
                        old.options = ring.options;
                        old.lifetime = ring.lifetime;
                        old.age = 0;
                        return true;
                    }
            return super.add(particle);
        }

        @Override
        public @NonNull ParticleGroupRenderState extractRenderState(@NonNull Frustum frustum, @NonNull Camera camera, float partialTicks) {
            List<Drawn> rings = new ArrayList<>();
            for (RingParticle particle : this.particles) {
                Drawn ring = particle.extract(frustum, camera.position(), partialTicks);
                if (ring != null) rings.add(ring);
            }
            return (collector, _) -> {
                for (Drawn ring : rings) {
                    PoseStack poseStack = new PoseStack();
                    poseStack.translate(ring.center().x, ring.center().y, ring.center().z);
                    collector.submitCustomGeometry(poseStack, RenderTypes.beaconBeam(ring.texture(), true), ring::draw);
                }
            };
        }
    }
}
