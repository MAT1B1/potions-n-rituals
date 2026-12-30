package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class FrozenKeysMixin {
    @Shadow @Final public Options options;
    @Shadow public LocalPlayer player;

    /** Changer de vue ou écrire dans le chat reste possible. Le reste est oublié, sinon tout partirait d'un coup à la reprise. */
    @Inject(method = "handleKeybinds", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;handleKeybinds()V", shift = At.Shift.AFTER), cancellable = true)
    private void pnr$ignoreKeys(CallbackInfo ci) {
        if (player == null || !TimeBubbles.freezes(player)) return;
        for (KeyMapping key : options.keyMappings)
            while (key.consumeClick()) ;
        ci.cancel();
    }
}
