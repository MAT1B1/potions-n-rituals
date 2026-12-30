package com.matibi.potionsnrituals.renderer;

import com.matibi.potionsnrituals.block.custom.BloodTrailBlock;
import com.matibi.potionsnrituals.entity.RitualControllerEntity;
import com.matibi.potionsnrituals.ritual.staging.Stage;
import com.matibi.potionsnrituals.ritual.staging.StageEffect;
import com.matibi.potionsnrituals.ritual.staging.StageEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/** Dessine la colonne de lumière et le sang allumé d'un rituel ; le reste de la mise en scène est fait de particules. */
@Environment(EnvType.CLIENT)
public class RitualControllerRenderer extends EntityRenderer<RitualControllerEntity, RitualControllerRenderer.State> {
    private static final int BEAM_HEIGHT = 256;
    private static final int FULL_BRIGHT = 0xF000F0;

    public static class State extends EntityRenderState {
        private float radius = 0;
        private int color = 0;
        private float time = 0;
        private final List<LitBlood> blood = new ArrayList<>();
    }

    /**
     * Une face du sang allumé : elle luit de la couleur choisie, sans dépendre de la lumière du lieu.
     *
     * @param offset place de la case par rapport à l'entité
     * @param color  son opacité suit l'éclat
     */
    private record LitBlood(Vec3 offset, BakedQuad quad, int color) {
        Identifier texture() {
            return StencilTexture.of(this.quad.materialInfo().sprite().contents().name());
        }

        void draw(PoseStack.Pose pose, VertexConsumer buffer) {
            TextureAtlasSprite sprite = this.quad.materialInfo().sprite();
            for (int i = 0; i < BakedQuad.VERTEX_COUNT; i++) {
                Vector3fc corner = this.quad.position(i);
                long uv = this.quad.packedUV(i);
                buffer.addVertex(pose, corner.x(), corner.y(), corner.z()).setColor(this.color)
                        .setUv(Mth.inverseLerp(UVPair.unpackU(uv), sprite.getU0(), sprite.getU1()),
                                Mth.inverseLerp(UVPair.unpackV(uv), sprite.getV0(), sprite.getV1()))
                        .setLight(FULL_BRIGHT);
            }
        }
    }

    public RitualControllerRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public @NonNull State createRenderState() {
        return new State();
    }

    /** L'entité est minuscule, mais sa colonne se voit de loin. */
    @Override
    public boolean shouldRender(@NonNull RitualControllerEntity entity, @NonNull Frustum frustum, double x, double y, double z, float partialTicks) {
        return entity.getStage() != null || super.shouldRender(entity, frustum, x, y, z, partialTicks);
    }

    @Override
    public void extractRenderState(@NonNull RitualControllerEntity entity, @NonNull State state, float partialTicks) {
        super.extractRenderState(entity, state, partialTicks);
        state.radius = 0;
        state.blood.clear();
        Stage stage = entity.getStage();
        if (stage == null) return;
        state.color = 0xFF000000 | stage.color();
        state.time = stage.time(partialTicks);
        for (StageEffect effect : stage.staging.effects())
            if (effect instanceof StageEffects.Beam beam)
                state.radius = Math.max(state.radius, beam.radius(stage, state.time));
            else if (effect instanceof StageEffects.BloodGlow glow)
                extractBlood(entity, stage, glow, state);
    }

    private static void extractBlood(RitualControllerEntity entity, Stage stage, StageEffects.BloodGlow glow, State state) {
        var models = Minecraft.getInstance().getModelManager().getBlockStateModelSet();
        for (BlockPos cell : stage.blood()) {
            int alpha = Math.round(255 * glow.light(stage, cell, state.time));
            BlockState block = stage.level.getBlockState(cell);
            if (alpha <= 0 || !(block.getBlock() instanceof BloodTrailBlock)) continue;
            List<BlockStateModelPart> parts = new ArrayList<>();
            models.get(block).collectParts(RandomSource.create(block.getSeed(cell)), parts);
            Vec3 offset = Vec3.atLowerCornerOf(cell).subtract(entity.position());
            for (BlockStateModelPart part : parts)
                for (BakedQuad quad : part.getQuads(null))
                    if (quad.direction() == Direction.UP) state.blood.add(new LitBlood(offset, quad, ARGB.color(alpha, glow.color())));
        }
    }

    @Override
    public void submit(@NonNull State state, @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector collector, @NonNull CameraRenderState camera) {
        for (LitBlood blood : state.blood) {
            poseStack.pushPose();
            poseStack.translate(blood.offset().x, blood.offset().y, blood.offset().z);
            collector.submitCustomGeometry(poseStack, RenderTypes.textPolygonOffset(blood.texture()), blood::draw);
            poseStack.popPose();
        }
        if (state.radius <= 0.01F) return;
        poseStack.pushPose();
        // Le faisceau se dessine depuis le coin d'un bloc, l'entité est en son milieu.
        poseStack.translate(-0.5, -0.5, -0.5);
        BeaconRenderer.submitBeaconBeam(poseStack, collector, BeaconRenderer.BEAM_LOCATION, 1F, state.time * 2,
                0, BEAM_HEIGHT, state.color, state.radius, state.radius * 1.45F);
        poseStack.popPose();
    }

    /** Un éclair qui n'existe que chez ce client : ni dégâts, ni feu, ni paratonnerre, ni rituel déclenché. */
    public static void strike(Level level, Vec3 pos) {
        if (!(level instanceof ClientLevel clientLevel)) return;
        LightningBolt bolt = EntityTypes.LIGHTNING_BOLT.create(level, EntitySpawnReason.EVENT);
        if (bolt == null) return;
        // Les numéros négatifs ne sont jamais donnés par le serveur.
        bolt.setId(-1 - level.getRandom().nextInt(Integer.MAX_VALUE));
        bolt.setVisualOnly(true);
        bolt.setPos(pos);
        clientLevel.addEntity(bolt);
    }
}
