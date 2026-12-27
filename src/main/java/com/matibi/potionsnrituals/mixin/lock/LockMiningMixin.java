package com.matibi.potionsnrituals.mixin.lock;

import com.matibi.potionsnrituals.util.LockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public class LockMiningMixin {
    @Inject(method = "getDestroySpeed", at = @At("RETURN"), cancellable = true)
    public void pnr$slowDownPadlockedBlocks(BlockGetter level, BlockPos pos, CallbackInfoReturnable<Float> cir) {
        if (!LockUtils.isLocked(level, pos)) return;

        float originalProgress = cir.getReturnValue();
        cir.setReturnValue(originalProgress * 10.0F);
    }
}
