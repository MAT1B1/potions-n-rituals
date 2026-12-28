package com.matibi.potionsnrituals.effect.custom.active;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.helper.LoveFollowGoal;
import com.matibi.potionsnrituals.mixin.effect.MobGoalAccessor;
import com.matibi.potionsnrituals.util.ActiveEffectUtils;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.ai.behavior.BehaviorUtils;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

public class LoveEffect extends MobEffect implements ActiveEffect {
    public LoveEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF69B4);
    }

    @Override
    public boolean useOnKeybind(ServerLevel world, Player player, int duration, int amplifier) {
        if (!(player instanceof ServerPlayer user)) return false;
        if (!user.hasEffect(ModEffects.LOVE)) return false;
        if (user.hasEffect(ModEffects.PREGNANT)) return false;

        LivingEntity target = ActiveEffectUtils.getLookedAtEntity(user, ModConfig.get().max_distance_pregnancy);
        if (!(target instanceof AgeableMob ageable)) return false;
        if (!ageable.isAlive() || ageable.isBaby()) return false;
        if (!user.hasLineOfSight(target)) return false;

        user.setAttached(ModAttachments.PREGNANCY_CHILD, ageable.getType());

        // Refusée par le Contre-effet : l'Amour n'est pas dépensé.
        if (!user.addEffect(new MobEffectInstance(ModEffects.PREGNANT, ModConfig.get().pregnancy_duration, 0))) {
            user.removeAttached(ModAttachments.PREGNANCY_CHILD);
            return false;
        }
        user.removeEffect(ModEffects.LOVE);
        return true;
    }

    // ── Sur un mob ────────────────────────────────────────────────────────────

    /** Retient qui a lancé la potion : c'est ce joueur que le mob aime. Sans lanceur connu, il aime tous les joueurs. */
    public static void rememberBeloved(Mob mob, @Nullable Entity source) {
        Entity thrower = source instanceof TraceableEntity traceable ? traceable.getOwner() : source;
        if (thrower instanceof Player player)
            mob.setAttached(ModAttachments.LOVE_TARGET, player.getUUID());
    }

    /** Vrai si le mob est sous l'effet Amour et que ce joueur en est l'objet : il ne l'attaque plus. */
    public static boolean loves(Mob mob, Player player) {
        if (!mob.hasEffect(ModEffects.LOVE)) return false;
        UUID beloved = mob.getAttached(ModAttachments.LOVE_TARGET);
        return beloved == null || beloved.equals(player.getUUID());
    }

    public static @Nullable Player findBeloved(Mob mob) {
        double range = ModConfig.get().love_follow_range;
        Player nearest = null;
        for (Player player : mob.level().players()) {
            if (!player.isAlive() || player.isSpectator() || !loves(mob, player)) continue;
            if (player.distanceToSqr(mob) > range * range) continue;
            if (nearest == null || player.distanceToSqr(mob) < nearest.distanceToSqr(mob)) nearest = player;
        }
        return nearest;
    }

    /** Un mob hostile se contente de ne plus attaquer ; les passifs et les neutres suivent le joueur. */
    public static boolean follows(Mob mob) {
        return !(mob instanceof Enemy) || mob instanceof NeutralMob;
    }

    public static double followSpeed(Mob mob) {
        // Les villageois ont une vitesse de base élevée que leur IA divise par deux.
        return ModConfig.get().love_follow_speed * (mob instanceof AbstractVillager ? 0.5 : 1.0);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 10 == 0;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        if (!(entity instanceof Mob mob)) return true;

        // Même rythme et même position que les cœurs d'Animal#aiStep pendant la reproduction.
        world.sendParticles(ParticleTypes.HEART, mob.getRandomX(1.0), mob.getRandomY() + 0.5, mob.getRandomZ(1.0), 1, 0, 0, 0, 0);

        if (follows(mob)) follow(mob);
        return true;
    }

    private static void follow(Mob mob) {
        if (mob.getBrain().checkMemory(MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED)) {
            // Mobs à cerveau (villageois, chèvre, grenouille...) : leurs objectifs passent par la mémoire.
            if (LoveFollowGoal.cannotMove(mob)) return;
            Player beloved = findBeloved(mob);
            if (beloved != null && mob.distanceToSqr(beloved) > LoveFollowGoal.START_DISTANCE * LoveFollowGoal.START_DISTANCE)
                BehaviorUtils.setWalkAndLookTargetMemories(mob, beloved, (float) followSpeed(mob), (int) LoveFollowGoal.STOP_DISTANCE);
            return;
        }

        GoalSelector goals = ((MobGoalAccessor) mob).pnr$getGoalSelector();
        if (goals.getAvailableGoals().stream().noneMatch(goal -> goal.getGoal() instanceof LoveFollowGoal))
            goals.addGoal(LoveFollowGoal.PRIORITY, new LoveFollowGoal(mob));
    }

    @Override
    public void onEffectRemoved(@NonNull MobEffectInstance instance, @NonNull LivingEntity entity) {
        super.onEffectRemoved(instance, entity);
        if (!entity.level().isClientSide()) entity.removeAttached(ModAttachments.LOVE_TARGET);
    }

    public static void registerPeace() {
        // Couvre aussi les attaques sans cible : contact d'un slime, explosion ou projectile déjà lancé.
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, _) ->
                !(entity instanceof Player player && source.getEntity() instanceof Mob mob && loves(mob, player)));
    }
}
