package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.ModEffects;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.ModUtils;
import com.matibi.potionsnrituals.util.TickManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

import java.util.EnumMap;
import java.util.Map;

public class ZombieContagionEffect extends MobEffect implements TerrainEffect {
    public ZombieContagionEffect() {
        super(MobEffectCategory.HARMFUL, 0x3A6E3A);
    }

    @Override
    public void onEffectRemoved(@NonNull MobEffectInstance effectInstance, LivingEntity entity) {
        if (entity.level().isClientSide()) return;
        if (!(entity instanceof ServerPlayer player)) return;
        if (effectInstance.getDuration() != 0) return;
        TickManager.runLater(1, _ -> turn(player));
    }

    private static void turn(ServerPlayer player) {
        if (!player.isAlive() || player.hasEffect(ModEffects.ZOMBIE_CONTAGION)) return;

        ServerLevel world = player.level();
        if (player.getAbilities().invulnerable || player.isInvulnerableTo(world, world.damageSources().magic())) return;

        Zombie zombie = EntityTypes.ZOMBIE.create(world, EntitySpawnReason.EVENT);
        if (zombie == null) return;

        // L'équipement est retiré avant la mort, sinon il tomberait au sol. Un Totem reste en main pour pouvoir servir.
        Map<EquipmentSlot, ItemStack> equipment = new EnumMap<>(EquipmentSlot.class);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || stack.has(DataComponents.DEATH_PROTECTION)) continue;
            equipment.put(slot, stack);
            player.setItemSlot(slot, ItemStack.EMPTY);
        }

        ModUtils.kill(world, player, world.damageSources().magic());
        if (player.isAlive()) {
            equipment.forEach(player::setItemSlot);
            return;
        }

        equipment.forEach((slot, stack) -> {
            zombie.setItemSlot(slot, stack);
            zombie.setDropChance(slot, 1.0F);
        });
        zombie.setPersistenceRequired();
        zombie.absSnapTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), player.getXRot());
        world.addFreshEntity(zombie);

        world.sendParticles(ParticleTypes.SMOKE,
                player.getX(), player.getY() + 1.0, player.getZ(),
                20, 0.5, 0.5, 0.5, 0.05);

        world.playSound(null, player.blockPosition(),
                SoundEvents.ZOMBIE_AMBIENT,
                SoundSource.HOSTILE, 1.0f, 1.0f);
    }

    /** Un mort sort de terre au-dessus du bloc. Dans le sable, c'est un momifié. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        int radius = ModConfig.get().zombie_contagion_stone_reach + amplifier * ModConfig.get().zombie_contagion_stone_reach_per_level;
        for (BlockPos grave : TerrainEffect.cube(block, radius)) {
            if (!isGrave(world, grave)) continue;
            BlockState soil = world.getBlockState(grave);
            EntityType<? extends Zombie> dead = soil.is(BlockTags.SAND) ? EntityTypes.HUSK : EntityTypes.ZOMBIE;
            dead.spawn(world, grave.above(), EntitySpawnReason.TRIGGERED);
            world.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, soil), grave.getX() + 0.5, grave.getY() + 1.1, grave.getZ() + 0.5, 40, 0.3, 0.2, 0.3, 0.1);
        }
        world.playSound(null, block, SoundEvents.ZOMBIE_AMBIENT, SoundSource.HOSTILE, 1.0F, 0.6F);
        world.playSound(null, block, SoundEvents.BRUSH_GRAVEL, SoundSource.BLOCKS, 1.5F, 0.6F);
    }

    /** En paisible, les morts disparaîtraient aussitôt : la pierre est gardée. */
    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return world.getDifficulty() == Difficulty.PEACEFUL || !isGrave(world, block);
    }

    private static boolean isGrave(ServerLevel world, BlockPos pos) {
        BlockState soil = world.getBlockState(pos);
        return (soil.is(BlockTags.SUBSTRATE_OVERWORLD) || soil.is(BlockTags.SAND)) && isFree(world, pos.above()) && isFree(world, pos.above(2));
    }

    private static boolean isFree(ServerLevel world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        return state.getCollisionShape(world, pos).isEmpty() && state.getFluidState().isEmpty();
    }
}
