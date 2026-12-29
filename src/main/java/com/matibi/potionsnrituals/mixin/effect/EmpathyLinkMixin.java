package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.effect.helper.EmpathyLinks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Pierre d'Empathie : tout changement de bloc passe par ici, qu'il vienne d'un joueur, de la redstone ou d'une explosion.
 * Au début : la méthode s'arrête avant la fin pour un bloc qui n'intéresse pas les villageois. Le bloc, lui, est déjà posé.
 */
@Mixin(ServerLevel.class)
public class EmpathyLinkMixin {

    @Inject(method = "updatePOIOnBlockStateChange", at = @At("HEAD"))
    private void pnr$shareWithPartner(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
        EmpathyLinks.onBlockChanged((ServerLevel) (Object) this, pos, oldState, newState);
    }
}
