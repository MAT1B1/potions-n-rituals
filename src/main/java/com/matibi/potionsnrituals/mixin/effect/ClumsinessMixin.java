package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
public class ClumsinessMixin {
    // HEAD s'exécute d'abord sur le thread réseau : on attend le passage au thread serveur.
    @Inject(method = "handlePunch", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V",
            shift = At.Shift.AFTER))
    private void clumsiness_swing(
            ServerboundPunchPacket packet,
            CallbackInfo ci
    ) {
        ServerGamePacketListenerImpl self = (ServerGamePacketListenerImpl)(Object)this;
        ServerPlayer player = self.player;

        if (!player.hasEffect(ModEffects.CLUMSINESS)) return;

        if (player.getRandom().nextInt(100) < ModConfig.get().drop_percentage) {
            player.drop(false);
        }
    }
}
