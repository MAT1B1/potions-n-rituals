package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ActiveEffect;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Écholocalisation + attaque sonique calquée sur le comportement vanilla {@code warden.SonicBoom}. */
public class WardenEchoEffect extends EcholocationEffect implements ActiveEffect {
    /** Délai vanilla entre le son de charge et le tir. */
    public static final int CHARGE_TICKS = 34;
    private static final double BEAM_RADIUS = 0.5;
    private static final double KNOCKBACK_VERTICAL = 0.5;
    private static final double KNOCKBACK_HORIZONTAL = 2.5;

    public WardenEchoEffect() {
        super(0x0B4F5C);
    }

    /** Sa propre portée. Avec une Écholocalisation en plus, qui se tait alors, c'est la plus longue des deux qui compte. */
    @Override
    protected double range(ServerPlayer player, int amplifier) {
        double range = ModConfig.get().warden_echo_detection_range + amplifier * ModConfig.get().warden_echo_detection_range_per_level;
        MobEffectInstance echolocation = player.getEffect(ModEffects.ECHOLOCATION);
        return echolocation == null ? range : Math.max(range, super.range(player, echolocation.getAmplifier()));
    }

    /** Aucune cible à viser : le tir part toujours, et sa recharge avec. */
    @Override
    public boolean useOnKeybind(ServerLevel level, Player player, int duration, int amplifier) {
        if (!(player instanceof ServerPlayer user)) return false;

        level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_SONIC_CHARGE, user.getSoundSource(), 3.0F, 1.0F);
        TickManager.runLater(CHARGE_TICKS, _ -> fire(user, amplifier));
        return true;
    }

    /** Part tout droit là où le joueur regarde à la fin de la charge, à travers les murs, et touche tout ce qui est sur sa ligne. */
    private static void fire(ServerPlayer user, int amplifier) {
        if (user.isRemoved() || !user.isAlive()) return;

        ServerLevel level = user.level();
        double range = ModConfig.get().warden_echo_attack_range + amplifier * ModConfig.get().warden_echo_attack_range_per_level;
        Vec3 direction = user.getViewVector(1.0F);
        Vec3 start = user.getEyePosition();
        Vec3 end = start.add(direction.scale(range));

        // Dessiné depuis le torse, pour ne pas boucher la vue du joueur.
        Vec3 source = user.position().add(0, user.getBbHeight() * 0.7, 0);
        Vec3 beam = end.subtract(source);
        int steps = Math.max(1, Mth.floor(beam.length()));
        for (int i = 1; i <= steps; i++) {
            Vec3 pos = source.add(beam.scale((double) i / steps));
            // Visible au-delà des 32 blocs habituels : la portée se règle.
            level.sendParticles(ParticleTypes.SONIC_BOOM, true, false, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        }
        level.playSound(null, user.getX(), user.getY(), user.getZ(), SoundEvents.WARDEN_SONIC_BOOM, user.getSoundSource(), 3.0F, 1.0F);

        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(BEAM_RADIUS),
                entity -> isHit(user, entity, start, end))) {
            if (!target.hurtServer(level, level.damageSources().sonicBoom(user), ModConfig.get().warden_echo_damage)) continue;
            double resisted = 1.0 - target.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE);
            target.push(direction.x * KNOCKBACK_HORIZONTAL * resisted,
                    direction.y * KNOCKBACK_VERTICAL * resisted,
                    direction.z * KNOCKBACK_HORIZONTAL * resisted);
        }
    }

    /** Ni le tireur, ni sa monture, que le rayon traverse forcément. */
    private static boolean isHit(ServerPlayer user, LivingEntity entity, Vec3 start, Vec3 end) {
        if (!entity.isAlive() || entity.isSpectator() || entity.getRootVehicle() == user.getRootVehicle()) return false;
        AABB box = entity.getBoundingBox().inflate(BEAM_RADIUS);
        return box.contains(start) || box.clip(start, end).isPresent();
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
