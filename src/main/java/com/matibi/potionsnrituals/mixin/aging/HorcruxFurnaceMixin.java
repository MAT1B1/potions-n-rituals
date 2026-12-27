package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

/** Un Horcruxe brûlé comme combustible ou cuit dans un four est détruit. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class HorcruxFurnaceMixin {

    @Inject(method = "consumeFuel", at = @At("HEAD"))
    private static void pnr$horcruxBurned(ServerLevel level, BlockPos pos, NonNullList<ItemStack> items, ItemStack fuel, CallbackInfo ci) {
        UUID id = fuel.get(ModDataComponents.HORCRUX_ID);
        if (id != null)
            HorcruxManager.onItemDestroyed(id);
    }

    @Inject(method = "burn", at = @At("HEAD"))
    private static void pnr$horcruxSmelted(NonNullList<ItemStack> items, ItemStack input, ItemStack result, CallbackInfo ci) {
        UUID id = input.get(ModDataComponents.HORCRUX_ID);
        if (id != null && !id.equals(result.get(ModDataComponents.HORCRUX_ID)))
            HorcruxManager.onItemDestroyed(id);
    }
}
