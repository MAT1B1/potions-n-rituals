package com.matibi.potionsnrituals.mixin.miasma;

import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(FoodData.class)
public abstract class NaturalRegenMixin {

    /** Un corps irrité par le Miasme guérit moins bien, pour la même faim dépensée. */
    @ModifyArg(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;healNaturally(F)V"))
    private float pnr$slowRegen(float amount, @Local(argsOnly = true) ServerPlayer player) {
        return amount * MiasmaManager.naturalRegenMultiplier(player);
    }
}
