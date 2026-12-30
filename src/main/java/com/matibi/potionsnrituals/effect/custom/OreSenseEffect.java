package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.OreScan;
import com.matibi.potionsnrituals.network.OreSensePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class OreSenseEffect extends MobEffect {

    public OreSenseEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF0C838);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return duration % Math.max(1, ModConfig.get().ore_scan_interval) == 0;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        if (!(entity instanceof ServerPlayer player)) return true;

        int range = ModConfig.get().ore_scan_range + amplifier * ModConfig.get().ore_scan_range_per_level;

        OreScan.Result scan = OreScan.closest(world, player.blockPosition(), player.getEyePosition(), player.getLookAngle(), range);
        OreScan.Found inView = scan.inView(), offView = scan.offView();

        ServerPlayNetworking.send(player, new OreSensePayload(
                intensity(inView, range),  block(inView),
                intensity(offView, range), block(offView), offView == null ? 0.0f : computeAngle(player, offView.pos())
        ));
        return true;
    }

    /** De 1 au contact à 0 en limite de portée, ou sans minerai. */
    private static float intensity(OreScan.@Nullable Found ore, int range) {
        if (ore == null) return 0.0f;
        return range <= 1 ? 1.0f : (float) Math.clamp(1.0 - (Math.sqrt(ore.distSq()) - 1.0) / (range - 1.0), 0.0, 1.0);
    }

    private static Block block(OreScan.@Nullable Found ore) {
        return ore == null ? Blocks.AIR : ore.block();
    }

    private static float computeAngle(ServerPlayer player, BlockPos pos) {
        Vec3 toOre = Vec3.atCenterOf(pos).subtract(player.getEyePosition());
        double oreYaw    = Math.atan2(-toOre.x, toOre.z);
        double playerYaw = Math.toRadians(player.getYRot());
        float angle = (float)(oreYaw - playerYaw);
        while (angle >  Math.PI) angle -= (float) (2 * Math.PI);
        while (angle < -Math.PI) angle += (float) (2 * Math.PI);
        return angle;
    }


    @Override
    public void onEffectRemoved(@NonNull MobEffectInstance effectInstance, @NonNull LivingEntity entity) {
        if (!(entity instanceof ServerPlayer player)) return;
        ServerPlayNetworking.send(player, OreSensePayload.NOTHING);
    }

    @Override
    public void onMobRemoved(@NonNull ServerLevel level, @NonNull LivingEntity mob, int amplifier, Entity.@NonNull RemovalReason reason) {
        if (!(mob instanceof ServerPlayer player)) return;
        ServerPlayNetworking.send(player, OreSensePayload.NOTHING);

        super.onMobRemoved(level, mob, amplifier, reason);
    }
}