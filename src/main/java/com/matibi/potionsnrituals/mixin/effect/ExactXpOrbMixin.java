package com.matibi.potionsnrituals.mixin.effect;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.effect.helper.ExactXpOrbs;
import com.matibi.potionsnrituals.effect.helper.StoredXp;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ExperienceOrb.class)
public abstract class ExactXpOrbMixin {

    @WrapOperation(method = "playerTouch", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Player;giveExperiencePoints(I)V"))
    private void pnr$giveExact(Player player, int points, Operation<Void> original) {
        if (player instanceof ServerPlayer owner && ExactXpOrbs.isExact((ExperienceOrb) (Object) this)) StoredXp.give(owner, points);
        else original.call(player, points);
    }

    /** Fondue avec une orbe normale, l'une des deux changerait de règle. */
    @Inject(method = "canMerge(Lnet/minecraft/world/entity/ExperienceOrb;)Z", at = @At("HEAD"), cancellable = true)
    private void pnr$keepApart(ExperienceOrb other, CallbackInfoReturnable<Boolean> cir) {
        if (ExactXpOrbs.isExact((ExperienceOrb) (Object) this)) cir.setReturnValue(false);
    }

    @Inject(method = "canMerge(Lnet/minecraft/world/entity/ExperienceOrb;II)Z", at = @At("HEAD"), cancellable = true)
    private static void pnr$leaveExactAlone(ExperienceOrb orb, int id, int value, CallbackInfoReturnable<Boolean> cir) {
        if (ExactXpOrbs.isExact(orb)) cir.setReturnValue(false);
    }
}
