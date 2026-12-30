package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Dernier rempart : aucun bloc d'une bulle ne change, quelle que soit la cause. Le client, lui, doit accepter ce que dit le serveur. */
@Mixin(Level.class)
public class HeldLevelMixin {

    @Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true)
    private void pnr$keepBlock(BlockPos pos, BlockState state, int flags, int limit, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerLevel level && TimeBubbles.holds(level, pos)) cir.setReturnValue(false);
    }

    /** Avant que le butin tombe : sinon le bloc resterait, et son butin avec. */
    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true)
    private void pnr$dontBreak(BlockPos pos, boolean drops, Entity breaker, int limit, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerLevel level && TimeBubbles.holds(level, pos)) cir.setReturnValue(false);
    }
}
