package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un bloc figé n'apprend qu'à la reprise ce qui a changé à côté de lui : signal de redstone, support cassé... */
@Mixin(BlockBehaviour.BlockStateBase.class)
public class HeldBlockStateMixin {

    @Inject(method = "handleNeighborChanged", at = @At("HEAD"), cancellable = true)
    private void pnr$hearLater(Level level, BlockPos pos, Block changed, Orientation orientation, boolean moved, CallbackInfo ci) {
        if (!(level instanceof ServerLevel server) || !TimeBubbles.holds(server, pos)) return;
        TimeBubbles.missNeighbor(server, pos);
        ci.cancel();
    }

    @Inject(method = "updateShape", at = @At("HEAD"), cancellable = true)
    private void pnr$reshapeLater(LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos,
                                  BlockState neighbor, RandomSource random, CallbackInfoReturnable<BlockState> cir) {
        if (!(level instanceof ServerLevel server) || !TimeBubbles.holds(server, pos)) return;
        TimeBubbles.missShape(server, pos);
        cir.setReturnValue((BlockState) (Object) this);
    }
}
