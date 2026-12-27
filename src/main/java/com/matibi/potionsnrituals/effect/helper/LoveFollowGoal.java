package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.custom.active.LoveEffect;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

import java.util.EnumSet;

/** Calqué sur FollowOwnerGoal, sans la téléportation : le mob amoureux marche jusqu'au joueur. */
public class LoveFollowGoal extends Goal {
    /** Sous la panique (1), au-dessus de la nourriture et de la promenade. */
    public static final int PRIORITY = 2;
    public static final double START_DISTANCE = 4.0;
    public static final double STOP_DISTANCE = 2.5;

    private final Mob mob;
    private @Nullable Player beloved;
    private int timeToRecalcPath;

    public LoveFollowGoal(Mob mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public static boolean cannotMove(Mob mob) {
        return mob.isPassenger() || mob.isLeashed() || mob instanceof TamableAnimal pet && pet.isOrderedToSit();
    }

    @Override
    public boolean canUse() {
        if (cannotMove(mob)) return false;
        beloved = LoveEffect.findBeloved(mob);
        return beloved != null && mob.distanceToSqr(beloved) > START_DISTANCE * START_DISTANCE;
    }

    @Override
    public boolean canContinueToUse() {
        if (beloved == null || !beloved.isAlive() || beloved.isSpectator() || cannotMove(mob) || !LoveEffect.loves(mob, beloved))
            return false;
        double range = ModConfig.get().love_follow_range;
        double distance = mob.distanceToSqr(beloved);
        return beloved.level() == mob.level() && distance > STOP_DISTANCE * STOP_DISTANCE && distance <= range * range;
    }

    @Override
    public void start() {
        timeToRecalcPath = 0;
    }

    @Override
    public void stop() {
        beloved = null;
        mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (beloved == null) return;
        mob.getLookControl().setLookAt(beloved, 10.0F, mob.getMaxHeadXRot());
        if (--timeToRecalcPath > 0) return;
        timeToRecalcPath = adjustedTickDelay(10);
        mob.getNavigation().moveTo(beloved, LoveEffect.followSpeed(mob));
    }
}
