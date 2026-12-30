package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Une bulle de Chronos fige comme {@code /tick freeze}, mais seulement ce qu'elle contient. */
@Mixin(TickRateManager.class)
public class TickRateManagerMixin {

    @ModifyReturnValue(method = "isEntityFrozen", at = @At("RETURN"))
    private boolean pnr$freezeInBubble(boolean frozen, Entity entity) {
        return frozen || TimeBubbles.freezes(entity);
    }
}
