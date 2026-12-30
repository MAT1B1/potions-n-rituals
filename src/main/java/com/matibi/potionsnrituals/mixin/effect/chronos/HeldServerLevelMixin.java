package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockEventData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Répéteurs, eau, sable, cultures... : dans une bulle, ce qui devait arriver à un bloc est remis à plus tard. */
@Mixin(ServerLevel.class)
public class HeldServerLevelMixin {

    @Inject(method = "tickBlock", at = @At("HEAD"), cancellable = true)
    private void pnr$postponeBlock(BlockPos pos, Block type, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        int pause = TimeBubbles.pause(self, pos);
        if (pause <= 0) return;
        self.scheduleTick(pos, type, pause);
        ci.cancel();
    }

    @Inject(method = "tickFluid", at = @At("HEAD"), cancellable = true)
    private void pnr$postponeFluid(BlockPos pos, Fluid type, CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        int pause = TimeBubbles.pause(self, pos);
        if (pause <= 0) return;
        self.scheduleTick(pos, type, pause);
        ci.cancel();
    }

    @WrapOperation(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void pnr$dontGrow(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> original) {
        if (!TimeBubbles.holds(level, pos)) original.call(state, level, pos, random);
    }

    @WrapOperation(method = "tickChunk", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/material/FluidState;randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"))
    private void pnr$dontBurn(FluidState state, ServerLevel level, BlockPos pos, RandomSource random, Operation<Void> original) {
        if (!TimeBubbles.holds(level, pos)) original.call(state, level, pos, random);
    }

    /** Un piston lancé juste avant l'arrêt du temps se décidera à la reprise. */
    @Inject(method = "doBlockEvent", at = @At("HEAD"), cancellable = true)
    private void pnr$holdEvent(BlockEventData event, CallbackInfoReturnable<Boolean> cir) {
        ServerLevel self = (ServerLevel) (Object) this;
        if (!TimeBubbles.holds(self, event.pos())) return;
        TimeBubbles.missNeighbor(self, event.pos());
        cir.setReturnValue(false);
    }
}
