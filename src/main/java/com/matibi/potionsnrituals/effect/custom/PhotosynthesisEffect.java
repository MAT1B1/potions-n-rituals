package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.FrostedIceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class PhotosynthesisEffect extends MobEffect implements TerrainEffect {
    /** Largement assez pour la culture la plus lente ; évite seulement une boucle sans fin. */
    private static final int MAX_RIPENING_STEPS = 32;

    public PhotosynthesisEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x55FF55);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        int interval = (20 * 10) >> amplifier;
        if (interval == 0) interval = 1;
        return duration % interval == 0;
    }

    @Override
    public boolean applyEffectTick(@NonNull ServerLevel world, @NonNull LivingEntity entity, int amplifier) {
        if (!(entity instanceof Player player)
                || !world.dimension().equals(Level.OVERWORLD)
                || !world.canSeeSky(player.blockPosition())
                || world.getSkyDarken() > 4)
            return super.applyEffectTick(world, entity, amplifier);

        var hunger = player.getFoodData();
        hunger.eat(ModConfig.get().photosynthesis_food,
                ModConfig.get().photosynthesis_base_saturation + ModConfig.get().photosynthesis_saturation_per_level * amplifier);

        double x = player.getX();
        double y = player.getY(0.5);
        double z = player.getZ();

        world.sendParticles(
                ParticleTypes.HAPPY_VILLAGER,
                x, y, z,
                6 + amplifier * 2,
                0.4, 0.6, 0.4,
                0.01
        );

        return super.applyEffectTick(world, entity, amplifier);
    }

    /** Fait mûrir la culture touchée, ou pousser toute autre plante. La terre labourée compte pour la culture qu'elle porte. */
    @Override
    public void useOnBlock(ServerLevel world, BlockPos block, int duration, int amplifier) {
        BlockPos plant = plant(world, block);
        int radius = ModConfig.get().photosynthesis_stone_reach + amplifier * ModConfig.get().photosynthesis_stone_reach_per_level;
        for (BlockPos pos : TerrainEffect.cube(plant, radius)) {
            if (isUnripeCrop(world, pos)) ripen(world, pos);
            else if (pos.equals(plant) || !spreads(world.getBlockState(pos))) growOne(world, pos, amplifier);
        }
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !canGrow(world, plant(world, block));
    }

    private static BlockPos plant(ServerLevel world, BlockPos block) {
        return canGrow(world, block) || !canGrow(world, block.above()) ? block : block.above();
    }

    /** L'herbe et la mousse répandent d'autres plantes : seulement si on les touche elles-mêmes. */
    private static boolean spreads(BlockState state) {
        return state.getBlock() instanceof BonemealableBlock plant && plant.getType() == BonemealableBlock.Type.NEIGHBOR_SPREADER;
    }

    private static boolean isUnripeCrop(ServerLevel world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        boolean crop = state.is(BlockTags.CROPS) || state.is(Blocks.NETHER_WART) || state.is(Blocks.COCOA) || state.is(Blocks.SWEET_BERRY_BUSH);
        return crop && canGrow(world, pos);
    }

    private static boolean canGrow(ServerLevel world, BlockPos pos) {
        if (!world.canSeeSky(pos.above())) return false;
        BlockState state = world.getBlockState(pos);
        if (state.getBlock() instanceof BonemealableBlock plant)
            return plant.isValidBonemealTarget(world, pos, state, BonemealSource.INTERACTION);
        IntegerProperty age = age(state);
        return age != null && state.getValue(age) < max(age);
    }

    /** Une culture passe par ses propres étapes : certaines changent de bloc ou en occupent deux en mûrissant. */
    private static void ripen(ServerLevel world, BlockPos pos) {
        for (int step = 0; step < MAX_RIPENING_STEPS && isUnripeCrop(world, pos); step++) {
            BlockState state = world.getBlockState(pos);
            if (state.getBlock() instanceof BonemealableBlock plant)
                plant.performBonemeal(world, world.getRandom(), pos, state, BonemealSource.INTERACTION);
            else {
                IntegerProperty age = age(state);
                if (age != null) world.setBlock(pos, state.setValue(age, max(age)), 2);
            }
        }
        world.levelEvent(2005, pos, 0);
    }

    /** Pousse, herbe, canne à sucre.... */
    private static void growOne(ServerLevel world, BlockPos pos, int amplifier) {
        if (isUnripeCrop(world, pos) || !canGrow(world, pos)) return;

        BlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BonemealableBlock)) {
            IntegerProperty age = age(state);
            if (age != null) world.setBlock(pos, state.setValue(age, max(age)), 2);
        } else {
            int tries = ModConfig.get().growth_max_tries + amplifier * ModConfig.get().growth_max_tries_per_level;
            for (int i = 0; i < tries; i++) {
                state = world.getBlockState(pos);
                if (!(state.getBlock() instanceof BonemealableBlock plant)
                        || !plant.isValidBonemealTarget(world, pos, state, BonemealSource.INTERACTION)) break;
                if (plant.isBonemealSuccess(world, world.getRandom(), pos, state, BonemealSource.INTERACTION))
                    plant.performBonemeal(world, world.getRandom(), pos, state, BonemealSource.INTERACTION);
            }
        }
        world.levelEvent(2005, pos, 0);
    }

    private static @Nullable IntegerProperty age(BlockState state) {
        // Ces blocs ont une propriété « age » qui n'est pas une croissance (feu, fleur de chorus tuée, glace givrée).
        if (state.getBlock() instanceof BaseFireBlock || state.getBlock() instanceof ChorusFlowerBlock
                || state.getBlock() instanceof FrostedIceBlock) return null;
        return state.getProperties().stream()
                .filter(property -> property instanceof IntegerProperty && property.getName().equals("age"))
                .map(property -> (IntegerProperty) property)
                .findFirst().orElse(null);
    }

    private static int max(IntegerProperty age) {
        return age.getPossibleValues().stream().mapToInt(value -> value).max().orElse(0);
    }
}
