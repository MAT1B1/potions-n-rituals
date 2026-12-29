package com.matibi.potionsnrituals.block.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

/** Stalagmite d'une pierre d'Épines : elle blesse et ralentit qui la touche, puis tombe en poussière. */
public class StalagmiteBlock extends Block {

    public static final BooleanProperty TIP = BooleanProperty.create("tip");
    public static final BooleanProperty STRONG = BooleanProperty.create("strong");

    private static final VoxelShape TIP_SHAPE = Block.column(6.0D, 0.0D, 11.0D);
    private static final VoxelShape BASE_SHAPE = Block.column(8.0D, 0.0D, 16.0D);
    private static final Vec3 SLOWDOWN = new Vec3(0.8D, 0.75D, 0.8D);

    public StalagmiteBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(TIP, true).setValue(STRONG, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder) {
        builder.add(TIP, STRONG);
    }

    @Override
    protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return state.getValue(TIP) ? TIP_SHAPE : BASE_SHAPE;
    }

    @Override
    protected void entityInside(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Entity entity, @NonNull InsideBlockEffectApplier effectApplier, boolean isPrecise) {
        if (!(entity instanceof LivingEntity)) return;
        entity.makeStuckInBlock(state, SLOWDOWN);
        if (level instanceof ServerLevel serverLevel) {
            ModConfig cfg = ModConfig.get();
            entity.hurtServer(serverLevel, level.damageSources().stalagmite(),
                    cfg.thorns_stone_damage + (state.getValue(STRONG) ? cfg.thorns_stone_damage_per_level : 0));
        }
    }

    /** Un tick programmé est sauvegardé avec le monde : la stalagmite disparaît même après un redémarrage. */
    @Override
    protected void onPlace(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        level.scheduleTick(pos, this, Math.max(1, ModConfig.get().thorns_stone_duration));
    }

    @Override
    protected void tick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        level.removeBlock(pos, false);
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state),
                pos.getX() + 0.5, pos.getY() + 0.4, pos.getZ() + 0.5, 12, 0.15, 0.3, 0.15, 0.0);
    }
}
