package com.matibi.potionsnrituals.effect;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;

/** Marche spectrale : aucun objet ne peut être utilisé, ni dans le vide, ni sur un bloc, ni sur une entité. */
public final class GhostWalkItemBlocker {
    private GhostWalkItemBlocker() {}

    public static void register() {
        UseItemCallback.EVENT.register((player, _, hand) -> check(player, hand));
        UseBlockCallback.EVENT.register((player, _, hand, _) -> check(player, hand));
        UseEntityCallback.EVENT.register((player, _, hand, _, _) -> check(player, hand));
    }

    private static InteractionResult check(Player player, InteractionHand hand) {
        return !player.isSpectator() && player.hasEffect(ModEffects.GHOST_WALK) && !player.getItemInHand(hand).isEmpty()
                ? InteractionResult.FAIL
                : InteractionResult.PASS;
    }
}
