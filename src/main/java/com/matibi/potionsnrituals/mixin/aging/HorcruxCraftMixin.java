package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(ResultSlot.class)
public abstract class HorcruxCraftMixin {

    @Shadow @Final private Player player;

    /** Retirer un Horcruxe de l'établi en désigne le propriétaire. */
    @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
    private void pnr$bindHorcrux(ItemStack stack, CallbackInfo ci) {
        UUID id = stack.get(ModDataComponents.HORCRUX_ID);
        if (id != null && this.player instanceof ServerPlayer serverPlayer)
            HorcruxManager.bindItem(serverPlayer, id);
    }
}
