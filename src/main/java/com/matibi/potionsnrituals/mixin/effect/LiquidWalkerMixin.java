package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LiquidWalkerMixin {

    /** Hauteur d'une source, sur laquelle on marche. */
    @Unique
    private static final VoxelShape PNR$SURFACE = Shapes.box(0.0, 0.0, 0.0, 1.0, 8.0 / 9.0, 1.0);

    /** S'accroupir laisse entrer dans le liquide. La lave demande un niveau plus haut. */
    @Unique
    private boolean pnr$walksOn(boolean lava) {
        LivingEntity self = (LivingEntity) (Object) this;
        MobEffectInstance effect = self.getEffect(ModEffects.LIQUID_WALKER);
        return effect != null && !self.isShiftKeyDown() && (!lava || effect.getAmplifier() + 1 >= ModConfig.get().liquid_walker_lava_level);
    }

    @Inject(method = "canStandOnFluid", at = @At("HEAD"), cancellable = true)
    private void pnr$canStandOnFluid(FluidState fluid, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity self = (LivingEntity) (Object) this;
        boolean lava = fluid.is(FluidTags.LAVA);
        if (!lava && !fluid.is(FluidTags.WATER)) return;
        // Déjà enfoncé : on nage normalement.
        if (pnr$walksOn(lava) && self.getFluidHeight(lava ? FluidTags.LAVA : FluidTags.WATER) <= 0.4)
            cir.setReturnValue(true);
    }

    /** Sans forme, le jeu ne pose l'entité sur rien, même si canStandOnFluid répond oui. */
    @Inject(method = "getLiquidCollisionShape", at = @At("HEAD"), cancellable = true)
    private void pnr$liquidShape(CallbackInfoReturnable<VoxelShape> cir) {
        if (pnr$walksOn(false))
            cir.setReturnValue(PNR$SURFACE);
    }

    /** Tête hors du liquide : on remonte à la surface au lieu de couler (y compris dans un courant, qui n'a pas de forme). */
    @Inject(method = "travel", at = @At("TAIL"))
    private void pnr$riseToSurface(Vec3 input, CallbackInfo ci) {
        LivingEntity self = (LivingEntity) (Object) this;
        boolean lava = self.getFluidHeight(FluidTags.LAVA) > 0.0;
        double depth = self.getFluidHeight(lava ? FluidTags.LAVA : FluidTags.WATER);
        if (depth <= 0.0 || !pnr$walksOn(lava) || self.isEyeInFluid(lava ? FluidTags.LAVA : FluidTags.WATER)) return;

        Vec3 velocity = self.getDeltaMovement();
        self.setDeltaMovement(velocity.x, Math.max(velocity.y, depth > 0.1 ? 0.1 : 0.0), velocity.z);
        self.resetFallDistance();
    }
}
