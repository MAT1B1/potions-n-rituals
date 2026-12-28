package com.matibi.potionsnrituals.mixin;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

/** Les effets tels que la potion a été déclarée, sans la durée choisie dans la config. */
@Mixin(Potion.class)
public interface PotionAccessor {
    @Accessor("effects")
    List<MobEffectInstance> pnr$getOriginalEffects();
}
