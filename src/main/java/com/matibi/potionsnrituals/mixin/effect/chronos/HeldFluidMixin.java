package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FlowingFluid.class)
public class HeldFluidMixin {

    /** L'eau s'arrête au bord de la bulle, et reprend sa course avec le temps. */
    @Inject(method = "spreadTo", at = @At("HEAD"), cancellable = true)
    private void pnr$stopAtBubble(LevelAccessor level, BlockPos pos, BlockState state, Direction direction, FluidState target, CallbackInfo ci) {
        if (!(level instanceof ServerLevel server)) return;
        int pause = TimeBubbles.pause(server, pos);
        if (pause <= 0) return;
        BlockPos source = pos.relative(direction.getOpposite());
        FluidState flowing = server.getFluidState(source);
        if (!flowing.isEmpty()) server.scheduleTick(source, flowing.getType(), pause);
        ci.cancel();
    }
}
