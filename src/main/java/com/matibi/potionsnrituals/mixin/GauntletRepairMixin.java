package com.matibi.potionsnrituals.mixin;

import com.matibi.potionsnrituals.item.custom.talisman.GauntletItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RepairItemRecipe.class)
public abstract class GauntletRepairMixin {

    @Inject(method = "canCombine", at = @At("HEAD"), cancellable = true)
    private static void pnr$keepGauntletStones(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> cir) {
        if (first.getItem() instanceof GauntletItem) cir.setReturnValue(false);
    }
}
