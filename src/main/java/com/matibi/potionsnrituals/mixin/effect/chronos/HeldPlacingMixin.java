package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public class HeldPlacingMixin {

    @ModifyReturnValue(method = "canPlace", at = @At("RETURN"))
    private boolean pnr$notInBubble(boolean possible, BlockPlaceContext context) {
        return possible && !TimeBubbles.holds(context.getLevel(), context.getClickedPos());
    }
}
