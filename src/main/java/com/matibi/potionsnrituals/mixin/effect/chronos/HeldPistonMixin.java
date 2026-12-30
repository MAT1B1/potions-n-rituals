package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

/** Un piston ne pousse, ne tire et ne casse rien dans une bulle. Il réessaie quand le temps reprend. */
@Mixin(PistonStructureResolver.class)
public class HeldPistonMixin {
    @Shadow @Final private Level level;
    @Shadow @Final private BlockPos pistonPos;
    @Shadow @Final private BlockPos startPos;
    @Shadow @Final private Direction pushDirection;
    @Shadow @Final private List<BlockPos> toPush;
    @Shadow @Final private List<BlockPos> toDestroy;

    @ModifyReturnValue(method = "resolve", at = @At("RETURN"))
    private boolean pnr$blockedByTime(boolean possible) {
        if (!possible) return false;
        boolean held = TimeBubbles.holds(level, startPos)
                || toDestroy.stream().anyMatch(pos -> TimeBubbles.holds(level, pos))
                || toPush.stream().anyMatch(pos -> TimeBubbles.holds(level, pos) || TimeBubbles.holds(level, pos.relative(pushDirection)));
        if (held && level instanceof ServerLevel server) TimeBubbles.missNeighbor(server, pistonPos);
        return !held;
    }
}
