package com.matibi.potionsnrituals.renderer;

import com.matibi.potionsnrituals.entity.RitualControllerEntity;
import com.matibi.potionsnrituals.ritual.staging.Stage;
import com.matibi.potionsnrituals.ritual.staging.StageEffect;
import com.matibi.potionsnrituals.ritual.staging.StageEffects;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

/** Dessine la colonne de lumière d'un rituel ; le reste de la mise en scène est fait de particules. */
@Environment(EnvType.CLIENT)
public class RitualControllerRenderer extends EntityRenderer<RitualControllerEntity, RitualControllerRenderer.State> {
    private static final int BEAM_HEIGHT = 256;

    public static class State extends EntityRenderState {
        private float radius = 0;
        private int color = 0;
        private float time = 0;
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
        Stage stage = entity.getStage();
        if (stage == null) return;
        state.color = 0xFF000000 | stage.color();
        state.time = stage.time(partialTicks);
        for (StageEffect effect : stage.staging.effects())
            if (effect instanceof StageEffects.Beam beam)
                state.radius = Math.max(state.radius, beam.radius(stage, state.time));
    }

    @Override
    public void submit(@NonNull State state, @NonNull PoseStack poseStack, @NonNull SubmitNodeCollector collector, @NonNull CameraRenderState camera) {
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
