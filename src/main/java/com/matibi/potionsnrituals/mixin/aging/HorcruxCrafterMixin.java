package com.matibi.potionsnrituals.mixin.aging;

import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CrafterBlock;
import net.minecraft.world.level.block.entity.CrafterBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/** Même règle que l'établi : un Horcruxe consommé par un crafter est détruit, sauf si le résultat le conserve. */
@Mixin(CrafterBlock.class)
public abstract class HorcruxCrafterMixin {

    @Inject(method = "dispenseFrom", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/world/level/block/CrafterBlock;dispenseItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/CrafterBlockEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/crafting/RecipeHolder;)V"))
    private void pnr$destroyUsedHorcruxes(BlockState state, ServerLevel level, BlockPos pos, CallbackInfo ci,
                                          @Local CrafterBlockEntity crafter, @Local ItemStack result) {
        UUID kept = result.get(ModDataComponents.HORCRUX_ID);
        for (ItemStack ingredient : crafter.getItems()) {
            UUID id = ingredient.get(ModDataComponents.HORCRUX_ID);
            if (id != null && !id.equals(kept) && ingredient.getCount() == 1)
                HorcruxManager.onItemDestroyed(id);
        }
    }
}
