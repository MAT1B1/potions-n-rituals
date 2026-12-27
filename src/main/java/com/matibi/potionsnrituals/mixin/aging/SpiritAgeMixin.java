package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.world.dimension.ModDimensions;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AgeableMob.class)
public abstract class SpiritAgeMixin {

    /** Dimension Spirituelle : les bébés mobs n'y grandissent pas. */
    @Inject(method = "canAgeUp", at = @At("HEAD"), cancellable = true)
    private void pnr$freezeInSpirit(CallbackInfoReturnable<Boolean> cir) {
        if (((Entity) (Object) this).level().dimension() == ModDimensions.SPIRIT_DIMENSION)
            cir.setReturnValue(false);
    }
}
