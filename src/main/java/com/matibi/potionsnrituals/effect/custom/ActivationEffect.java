package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.effect.helper.RedstoneAura;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.NonNull;

/** Le porteur alimente la redstone comme un bloc de redstone posé là où il se tient (voir RedstoneAura). */
public class ActivationEffect extends MobEffect {
    public ActivationEffect() {
        super(MobEffectCategory.NEUTRAL, 0xD01B0B);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel level, @NonNull LivingEntity entity, int amplifier) {
        RedstoneAura.track(entity);
        return true;
    }
}
