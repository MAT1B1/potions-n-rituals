package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un bloc figé ne répond pas, mais l'objet en main peut encore servir : lancer une potion, manger... */
@Mixin(ServerPlayerGameMode.class)
public class HeldUseMixin {

    @Inject(method = "useItemOn", at = @At("HEAD"), cancellable = true)
    private void pnr$ignoreHeldBlock(ServerPlayer player, Level level, ItemStack stack, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (TimeBubbles.holds(level, hit.getBlockPos())) cir.setReturnValue(InteractionResult.PASS);
    }
}
