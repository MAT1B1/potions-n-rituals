package com.matibi.potionsnrituals.mixin.effect;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Mob.class)
public interface MobGoalAccessor {
    @Accessor("goalSelector")
    GoalSelector pnr$getGoalSelector();

    @Accessor("targetSelector")
    GoalSelector pnr$getTargetSelector();
}
