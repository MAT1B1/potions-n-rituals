package com.matibi.potionsnrituals.renderer;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Util;

/**
 * Taches de Miasme qui envahissent l'écran depuis les bords à mesure que la jauge monte.
 *
 * <p>La texture empile les étapes de haut en bas : chacune reprend les taches de la précédente, en plus grand,
 * et en ajoute de nouvelles.</p>
 */
public final class MiasmaBorderRenderer {

    private static final Identifier TEXTURE = ModUtils.id("textures/misc/miasma_border.png");
    private static final int STAGES = 20;
    /** Durée, en millisecondes, d'un passage de 0 à 100 % : un nuage de Miasme se répand au lieu de surgir d'un coup. */
    private static final float SPREAD_TIME = 1500.0f;

    private static float shown;
    private static long lastFrame;

    private MiasmaBorderRenderer() {
    }

    public static void register() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.MISC_OVERLAYS, ModUtils.id("miasma_border"), MiasmaBorderRenderer::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        float target = MiasmaManager.isAffected(mc.player) ? MiasmaManager.get(mc.player) / MiasmaManager.MAX : 0.0f;
        long now = Util.getMillis();
        float step = Math.min(now - lastFrame, 100) / SPREAD_TIME;
        lastFrame = now;
        shown = Math.clamp(target, shown - step, shown + step);

        int stage = Math.min(STAGES, (int) (shown * STAGES));
        float opacity = Math.clamp(ModConfig.local().miasma_border_opacity, 0.0f, 1.0f);
        if (stage < 1 || opacity <= 0.0f) return;

        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        graphics.blit(GuiPipeline.TEXTURED, TEXTURE, 0, 0, 0.0f, (stage - 1) * height, width, height, width, height * STAGES, ARGB.white(opacity));
    }
}
