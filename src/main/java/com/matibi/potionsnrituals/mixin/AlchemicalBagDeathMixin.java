package com.matibi.potionsnrituals.mixin;

import com.matibi.potionsnrituals.item.custom.talisman.AlchemicalBagItem;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class AlchemicalBagDeathMixin {

    /** Juste avant que l'inventaire tombe (jamais avec keepInventory). */
    @Inject(method = "dropEquipment", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;dropAll()V"))
    private void pnr$sendBagOut(ServerLevel level, CallbackInfo ci) {
        AlchemicalBagItem.sendBagOut(level, (Player) (Object) this);
    }
}
