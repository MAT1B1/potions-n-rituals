package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.aging.AgeStage;
import com.matibi.potionsnrituals.aging.AgingData;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.miasma.MiasmaStage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InventoryScreen.class)
public abstract class InventoryAgeMixin {


    /** Affiche l'âge et le Miasme du joueur juste au-dessus de l'inventaire. */
    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void pnr$drawAge(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        var font = Minecraft.getInstance().font;
        var accessor = (ContainerScreenAccessor) this;
        int x = accessor.pnr$getLeftPos();
        int y = accessor.pnr$getTopPos() - font.lineHeight - 2;

        if (ModConfig.get().miasma_enabled) {
            float miasma = MiasmaManager.get(player);
            MiasmaStage miasmaStage = MiasmaStage.of(miasma);
            graphics.text(font, Component.translatable("gui.potions-n-rituals.miasma", Math.round(miasma),
                    Component.translatable(miasmaStage.translationKey())), x, y, miasmaStage.color());
            y -= font.lineHeight + 2;
        }

        if (!ModConfig.get().aging_enabled) return;
        AgingData data = AgingManager.get(player);
        AgeStage stage = AgingManager.stageOf(data.age());
        Component stageName = Component.translatable(stage.translationKey());
        String days = String.format("%.1f", data.age() / 24000.0);

        Component text = data.ageless()
                ? Component.translatable("gui.potions-n-rituals.aging.ageless", stageName)
                : Component.translatable("gui.potions-n-rituals.aging", stageName);

        graphics.text(font, text, x, y, 0xFFFFFFFF);
    }
}
