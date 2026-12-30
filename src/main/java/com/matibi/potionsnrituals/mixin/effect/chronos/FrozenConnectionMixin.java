package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Un autre joueur pris dans la bulle est en pause : ce que son client envoie encore est refusé, sans l'expulser. */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class FrozenConnectionMixin {
    @Unique private static final String ON_SERVER_THREAD = "Lnet/minecraft/network/protocol/PacketUtils;ensureRunningOnSameThread(Lnet/minecraft/network/protocol/Packet;Lnet/minecraft/network/PacketListener;Lnet/minecraft/server/level/ServerLevel;)V";

    @Shadow public ServerPlayer player;
    @Shadow private Vec3 awaitingPositionFromClient;
    @Shadow private int tickCount;
    @Shadow private int receivedMovePacketCount;
    @Shadow private int knownMovePacketCount;
    @Shadow private boolean clientIsFloating;
    @Shadow private boolean clientVehicleIsFloating;

    @Shadow public abstract void resetPosition();
    @Shadow public abstract void teleport(double x, double y, double z, float yRot, float xRot);
    @Shadow public abstract void ackBlockChangesUpTo(int sequence);

    /** Figé en plein saut, il serait pris pour un tricheur qui vole. */
    @Inject(method = "tickPlayer", at = @At("HEAD"), cancellable = true)
    private void pnr$pause(CallbackInfoReturnable<Boolean> cir) {
        if (!TimeBubbles.freezes(player)) return;
        resetPosition();
        tickCount++;
        knownMovePacketCount = receivedMovePacketCount;
        clientIsFloating = false;
        clientVehicleIsFloating = false;
        cir.setReturnValue(false);
    }

    /** Son client a pu avancer avant d'apprendre l'arrêt du temps : il est ramené une fois là où le serveur l'a figé. */
    @Inject(method = "handleMovePlayer", at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER), cancellable = true)
    private void pnr$stayThere(ServerboundMovePlayerPacket packet, CallbackInfo ci) {
        if (!TimeBubbles.freezes(player)) return;
        Vec3 sent = new Vec3(packet.getX(player.getX()), packet.getY(player.getY()), packet.getZ(player.getZ()));
        if (awaitingPositionFromClient == null && !player.isPassenger() && sent.distanceToSqr(player.position()) > 1.0E-4)
            teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        ci.cancel();
    }

    @Inject(method = {"handleMoveVehicle", "handlePaddleBoat", "handleAttack", "handleInteract", "handlePunch"},
            at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER), cancellable = true)
    private void pnr$refuse(CallbackInfo ci) {
        if (TimeBubbles.freezes(player)) ci.cancel();
    }

    /** Son client croit déjà avoir déplacé l'objet : le serveur lui renvoie l'inventaire. */
    @Inject(method = {"handleContainerClick", "handleContainerButtonClick", "handleContainerSlotStateChanged", "handlePlaceRecipe", "handleSelectTrade",
            "handleRenameItem", "handleSetBeaconPacket", "handleSetCreativeModeSlot", "handleEditBook", "handleSignUpdate"},
            at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER), cancellable = true)
    private void pnr$refuseMenu(CallbackInfo ci) {
        if (!TimeBubbles.freezes(player)) return;
        player.containerMenu.sendAllDataToRemote();
        ci.cancel();
    }

    @Inject(method = "handlePlayerAction", at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER), cancellable = true)
    private void pnr$refuseAction(ServerboundPlayerActionPacket packet, CallbackInfo ci) {
        pnr$refuseUse(packet.getSequence(), ci);
    }

    @Inject(method = "handleUseItemOn", at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER), cancellable = true)
    private void pnr$refuseBlock(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
        pnr$refuseUse(packet.sequence(), ci);
    }

    @Inject(method = "handleUseItem", at = @At(value = "INVOKE", target = ON_SERVER_THREAD, shift = At.Shift.AFTER), cancellable = true)
    private void pnr$refuseItem(ServerboundUseItemPacket packet, CallbackInfo ci) {
        pnr$refuseUse(packet.sequence(), ci);
    }

    /** L'accusé de réception efface ce que son client avait montré d'avance. */
    @Unique
    private void pnr$refuseUse(int sequence, CallbackInfo ci) {
        if (!TimeBubbles.freezes(player)) return;
        ackBlockChangesUpTo(sequence);
        player.containerMenu.sendAllDataToRemote();
        ci.cancel();
    }
}
