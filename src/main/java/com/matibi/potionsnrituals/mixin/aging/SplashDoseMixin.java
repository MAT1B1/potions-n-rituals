package com.matibi.potionsnrituals.mixin.aging;

import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.book.Discoveries;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownSplashPotion.class)
public abstract class SplashDoseMixin {

    /** Se lancer une potion compte comme la boire ; en recevoir une d'un ennemi ne fait pas vieillir. */
    @Inject(method = "onHitAsPotion", at = @At(value = "INVOKE", target = "Ljava/lang/Math;sqrt(D)D"))
    private void pnr$countDose(ServerLevel level, ItemStack potion, HitResult hit, CallbackInfo ci, @Local LivingEntity target) {
        if (target instanceof ServerPlayer hitPlayer)
            Discoveries.instantEffects(hitPlayer, potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
        if (target instanceof ServerPlayer player && ((ThrownSplashPotion) (Object) this).getOwner() == player) {
            AgingManager.onPotionDrunk(player);
            MiasmaManager.onPotionDrunk(player, potion.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY),
                    potion.getOrDefault(DataComponents.POTION_DURATION_SCALE, 1.0F));
        }
    }
}
