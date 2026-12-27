package com.matibi.potionsnrituals.mixin.lock;

import com.matibi.potionsnrituals.util.LockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Les hoppers (et wagonnets à hopper) ne vident ni ne remplissent un conteneur cadenassé.
 * On coupe dès l'entrée : sans conteneur vanilla, la Transfer API de Fabric prendrait le relais.
 */
@Mixin(HopperBlockEntity.class)
public abstract class LockHopperMixin {

    @Inject(method = "suckInItems", at = @At("HEAD"), cancellable = true)
    private static void pnr$dontEmptyPadlocked(Level level, Hopper hopper, CallbackInfoReturnable<Boolean> cir) {
        if (LockUtils.isLocked(level, BlockPos.containing(hopper.getLevelX(), hopper.getLevelY() + 1.0, hopper.getLevelZ())))
            cir.setReturnValue(false);
    }

    @Inject(method = "ejectItems", at = @At("HEAD"), cancellable = true)
    private static void pnr$dontFillPadlocked(Level level, BlockPos pos, HopperBlockEntity hopper, CallbackInfoReturnable<Boolean> cir) {
        if (LockUtils.isLocked(level, pos.relative(hopper.getBlockState().getValue(HopperBlock.FACING))))
            cir.setReturnValue(false);
    }
}
