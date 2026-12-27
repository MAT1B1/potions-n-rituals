package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.util.TickManager;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.matibi.potionsnrituals.world.data.RecallAnchor;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class RecallEffect extends MobEffect {
    public RecallEffect() {
        super(MobEffectCategory.NEUTRAL, 0x3FB8AF);
    }

    /** Appelé seulement à la première prise : reboire la potion prolonge l'effet sans déplacer l'ancre. */
    @Override
    public void onEffectAdded(@NonNull LivingEntity entity, int amplifier) {
        super.onEffectAdded(entity, amplifier);
        if (!entity.level().isClientSide())
            entity.setAttached(ModAttachments.RECALL_ANCHOR, RecallAnchor.of(entity));
    }

    /** Le retour n'a lieu que si l'effet arrive à son terme : le lait, la purification ou la mort l'annulent. */
    @Override
    public void onEffectRemoved(@NonNull MobEffectInstance instance, @NonNull LivingEntity entity) {
        if (entity.level().isClientSide()) return;

        RecallAnchor anchor = entity.removeAttached(ModAttachments.RECALL_ANCHOR);
        if (anchor == null || instance.getDuration() != 0) return;

        // Un tick plus tard : téléporter pendant que les effets sont parcourus perturberait la boucle.
        TickManager.runLater(1, _ -> recall(entity, anchor));
    }

    private static void recall(LivingEntity entity, RecallAnchor anchor) {
        if (entity.isRemoved() || entity.isDeadOrDying() || !(entity.level() instanceof ServerLevel from)) return;
        ServerLevel to = from.getServer().getLevel(anchor.dimension());
        if (to == null) return;

        Vec3 start = entity.position();
        Vec3 pos = anchor.position();
        to.getChunkAt(net.minecraft.core.BlockPos.containing(pos));
        // Des blocs ont pu être posés sur l'ancre entre-temps.
        if (!to.noCollision(entity.getDimensions(entity.getPose()).makeBoundingBox(pos)))
            pos = new Vec3(pos.x, ModUtils.safeY(to, pos.x, pos.y, pos.z), pos.z);

        entity.stopRiding();
        from.gameEvent(GameEvent.TELEPORT, start, GameEvent.Context.of(entity));
        effects(from, entity, start);

        Entity arrived = entity.teleport(new TeleportTransition(
                to, pos, Vec3.ZERO, anchor.yRot(), anchor.xRot(), TeleportTransition.DO_NOTHING));
        if (!(arrived instanceof LivingEntity living)) return;

        living.resetFallDistance();
        living.setHealth(Math.min(anchor.health(), living.getMaxHealth()));
        effects(to, living, pos);
    }

    private static void effects(ServerLevel level, LivingEntity entity, Vec3 pos) {
        level.playSound(null, pos.x, pos.y, pos.z, SoundEvents.CHORUS_FRUIT_TELEPORT, entity.getSoundSource(), 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, pos.x, pos.y + entity.getBbHeight() / 2, pos.z, 40, 0.3, 0.5, 0.3, 0.05);
    }
}
