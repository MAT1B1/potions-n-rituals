package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.AttributeEffect;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.util.TickManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.effect.ServerMobEffectEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.NonNull;

public class BerserkEffect extends AttributeEffect {
    public BerserkEffect() {
        super(MobEffectCategory.NEUTRAL, 0xba0006);

        scale(Attributes.JUMP_STRENGTH, "berserk_jump", config -> config.berserk_jump);
        scale(Attributes.MOVEMENT_SPEED, "berserk_mvt", config -> config.berserk_speed);
        scale(Attributes.ATTACK_SPEED, "berserk_atk_speed", config -> config.berserk_attack_speed);
        scale(Attributes.ATTACK_DAMAGE, "berserk_atk_dmg", config -> config.berserk_damage);
        scale(Attributes.MINING_EFFICIENCY, "berserk_mining_efficiency", config -> config.berserk_mining);
        scale(Attributes.BLOCK_BREAK_SPEED, "berserk_mining_speed", config -> config.berserk_mining);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % 20 == 0;
    }

    @Override
    public void onMobRemoved(@NonNull ServerLevel level, @NonNull LivingEntity mob, int amplifier, Entity.@NonNull RemovalReason reason) {
        super.onMobRemoved(level, mob, amplifier, reason);
        TickManager.runLater(1, _ -> {
            mob.removeEffect(MobEffects.NIGHT_VISION);
            if (!mob.isDeadOrDying())
                mob.addEffect(new MobEffectInstance(ModEffects.AFTERMATH, ModConfig.get().berserk_aftermath_duration));
        });
    }

    @Override
    public void onEffectRemoved(@NonNull MobEffectInstance effectInstance, @NonNull LivingEntity entity) {
        super.onEffectRemoved(effectInstance, entity);
        var level = entity.level();
        if (!(level instanceof ServerLevel)) return;
        TickManager.runLater(1, _ -> {
            entity.removeEffect(MobEffects.NIGHT_VISION);
            if (!entity.isDeadOrDying())
                entity.addEffect(new MobEffectInstance(ModEffects.AFTERMATH, ModConfig.get().berserk_aftermath_duration));
        });
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, LivingEntity entity, int amplifier) {
        if (!entity.hasEffect(MobEffects.NIGHT_VISION))
            entity.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
        return true;
    }

    /** Ni pendant la rage, ni pendant son contrecoup : reboire à temps rendrait immortel. */
    public static boolean isExhausted(LivingEntity entity) {
        return entity.hasEffect(ModEffects.BERSERK) || entity.hasEffect(ModEffects.AFTERMATH);
    }

    public static void registerExhaustion() {
        ServerMobEffectEvents.ALLOW_ADD.register((instance, entity, _) -> {
            if (!instance.is(ModEffects.BERSERK) || !isExhausted(entity)) return true;
            // Voile d'oubli repose l'effet tel quel pour le cacher : rien n'est prolongé.
            MobEffectInstance current = entity.getEffect(ModEffects.BERSERK);
            return current != null && !instance.isInfiniteDuration()
                    && instance.getDuration() <= current.getDuration() && instance.getAmplifier() <= current.getAmplifier();
        });
    }

    public static void registerDeathHandler() {
        ServerLivingEntityEvents.ALLOW_DEATH.register((entity, damageSource, _) -> {
            if (!(entity instanceof Player player)) return true;
            if (!player.hasEffect(ModEffects.BERSERK)) return true;
            if (damageSource.is(DamageTypes.FELL_OUT_OF_WORLD) || damageSource.is(DamageTypes.GENERIC_KILL)
                    || damageSource instanceof DeathEffect.Backlash)
                return true;
            player.setHealth(1.0F);
            return false;
        });
    }
}
