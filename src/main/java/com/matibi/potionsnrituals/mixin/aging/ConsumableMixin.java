package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import com.matibi.potionsnrituals.potion.RefusedPotions;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

@Mixin(Consumable.class)
public abstract class ConsumableMixin {

    /** Des deux côtés : sinon le client jouerait l'animation et croirait la potion bue. */
    @Inject(method = "startConsuming", at = @At("HEAD"), cancellable = true)
    private void pnr$refuseUseless(LivingEntity entity, ItemStack stack, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (!stack.is(Items.POTION)) return;
        Component refusal = RefusedPotions.refusal(entity, stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
        if (refusal == null) return;
        if (entity instanceof ServerPlayer player) player.sendOverlayMessage(refusal);
        cir.setReturnValue(InteractionResult.FAIL);
    }

    /** Boire une potion use le corps ; consommer un objet lié à un Horcruxe le détruit. */
    @Inject(method = "onConsume", at = @At("HEAD"))
    private void pnr$onConsume(Level level, LivingEntity entity, ItemStack stack, CallbackInfoReturnable<ItemStack> cir) {
        if (level.isClientSide()) return;

        // La nourriture infusée porte les mêmes effets qu'une potion.
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (entity instanceof ServerPlayer player) {
            if (stack.is(Items.POTION) || contents != null && contents.hasEffects())
                AgingManager.onPotionDrunk(player);
            if (contents != null)
                MiasmaManager.onPotionDrunk(player, contents, stack.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0F));
            if (stack.is(Items.MILK_BUCKET))
                MiasmaManager.onMilkDrunk(player);
        }

        UUID horcrux = stack.get(ModDataComponents.HORCRUX_ID);
        if (horcrux != null)
            HorcruxManager.onItemDestroyed(horcrux);
    }
}
