package com.matibi.potionsnrituals.item.custom.alchemicalStone;

import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.block.DispenserBlock;
import org.jspecify.annotations.NonNull;

import java.util.List;

/**
 * Un distributeur utilise la pierre alchimique sur le bloc devant lui. Sans bloc qui convienne, il la garde ;
 * une pierre vide est jetée comme n'importe quel objet (voir data/potions-n-rituals/dispense_behavior/alchemical_stone.json).
 */
public final class UseStoneDispenseBehavior implements DispenseBehavior {

    public static final ResourceKey<List<DispenseBehavior>> KEY =
            ResourceKey.create(Registries.DISPENSE_BEHAVIOR, ModUtils.id("alchemical_stone"));

    private static final UseStoneDispenseBehavior INSTANCE = new UseStoneDispenseBehavior();
    private static final MapCodec<UseStoneDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

    private UseStoneDispenseBehavior() {}

    public static void register() {
        Registry.register(BuiltInRegistries.DISPENSE_BEHAVIOR_TYPE, ModUtils.id("use_alchemical_stone"), MAP_CODEC);
    }

    @Override
    public @NonNull DispenseResult execute(@NonNull BlockSource source, @NonNull ItemStack stone) {
        PotionContents contents = stone.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        if (!contents.hasEffects()) return DispenseResult.failure();
        if (Bans.isBanned(stone)) return DispenseResult.stoppingFailure();

        ServerLevel level = source.level();
        Direction facing = source.state().getValue(DispenserBlock.FACING);
        BlockPos target = source.pos().relative(facing);
        if (level.getBlockState(target).isAir()) return DispenseResult.stoppingFailure();

        boolean applied = false;
        for (MobEffectInstance effect : contents.getAllEffects()) {
            TerrainEffect terrain = TerrainEffect.of(effect.getEffect());
            if (terrain == null || terrain.needsPlayer() || terrain.refuses(level, null, target, effect.getAmplifier())) continue;
            terrain.useOnBlock(level, null, target, facing.getOpposite(), effect.getDuration(), effect.getAmplifier());
            applied = true;
        }
        if (!applied) return DispenseResult.stoppingFailure();
        stone.shrink(1);
        return DispenseResult.success(stone);
    }

    @Override
    public @NonNull MapCodec<UseStoneDispenseBehavior> codec() {
        return MAP_CODEC;
    }
}
