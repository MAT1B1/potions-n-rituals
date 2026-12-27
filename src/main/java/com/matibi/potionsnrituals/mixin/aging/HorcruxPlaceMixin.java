package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
public abstract class HorcruxPlaceMixin {

    /** Le stack est lu avant la pose : il est consommé (et parfois vidé) pendant {@code place}. */
    @Inject(method = "place", at = @At("HEAD"))
    private void pnr$prepareHorcrux(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        HorcruxManager.setPendingPlacement(context.getItemInHand().get(ModDataComponents.HORCRUX_ID));
    }

    @Inject(method = "place", at = @At("RETURN"))
    private void pnr$trackHorcrux(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue().consumesAction() && context.getLevel() instanceof ServerLevel level)
            HorcruxManager.onBlockPlaced(level, context.getClickedPos());
        else
            HorcruxManager.setPendingPlacement(null);
    }
}
