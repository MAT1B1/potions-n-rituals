package com.matibi.potionsnrituals.mixin.miasma;

import com.matibi.potionsnrituals.miasma.MiasmaManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BrewingStandBlockEntity.class)
public abstract class BrewingPollutionMixin {

    /** Chaque distillation terminée peut laisser un Dépôt Miasmatique au sol. */
    @Inject(method = "doBrew", at = @At("TAIL"))
    private static void pnr$pollute(ServerLevel level, BlockPos pos, BrewingStandBlockEntity entity, CallbackInfo ci) {
        MiasmaManager.tryPollute(level, pos);
    }
}
