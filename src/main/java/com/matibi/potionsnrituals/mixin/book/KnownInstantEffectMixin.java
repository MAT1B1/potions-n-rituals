package com.matibi.potionsnrituals.mixin.book;

import com.matibi.potionsnrituals.book.Discoveries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Boire ou manger. Les potions jetées et les nuages passent par SplashDoseMixin et CloudDoseMixin. */
@Mixin(PotionContents.class)
public abstract class KnownInstantEffectMixin {

    @Inject(method = "applyToLivingEntity", at = @At("HEAD"))
    private void pnr$discover(LivingEntity entity, float durationScale, CallbackInfo ci) {
        if (entity instanceof ServerPlayer player) Discoveries.instantEffects(player, (PotionContents) (Object) this);
    }
}
