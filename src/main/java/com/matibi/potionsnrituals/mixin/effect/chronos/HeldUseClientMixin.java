package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** La même réponse que {@link HeldUseMixin}, pour que le client ne montre pas un changement que le serveur refuse. */
@Mixin(MultiPlayerGameMode.class)
public class HeldUseClientMixin {

    @Inject(method = "performUseItemOn", at = @At("HEAD"), cancellable = true)
    private void pnr$ignoreHeldBlock(LocalPlayer player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (TimeBubbles.holds(player.level(), hit.getBlockPos())) cir.setReturnValue(InteractionResult.PASS);
    }
}
