package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;
import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class HorcruxBreakMixin {

    /** Un outil lié à un Horcruxe qui se brise est détruit. */
    @Inject(method = "applyDamage", at = @At("HEAD"))
    private void pnr$horcruxBreak(int newDamage, ServerPlayer player, Consumer<Item> onBreak, CallbackInfo ci) {
        ItemStack self = (ItemStack) (Object) this;
        if (!self.isDamageableItem() || newDamage < self.getMaxDamage()) return;

        UUID id = self.get(ModDataComponents.HORCRUX_ID);
        if (id != null)
            HorcruxManager.onItemDestroyed(id);
    }
}
