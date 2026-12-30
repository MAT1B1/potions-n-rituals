package com.matibi.potionsnrituals.mixin.aging;

import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.book.Discoveries;
import com.matibi.potionsnrituals.miasma.MiasmaManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.alchemy.PotionContents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AreaEffectCloud.class)
public abstract class CloudDoseMixin {
    @Shadow private PotionContents potionContents;
    @Shadow private float potionDurationScale;
    @Unique private boolean pnr$doseCounted;

    /** Une seule dose par nuage, même si son lanceur y reste. */
    @Inject(method = "serverTick", at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
    private void pnr$countDose(ServerLevel level, CallbackInfo ci, @Local LivingEntity target) {
        if (target instanceof ServerPlayer touched) Discoveries.instantEffects(touched, potionContents);
        if (pnr$doseCounted || !(target instanceof ServerPlayer player) || ((AreaEffectCloud) (Object) this).getOwner() != player) return;
        pnr$doseCounted = true;
        AgingManager.onPotionDrunk(player);
        MiasmaManager.onPotionDrunk(player, potionContents, potionDurationScale);
    }
}
