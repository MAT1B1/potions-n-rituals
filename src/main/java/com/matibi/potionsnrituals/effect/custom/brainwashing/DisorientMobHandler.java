package com.matibi.potionsnrituals.effect.custom.brainwashing;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.world.entity.monster.Monster;

public class DisorientMobHandler {

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(world -> {
            if (world.getGameTime() % 5 != 0) return;

            world.getAllEntities().forEach(entity -> {
                if (!(entity instanceof Monster mob) || !mob.hasEffect(ModEffects.BRAINWASHING)) return;

                world.getEntitiesOfClass(Monster.class,
                        mob.getBoundingBox().inflate(ModConfig.get().brainwashing_range),
                        m -> m != mob && m.isAlive()
                ).stream()
                        .min(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(mob)))
                        .ifPresent(mob::setTarget);
            });
        });
    }
}
