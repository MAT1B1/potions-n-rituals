package com.matibi.potionsnrituals.mixin.bans;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.matibi.potionsnrituals.config.Bans;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un objet interdit reste dans l'inventaire, mais ne fait plus rien. */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void refuseUse(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (Bans.refuses((ItemStack) (Object) this, player)) cir.setReturnValue(InteractionResult.FAIL);
    }

    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void refuseUseOn(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (Bans.refuses((ItemStack) (Object) this, context.getPlayer())) cir.setReturnValue(InteractionResult.FAIL);
    }

    @Inject(method = "interactLivingEntity", at = @At("HEAD"), cancellable = true)
    private void refuseInteract(Player player, LivingEntity target, InteractionHand hand, CallbackInfoReturnable<InteractionResult> cir) {
        if (Bans.refuses((ItemStack) (Object) this, player)) cir.setReturnValue(InteractionResult.FAIL);
    }

    @Inject(method = "hurtEnemy", at = @At("HEAD"), cancellable = true)
    private void refuseHit(LivingEntity mob, LivingEntity attacker, CallbackInfoReturnable<Boolean> cir) {
        if (Bans.refuses((ItemStack) (Object) this, attacker instanceof Player player ? player : null)) cir.setReturnValue(false);
    }

    @WrapWithCondition(method = "inventoryTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/Item;inventoryTick(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/EquipmentSlot;)V"))
    private boolean tickAllowed(Item item, ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
        return !Bans.isBanned(stack);
    }
}
