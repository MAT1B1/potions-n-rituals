package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.extract.LevelExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Le jeu ne tient une entité figée immobile à l'écran que si tout le monde l'est : sinon elle tremblerait entre deux positions. */
@Mixin(LevelExtractor.class)
public class LevelExtractorMixin {

    @WrapOperation(method = {"extractVisibleEntities", "extractPlayerState"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/client/DeltaTracker;getGameTimeDeltaPartialTick(Z)F"))
    private float pnr$holdStill(DeltaTracker tracker, boolean moving, Operation<Float> original) {
        return moving ? original.call(tracker, true) : 1.0F;
    }
}
