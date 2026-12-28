package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.RedstoneAura;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.SignalGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un porteur de l'effet Activation compte comme un bloc de redstone : signal faible de 15 sur toutes ses faces. */
@Mixin(SignalGetter.class)
public interface SignalGetterMixin {

    @Inject(method = "getSignal", at = @At("HEAD"), cancellable = true)
    private void pnr$signalFromAura(BlockPos pos, Direction direction, CallbackInfoReturnable<Integer> cir) {
        if (pnr$isPowered(pos)) cir.setReturnValue(ModConfig.get().activation_signal);
    }

    /** Entrée latérale des répéteurs (qui n'acceptent que d'autres diodes) et des comparateurs. */
    @Inject(method = "getControlInputSignal", at = @At("HEAD"), cancellable = true)
    private void pnr$sideSignalFromAura(BlockPos pos, Direction direction, boolean onlyDiodes, CallbackInfoReturnable<Integer> cir) {
        if (!onlyDiodes && pnr$isPowered(pos)) cir.setReturnValue(ModConfig.get().activation_signal);
    }

    // Contrairement à un vrai bloc, le porteur peut se tenir dans un composant : fil, rail, porte ouverte...

    @Inject(method = "hasNeighborSignal", at = @At("HEAD"), cancellable = true)
    private void pnr$standingInside(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (pnr$isPowered(pos)) cir.setReturnValue(true);
    }

    @Inject(method = "getBestNeighborSignal", at = @At("HEAD"), cancellable = true)
    private void pnr$bestSignalInside(BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        if (pnr$isPowered(pos)) cir.setReturnValue(15);
    }

    @Unique
    private boolean pnr$isPowered(BlockPos pos) {
        return this instanceof ServerLevel level && RedstoneAura.isPowered(level, pos);
    }
}
