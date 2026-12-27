package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.aging.AgingManager;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.mixin.ZombieVillagerAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import org.jspecify.annotations.NonNull;

public class RejuvenationEffect extends MobEffect {

    /** Durée de la guérison d'un zombie villageois (ticks) : plus rapide qu'avec la pomme dorée. */
    private static final int CURE_TICKS = 20 * 20;

    public RejuvenationEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF5E6A8);
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        switch (entity) {
            case ServerPlayer player -> {
                ModConfig cfg = ModConfig.get();
                AgingManager.addAge(player, -(long) (cfg.rejuvenation_age_per_second + (long) amplifier * cfg.rejuvenation_age_per_level));
            }
            case ZombieVillager zombie -> {
                if (!zombie.isConverting())
                    ((ZombieVillagerAccessor) zombie).pnr$startConverting(null, CURE_TICKS);
            }
            case AgeableMob mob -> {
                if (!mob.isBaby())
                    mob.setBaby(true);
            }
            case Mob mob when !mob.isBaby() -> mob.setBaby(true);
            default -> {
            }
        }
        return true;
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }
}
