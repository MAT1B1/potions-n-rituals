package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Mixin(ResultSlot.class)
public abstract class HorcruxCraftMixin {

    @Shadow @Final private Player player;
    @Shadow @Final private CraftingContainer craftSlots;

    /** Horcruxe porté par le dernier résultat retiré : une recette qui le conserve ne le détruit pas. */
    @Unique private UUID pnr$craftedHorcrux;
    @Unique private final Set<UUID> pnr$usedHorcruxes = new HashSet<>();

    /** Retirer un Horcruxe de l'établi en désigne le propriétaire. */
    @Inject(method = "checkTakeAchievements", at = @At("HEAD"))
    private void pnr$bindHorcrux(ItemStack stack, CallbackInfo ci) {
        UUID id = stack.get(ModDataComponents.HORCRUX_ID);
        if (id == null || !(this.player instanceof ServerPlayer serverPlayer)) return;
        this.pnr$craftedHorcrux = id;
        HorcruxManager.bindItem(serverPlayer, id);
    }

    @Inject(method = "onTake", at = @At("HEAD"))
    private void pnr$noteUsedHorcruxes(Player player, ItemStack carried, CallbackInfo ci) {
        this.pnr$usedHorcruxes.clear();
        if (this.player instanceof ServerPlayer)
            pnr$collectHorcruxes(this.pnr$usedHorcruxes);
    }

    /** Un Horcruxe utilisé comme ingrédient est détruit, sauf s'il survit dans le résultat ou dans la grille. */
    @Inject(method = "onTake", at = @At("RETURN"))
    private void pnr$destroyUsedHorcruxes(Player player, ItemStack carried, CallbackInfo ci) {
        if (!this.pnr$usedHorcruxes.isEmpty()) {
            Set<UUID> remaining = new HashSet<>();
            pnr$collectHorcruxes(remaining);
            this.pnr$usedHorcruxes.removeAll(remaining);
            this.pnr$usedHorcruxes.remove(this.pnr$craftedHorcrux);
            this.pnr$usedHorcruxes.forEach(HorcruxManager::onItemDestroyed);
            this.pnr$usedHorcruxes.clear();
        }
        this.pnr$craftedHorcrux = null;
    }

    @Unique
    private void pnr$collectHorcruxes(Set<UUID> ids) {
        for (int slot = 0; slot < this.craftSlots.getContainerSize(); slot++) {
            UUID id = this.craftSlots.getItem(slot).get(ModDataComponents.HORCRUX_ID);
            if (id != null) ids.add(id);
        }
    }
}
