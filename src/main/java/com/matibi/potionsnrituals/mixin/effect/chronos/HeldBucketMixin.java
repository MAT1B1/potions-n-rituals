package com.matibi.potionsnrituals.mixin.effect.chronos;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.matibi.potionsnrituals.effect.helper.TimeBubbles;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BucketItem.class)
public class HeldBucketMixin {

    /** Le seau vise l'eau lui-même, sans passer par un clic sur un bloc : il se remplirait sans fin. */
    @WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;mayInteract(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Z"))
    private boolean pnr$notInBubble(Level level, Entity player, BlockPos pos, Operation<Boolean> original) {
        return !TimeBubbles.holds(level, pos) && original.call(level, player, pos);
    }
}
