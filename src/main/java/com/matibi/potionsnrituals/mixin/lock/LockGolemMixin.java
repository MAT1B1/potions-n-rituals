package com.matibi.potionsnrituals.mixin.lock;

import com.matibi.potionsnrituals.util.LockUtils;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Les golems de cuivre ignorent les coffres cadenassés. */
@Mixin(TransportItemsBetweenContainers.class)
public abstract class LockGolemMixin {

    @Inject(method = "isContainerLocked", at = @At("HEAD"), cancellable = true)
    private void pnr$ignorePadlocked(TransportItemsBetweenContainers.TransportItemTarget target, CallbackInfoReturnable<Boolean> cir) {
        Level level = target.blockEntity().getLevel();
        if (level != null && LockUtils.isLocked(level, target.pos()))
            cir.setReturnValue(true);
    }
}
