package com.matibi.potionsnrituals.mixin.effect;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(LivingEntity.class)
public abstract class WeightMixin {
    @Shadow private int noJumpDelay;

    @Shadow public abstract void jumpFromGround();

    @Unique private boolean pnr$jumpingUnderwater;

    @Unique
    private boolean pnr$isHeavy() {
        return ((LivingEntity) (Object) this).hasEffect(ModEffects.WEIGHT);
    }

    /** Trop lourd pour sauter sur terre ; Saut amélioré compense le poids et rend un saut normal, sans son bonus. */
    @ModifyReturnValue(method = "getJumpPower(F)F", at = @At("RETURN"))
    private float pnr$heavyJump(float power) {
        if (pnr$jumpingUnderwater || !pnr$isHeavy()) return power;
        LivingEntity self = (LivingEntity) (Object) this;
        return self.hasEffect(MobEffects.JUMP_BOOST) ? power - self.getJumpBoostPower() : 0.0F;
    }

    /** Dans l'eau, la touche de saut fait normalement remonter : ici elle fait sauter depuis le fond. */
    @WrapOperation(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;jumpInLiquid(Ljava/util/List;)V"))
    private void pnr$jumpFromSeabed(LivingEntity self, List<?> fluids, Operation<Void> original) {
        if (!self.isInWater() || !pnr$isHeavy()) {
            original.call(self, fluids);
            return;
        }
        if (!self.onGround() || noJumpDelay > 0) return;
        pnr$jumpingUnderwater = true;
        jumpFromGround();
        pnr$jumpingUnderwater = false;
        noJumpDelay = 10;
    }

    @Inject(method = "getFluidFallingAdjustedMovement", at = @At("RETURN"), cancellable = true)
    private void pnr$sink(double baseGravity, boolean isFalling, Vec3 movement, CallbackInfoReturnable<Vec3> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (baseGravity != 0.0 && self.isInWater() && pnr$isHeavy())
            cir.setReturnValue(cir.getReturnValue().subtract(0.0, ModConfig.get().weight_water_gravity, 0.0));
    }
}
