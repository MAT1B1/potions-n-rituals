package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Ce qu'un joueur ne peut pas faire à ce qui est figé, même s'il a lui-même arrêté le temps. */
@Mixin(Player.class)
public class FrozenPlayerMixin {

    /** Objets au sol, orbes, flèches plantées ; et les slimes, qui blessent quand on les touche. */
    @Inject(method = "touch", at = @At("HEAD"), cancellable = true)
    private void pnr$leaveFrozen(Entity entity, CallbackInfo ci) {
        if (TimeBubbles.freezes(entity)) ci.cancel();
    }

    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void pnr$noAnswer(Entity entity, InteractionHand hand, Vec3 location, CallbackInfoReturnable<InteractionResult> cir) {
        if (TimeBubbles.freezes(entity)) cir.setReturnValue(InteractionResult.PASS);
    }

    /** Le refus du mode Aventure : le client et le serveur le demandent tous deux avant de casser un bloc. */
    @ModifyReturnValue(method = "blockActionRestricted", at = @At("RETURN"))
    private boolean pnr$unbreakable(boolean restricted, Level level, BlockPos pos, GameType gameType) {
        return restricted || TimeBubbles.holds(level, pos);
    }
}
