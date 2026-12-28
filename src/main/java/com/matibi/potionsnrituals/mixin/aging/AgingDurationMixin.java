package com.matibi.potionsnrituals.mixin.aging;

import com.matibi.potionsnrituals.aging.AgingManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class AgingDurationMixin {

    /** Âge Mûr et Sénescence : les effets bénéfiques durent plus longtemps. */
    @ModifyVariable(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"),
            argsOnly = true)
    private MobEffectInstance pnr$scaleDuration(MobEffectInstance instance) {
        if (!((Object) this instanceof ServerPlayer player)) return instance;
        if (AgingManager.isUnscaled(instance)) return instance;
        if (instance.isInfiniteDuration() || instance.getDuration() <= 20) return instance;
        if (instance.getEffect().value().getCategory() == MobEffectCategory.HARMFUL) return instance;

        float multiplier = AgingManager.potionDurationMultiplier(player);
        return multiplier == 1.0f ? instance : instance.withScaledDuration(multiplier);
    }
}
