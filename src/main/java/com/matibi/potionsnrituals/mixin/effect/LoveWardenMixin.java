package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.effect.custom.active.LoveEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Warden.class)
public abstract class LoveWardenMixin {

    /** Le Warden a sa propre règle de ciblage, qui ne passe pas par Mob#canAttack. */
    @Inject(method = "canTargetEntity", at = @At("HEAD"), cancellable = true)
    private void pnr$sparesBeloved(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof Player player && LoveEffect.loves((Mob) (Object) this, player))
            cir.setReturnValue(false);
    }
}
