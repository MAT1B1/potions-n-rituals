package com.matibi.potionsnrituals.ritual.trial;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Va au piédestal le plus proche et le frappe, tant que la créature n'a pas d'autre ennemi. */
public class BreakPedestalGoal extends Goal {
    private static final int HIT_INTERVAL = 20;
    private static final double REACH = 1.6;

    private final Mob mob;
    private final Supplier<List<BlockPos>> pedestals;
    private final Consumer<BlockPos> onHit;
    private @Nullable BlockPos target;
    private int cooldown = HIT_INTERVAL;
    private int repath = 0;

    public BreakPedestalGoal(Mob mob, Supplier<List<BlockPos>> pedestals, Consumer<BlockPos> onHit) {
        this.mob = mob;
        this.pedestals = pedestals;
        this.onHit = onHit;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (this.mob.getTarget() != null) return false;
        this.target = this.pedestals.get().stream()
                .min(Comparator.comparingDouble(pos -> pos.distToCenterSqr(this.mob.position())))
                .orElse(null);
        return this.target != null;
    }

    @Override
    public boolean canContinueToUse() {
        return this.mob.getTarget() == null && this.target != null;
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void start() {
        this.repath = 0;
        this.cooldown = HIT_INTERVAL;
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.mob.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (this.target == null) return;
        Vec3 middle = Vec3.atCenterOf(this.target);
        this.mob.getLookControl().setLookAt(middle.x, middle.y, middle.z);

        double distance = Math.hypot(this.mob.getX() - middle.x, this.mob.getZ() - middle.z);
        if (distance <= REACH + this.mob.getBbWidth() / 2 && Math.abs(this.mob.getY() - this.target.getY()) <= 2) {
            this.mob.getNavigation().stop();
            if (--this.cooldown > 0) return;
            this.cooldown = HIT_INTERVAL;
            this.mob.swing(InteractionHand.MAIN_HAND, SwingAnimation.DEFAULT, true);
            this.onHit.accept(this.target);
        } else if (--this.repath <= 0) {
            this.repath = 10;
            // Une créature volante n'a pas toujours de chemin : elle fonce tout droit.
            if (!this.mob.getNavigation().moveTo(middle.x, this.target.getY(), middle.z, 1, 1.0))
                this.mob.getMoveControl().setWantedPosition(middle.x, middle.y + 0.5, middle.z, 1.0);
        }
    }
}
