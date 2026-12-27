package com.matibi.potionsnrituals.effect.custom.active;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.custom.EcholocationEffect;
import com.matibi.potionsnrituals.util.ActiveEffectUtils;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Écholocalisation + attaque sonique calquée sur le comportement vanilla {@code warden.SonicBoom}. */
public class WardenEchoEffect extends EcholocationEffect implements ActiveEffect {
    /** Délai vanilla entre le son de charge et le tir. */
    public static final int CHARGE_TICKS = 34;
    private static final double KNOCKBACK_VERTICAL = 0.5;
    private static final double KNOCKBACK_HORIZONTAL = 2.5;

    public WardenEchoEffect() {
        super(0x0B4F5C);
    }

    @Override
    public boolean useOnKeybind(ServerLevel level, Player player, int duration, int amplifier) {
        if (!(player instanceof ServerPlayer user)) return false;

        double reach = Math.max(ModConfig.get().warden_echo_range, ModConfig.get().warden_echo_vertical_range);
        LivingEntity target = ActiveEffectUtils.getLookedAtEntity(user, reach);
        if (target == null || !inRange(user, target)) return false;

        level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, user.getSoundSource(), 3.0F, 1.0F);
        TickManager.runLater(CHARGE_TICKS, _ -> fire(user, target));
        return true;
    }

    private static boolean inRange(ServerPlayer user, LivingEntity target) {
        return user.closerThan(target, ModConfig.get().warden_echo_range, ModConfig.get().warden_echo_vertical_range);
    }

    /** Comme pour le Warden, le tir suit sa cible à travers les murs et échoue si elle est sortie de portée pendant la charge. */
    private static void fire(ServerPlayer user, LivingEntity target) {
        if (user.isRemoved() || !user.isAlive() || !target.isAlive() || target.level() != user.level() || !inRange(user, target)) return;

        ServerLevel level = user.level();
        Vec3 source = user.position().add(0, user.getBbHeight() * 0.7, 0);
        Vec3 delta = target.getEyePosition().subtract(source);
        Vec3 direction = delta.normalize();
        int steps = Mth.floor(delta.length()) + 7;
        for (int i = 1; i < steps; i++) {
            Vec3 pos = source.add(direction.scale(i));
            level.sendParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        }

        level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_SONIC_BOOM, user.getSoundSource(), 3.0F, 1.0F);
        if (target.hurtServer(level, level.damageSources().sonicBoom(user), ModConfig.get().warden_echo_damage)) {
            double resisted = 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            target.push(direction.x * KNOCKBACK_HORIZONTAL * resisted,
                    direction.y * KNOCKBACK_VERTICAL * resisted,
                    direction.z * KNOCKBACK_HORIZONTAL * resisted);
        }
    }

    @Override
    public int[] getCooldowns(int amplifier) {
        return new int[]{
                ModConfig.get().warden_echo_short_cooldown,
                ModConfig.get().warden_echo_cooldown,
                ModConfig.get().warden_echo_long_cooldown
        };
    }
}
