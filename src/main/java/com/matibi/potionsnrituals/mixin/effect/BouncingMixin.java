package com.matibi.potionsnrituals.mixin.effect;

import com.matibi.potionsnrituals.effect.ModEffects;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class BouncingMixin {

    /** Même règle que SlimeBlock#fallOn : pas de dégâts de chute tant que le rebond a lieu. */
    @ModifyVariable(method = "causeFallDamage", at = @At("HEAD"), argsOnly = true)
    private float pnr$bounceInsteadOfDamage(float damageModifier, double fallDistance, float modifier, DamageSource source) {
        LivingEntity self = (LivingEntity) (Object) this;
        if (!self.hasEffect(ModEffects.BOUNCING) || self.isSuppressingBounce() || !source.is(DamageTypes.FALL))
            return damageModifier;
        return self.level().getBlockState(self.getOnPosLegacy()).is(BlockTags.SUPPRESSES_BOUNCE) ? damageModifier : 0.0F;
    }
}
