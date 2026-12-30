package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Une entité figée ne prend ni dégât ni élan. */
@Mixin(Entity.class)
public class FrozenEntityMixin {

    /** Le vide et /kill passent, comme pour l'invulnérabilité vanilla. */
    @ModifyReturnValue(method = "isInvulnerableToBase", at = @At("RETURN"))
    private boolean pnr$untouchable(boolean invulnerable, DamageSource source) {
        return invulnerable || !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && TimeBubbles.freezes((Entity) (Object) this);
    }

    @ModifyReturnValue(method = "ignoreExplosion", at = @At("RETURN"))
    private boolean pnr$ignoreBlast(boolean ignored) {
        return ignored || TimeBubbles.freezes((Entity) (Object) this);
    }

    /** Les poussées s'accumuleraient sans qu'elle bouge, puis l'enverraient très loin d'un coup. Une entité qui n'est pas encore dans le monde reçoit son élan de départ. */
    @Inject(method = {"setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V", "addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"}, at = @At("HEAD"), cancellable = true)
    private void pnr$keepMomentum(Vec3 movement, CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (TimeBubbles.freezes(self) && self.level().getEntity(self.getId()) == self) ci.cancel();
    }
}
