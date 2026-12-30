package com.matibi.potionsnrituals.mixin.world;

import com.matibi.potionsnrituals.block.custom.flame.Flames;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
public abstract class WaterDousesTorchMixin {

    /** L'eau qui coule sur une torche l'éteint au lieu de la casser. */
    @Inject(method = "spreadTo", at = @At("HEAD"), cancellable = true)
    private void pnr$douseTorch(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState fluid, CallbackInfo ci) {
        BlockState unlit = fluid.is(FluidTags.WATER) ? Flames.dousedTorch(state) : null;
        if (unlit == null) return;
        level.setBlock(pos, unlit.setValue(BlockStateProperties.WATERLOGGED, fluid.isSource()), Block.UPDATE_ALL);
        if (level instanceof ServerLevel server) Flames.hiss(server, pos);
        ci.cancel();
    }
}
