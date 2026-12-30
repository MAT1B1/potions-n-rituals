package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un entonnoir resté hors de la bulle n'y vide ni n'y remplit aucun conteneur. */
@Mixin(HopperBlockEntity.class)
public class HeldHopperMixin {

    @Inject(method = "suckInItems", at = @At("HEAD"), cancellable = true)
    private static void pnr$dontEmpty(Level level, Hopper hopper, CallbackInfoReturnable<Boolean> cir) {
        if (TimeBubbles.holds(level, BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ())))
            cir.setReturnValue(false);
    }

    @Inject(method = "ejectItems", at = @At("HEAD"), cancellable = true)
    private static void pnr$dontFill(Level level, BlockPos pos, HopperBlockEntity hopper, CallbackInfoReturnable<Boolean> cir) {
        if (TimeBubbles.holds(level, pos.relative(hopper.getBlockState().getValue(HopperBlock.FACING))))
            cir.setReturnValue(false);
    }
}
