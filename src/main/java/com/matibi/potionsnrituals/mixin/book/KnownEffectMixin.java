package com.matibi.potionsnrituals.mixin.book;

import com.matibi.potionsnrituals.book.Discoveries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class KnownEffectMixin {

    @Inject(method = "onEffectAdded", at = @At("HEAD"))
    private void pnr$discover(MobEffectInstance effect, Entity source, CallbackInfo ci) {
        Discoveries.effect((ServerPlayer) (Object) this, effect.getEffect());
    }
}
