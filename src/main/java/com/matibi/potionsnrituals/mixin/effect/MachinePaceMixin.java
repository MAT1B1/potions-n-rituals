package com.matibi.potionsnrituals.mixin.effect;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.effect.helper.MachinePace;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Pierres de recharge : une machine accélérée travaille deux fois par tick, une machine figée pas du tout. */
@Mixin(targets = "net.minecraft.world.level.chunk.LevelChunk$BoundTickingBlockEntity")
public class MachinePaceMixin {

    @WrapOperation(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntityTicker;tick(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;)V"))
    private void pnr$changePace(BlockEntityTicker<?> ticker, Level level, BlockPos pos, BlockState state, BlockEntity machine, Operation<Void> original) {
        int runs = MachinePace.runs(level, machine);
        if (runs > 0) original.call(ticker, level, pos, state, machine);
        // Le premier passage a pu allumer ou éteindre le four : le second part de son nouvel état.
        if (runs > 1 && !machine.isRemoved()) original.call(ticker, level, pos, level.getBlockState(pos), machine);
    }
}
