package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.network.EcholocationPayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * À chaque impulsion, les créatures proches apparaissent en surbrillance pour le seul porteur de l'effet, comme les contours
 * du mode spectateur. L'effet vanilla Glowing (celui de la cloche) les montrerait à tous les joueurs.
 */
public class EcholocationEffect extends MobEffect {
    public EcholocationEffect() {
        this(0x5B6EA8);
    }

    protected EcholocationEffect(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % Math.max(1, ModConfig.get().echolocation_interval) == 0;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel level, @NonNull LivingEntity entity, int amplifier) {
        if (!(entity instanceof ServerPlayer player)) return true;
        // L'Écho du Warden émet déjà ses propres impulsions.
        if (this == ModEffects.ECHOLOCATION.value() && player.hasEffect(ModEffects.WARDEN_ECHO)) return true;

        ServerPlayNetworking.send(player, new EcholocationPayload(
                scan(level, player, amplifier).stream().map(Entity::getId).toList(),
                ModConfig.get().echolocation_reveal_duration));
        return true;
    }

    /** Distance à laquelle ce joueur entend les créatures. */
    protected double range(ServerPlayer player, int amplifier) {
        return ModConfig.get().echolocation_range + amplifier * ModConfig.get().echolocation_range_per_level;
    }

    public List<LivingEntity> scan(ServerLevel level, ServerPlayer player, int amplifier) {
        double range = range(player, amplifier);
        return level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(range),
                e -> e != player && e.isAlive() && !e.isSpectator() && !(e instanceof ArmorStand) && e.closerThan(player, range));
    }
}
