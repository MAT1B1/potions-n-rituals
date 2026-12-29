package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class DeathEffect extends MobEffect {
    public DeathEffect() {
        super(MobEffectCategory.HARMFUL, 0x000000);
    }

    @Override
    public boolean isInstantaneous() {
        return true;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        applyEffect(world, null, entity);
        return super.applyEffectTick(world, entity, amplifier);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public void applyInstantaneousEffect(@NonNull ServerLevel world, @Nullable Entity effectEntity, @Nullable Entity attacker, @NonNull LivingEntity target, int amplifier, double proximity) {
        // Potion lancée : effectEntity est la potion elle-même, le lanceur est dans attacker.
        Entity author = attacker != null ? attacker : effectEntity;
        // Un nuage soigne le même mort-vivant en boucle : son contrecoup tuerait le lanceur.
        if (effectEntity instanceof AreaEffectCloud && isUndead(target) && !isBoss(target)) author = null;
        applyEffect(world, author, target);
        // Pas d'appel à super : il rejouerait applyEffectTick, donc l'effet une seconde fois.
    }

    private static void applyEffect(ServerLevel world, @Nullable Entity attacker, LivingEntity target) {
        if (!target.isAlive()) return;

        if (isBoss(target))
            handleBoss(world, attacker, target);
        else if (isUndead(target))
            handleUndead(world, attacker, target);
        else
            killTarget(world, attacker, target);

    }

    private static void handleBoss(ServerLevel world, @Nullable Entity attacker, LivingEntity target) {
        float maxHealth = target.getMaxHealth();
        float currentHealth = target.getHealth();

        // Un nuage frappe plusieurs fois : sans effet sur le boss, pas de contrecoup non plus.
        if (currentHealth <= maxHealth * ModConfig.get().boss_death_damage) return;
        target.setHealth(maxHealth * ModConfig.get().boss_death_damage);

        if (attacker instanceof LivingEntity livingAttacker)
            livingAttacker.hurtServer(world, new Backlash(world), livingAttacker.getMaxHealth() * ModConfig.get().boss_death_backlash);
    }

    private static void handleUndead(ServerLevel world, @Nullable Entity attacker, LivingEntity target) {
        target.setHealth(target.getMaxHealth() * ModConfig.get().undead_death_heal);

        if (attacker instanceof LivingEntity livingAttacker)
            livingAttacker.hurtServer(world, new Backlash(world), livingAttacker.getMaxHealth() * ModConfig.get().undead_death_backlash);
    }

    private static void killTarget(ServerLevel world, @Nullable Entity attacker, LivingEntity target) {
        if (attacker instanceof LivingEntity livingAttacker)
            ModUtils.kill(world, target, world.damageSources().mobAttack(livingAttacker));
        else
            ModUtils.kill(world, target, world.damageSources().magic());
    }

    /** Le prix de la Mort lancée : des dégâts magiques, que la rage de Berserk n'évite pas. */
    public static final class Backlash extends DamageSource {
        private Backlash(ServerLevel world) {
            super(world.damageSources().magic().typeHolder());
        }
    }

    private static boolean isBoss(LivingEntity e) {
        var type = e.getType();
        return type == EntityTypes.WITHER
                || type == EntityTypes.ENDER_DRAGON
                || type == EntityTypes.WARDEN
                || type == EntityTypes.ELDER_GUARDIAN;
    }

    private static boolean isUndead(LivingEntity e) {
        return e.is(EntityTypeTags.UNDEAD);
    }
}