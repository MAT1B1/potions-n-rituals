package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LivingEntity.class)
public class FrozenLivingMixin {

    /** Ni potion jetable, ni nuage, ni effet posé par un autre. */
    @ModifyReturnValue(method = {"canBeAffected", "isAffectedByPotions"}, at = @At("RETURN"))
    private boolean pnr$outOfReach(boolean affected) {
        return affected && !TimeBubbles.freezes((LivingEntity) (Object) this);
    }
}
