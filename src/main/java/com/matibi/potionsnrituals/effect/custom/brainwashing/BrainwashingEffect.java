package com.matibi.potionsnrituals.effect.custom.brainwashing;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.mixin.VillagerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.phys.AABB;

import java.util.List;

public class BrainwashingEffect extends MobEffect implements TerrainEffect {
    public BrainwashingEffect() {
        super(MobEffectCategory.HARMFUL, 0x9933FF);
    }

    /** Distance à laquelle un villageois peut se trouver de son poste de travail. */
    private static final int VILLAGE_RANGE = 48;

    /** Le villageois qui travaille à ce bloc oublie ses échanges et en propose d'autres, sans perdre son niveau. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().brainwashing_stone_reach + amplifier * ModConfig.get().brainwashing_stone_reach_per_level;
        for (Villager villager : workers(world, TerrainEffect.cube(block, radius))) {
            if (villager.getTradingPlayer() instanceof ServerPlayer customer) customer.closeContainer();
            VillagerData data = villager.getVillagerData();
            villager.setOffers(new MerchantOffers());
            for (int level = VillagerData.MIN_VILLAGER_LEVEL; level <= data.level(); level++) {
                villager.setVillagerData(data.withLevel(level));
                ((VillagerAccessor) villager).pnr$updateTrades(world);
            }
            world.sendParticles(ParticleTypes.WITCH, villager.getX(), villager.getEyeY() + 0.3, villager.getZ(), 25, 0.3, 0.3, 0.3, 0.1);
            world.playSound(null, villager.blockPosition(), SoundEvents.VILLAGER_AMBIENT, SoundSource.NEUTRAL, 1.0F, 0.6F);
        }
        world.playSound(null, block, SoundEvents.ILLUSIONER_CAST_SPELL, SoundSource.BLOCKS, 0.8F, 1.4F);
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return workers(world, List.of(block)).isEmpty();
    }

    private static List<Villager> workers(ServerLevel world, List<BlockPos> stations) {
        return world.getEntitiesOfClass(Villager.class, new AABB(stations.getFirst()).inflate(VILLAGE_RANGE), villager -> villager.isAlive()
                && villager.getBrain().getMemory(MemoryModuleType.JOB_SITE).filter(station -> station.dimension() == world.dimension() && stations.contains(station.pos())).isPresent());
    }
}
