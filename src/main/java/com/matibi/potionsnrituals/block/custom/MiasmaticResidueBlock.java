package com.matibi.potionsnrituals.block.custom;

import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Dépôt Miasmatique : résidu toxique laissé par l'alchimie. Il empoisonne qui s'en approche et stérilise le sol.
 * Il s'empile en couches, comme la neige. Le nuage libéré quand on le casse est géré par {@link com.matibi.potionsnrituals.miasma.MiasmaManager}.
 */
public class MiasmaticResidueBlock extends Block {

    public static final int MAX_LAYERS = 8;
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;

    /** Une forme par nombre de couches ; l'indice 0 est vide. */
    private static final VoxelShape[] SHAPES = Block.boxes(MAX_LAYERS, layers -> layers == 0 ? Shapes.empty() : Block.column(16.0D, 0.0D, height(layers)));
    private static final DustParticleOptions VAPOR = new DustParticleOptions(0x4A2A63, 1.2F);

    public MiasmaticResidueBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LAYERS, 1));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder) {
        builder.add(LAYERS);
    }

    /** Hauteur en pixels : l'épaisseur d'un tapis pour la première couche, puis 2 de plus à chaque couche. */
    public static int height(int layers) {
        return 2 * layers - 1;
    }

    /** Nombre de couches au-delà duquel un dépôt ne grossit plus. */
    public static int maxLayers() {
        return Math.clamp(ModConfig.get().miasma_deposit_max_layers, 1, MAX_LAYERS);
    }

    /** Un seau miasmatique vidé sur un dépôt l'épaissit au lieu d'en poser un à côté. */
    @Override
    protected boolean canBeReplaced(@NonNull BlockState state, @NonNull BlockPlaceContext context) {
        return context.getItemInHand().is(asItem())
                && state.getValue(LAYERS) < maxLayers()
                && (!context.replacingClickedOnBlock() || context.getClickedFace() == Direction.UP);
    }

    @Override
    public BlockState getStateForPlacement(@NonNull BlockPlaceContext context) {
        BlockState current = context.getLevel().getBlockState(context.getClickedPos());
        return current.is(this)
                ? current.setValue(LAYERS, Math.min(MAX_LAYERS, current.getValue(LAYERS) + 1))
                : defaultBlockState();
    }

    /** Pose un dépôt, ou épaissit d'une couche celui qui s'y trouve déjà. */
    public static void addLayer(ServerLevel level, BlockPos pos) {
        BlockState old = level.getBlockState(pos);
        BlockState deposit = ModBlocks.MIASMATIC_RESIDUE.defaultBlockState();
        if (old.is(ModBlocks.MIASMATIC_RESIDUE))
            deposit = old.setValue(LAYERS, Math.min(MAX_LAYERS, old.getValue(LAYERS) + 1));
        level.setBlockAndUpdate(pos, Block.pushEntitiesUp(old, deposit, level, pos));
    }

    @Override
    protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return SHAPES[state.getValue(LAYERS)];
    }

    /** Comme la neige, on s'enfonce d'une couche : la première ne gêne pas la marche. */
    @Override
    protected @NonNull VoxelShape getCollisionShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return SHAPES[state.getValue(LAYERS) - 1];
    }

    @Override
    protected boolean isPathfindable(@NonNull BlockState state, @NonNull PathComputationType type) {
        return type == PathComputationType.LAND && state.getValue(LAYERS) < 5;
    }

    @Override
    protected boolean canSurvive(@NonNull BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return level.getBlockState(below).isFaceSturdy(level, below, Direction.UP);
    }

    @Override
    protected @NonNull BlockState updateShape(@NonNull BlockState state, @NonNull LevelReader level, @NonNull ScheduledTickAccess ticks, @NonNull BlockPos pos, @NonNull Direction directionToNeighbour, @NonNull BlockPos neighbourPos, @NonNull BlockState neighbourState, @NonNull RandomSource random) {
        if (directionToNeighbour == Direction.DOWN && !canSurvive(state, level, pos))
            return Blocks.AIR.defaultBlockState();
        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    /** Seule façon sûre de s'en débarrasser : l'emporter dans des seaux, un par couche. */
    @Override
    protected @NonNull InteractionResult useItemOn(@NonNull ItemStack stack, @NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hitResult) {
        if (!stack.is(Items.BUCKET))
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);

        if (!level.isClientSide()) {
            int layers = state.getValue(LAYERS);
            if (layers > 1)
                level.setBlockAndUpdate(pos, state.setValue(LAYERS, layers - 1));
            else
                level.removeBlock(pos, false);
            level.playSound(null, pos, SoundEvents.BUCKET_FILL_POWDER_SNOW, SoundSource.BLOCKS, 1.0F, 0.7F);
            player.setItemInHand(hand, ItemUtils.createFilledResult(stack, player, new ItemStack(ModItems.MIASMATIC_BUCKET)));
        }
        return InteractionResult.SUCCESS;
    }

    // ── Flétrissement ─────────────────────────────────────────────────────────────────────

    @Override
    protected void onPlace(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!state.is(oldState.getBlock()))
            level.scheduleTick(pos, this, Math.max(1, ModConfig.get().miasma_wither_delay));
    }

    @Override
    protected void tick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        wither(level, pos, random);
        level.scheduleTick(pos, this, Math.max(1, ModConfig.get().miasma_wither_interval));
    }

    /** Abîme une fleur ou un bloc d'herbe au hasard autour du dépôt. Une petite fleur peut y survivre en rose du Wither. */
    private static void wither(ServerLevel level, BlockPos center, RandomSource random) {
        int radius = Math.max(0, ModConfig.get().miasma_wither_radius);
        List<BlockPos> victims = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -1, -radius), center.offset(radius, 1, radius))) {
            BlockState state = level.getBlockState(pos);
            if (state.is(BlockTags.FLOWERS) && !state.is(Blocks.WITHER_ROSE) || state.is(Blocks.GRASS_BLOCK))
                victims.add(pos.immutable());
        }
        if (victims.isEmpty()) return;

        BlockPos victim = victims.get(random.nextInt(victims.size()));
        BlockState state = level.getBlockState(victim);
        BlockState rose = Blocks.WITHER_ROSE.defaultBlockState();
        if (state.is(Blocks.GRASS_BLOCK))
            level.setBlockAndUpdate(victim, Blocks.COARSE_DIRT.defaultBlockState());
        else if (state.is(BlockTags.SMALL_FLOWERS) && rose.canSurvive(level, victim)
                && random.nextFloat() < ModConfig.get().miasma_wither_rose_chance)
            level.setBlockAndUpdate(victim, rose);
        else
            level.destroyBlock(victim, false);
        level.sendParticles(ParticleTypes.SMOKE, victim.getX() + 0.5, victim.getY() + 1.0, victim.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.0);
    }

    @Override
    public void animateTick(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        double x = pos.getX() + random.nextDouble();
        double y = pos.getY() + height(state.getValue(LAYERS)) / 16.0;
        double z = pos.getZ() + random.nextDouble();
        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.SMOKE, x, y + 0.05, z, 0.0, 0.01, 0.0);
        if (random.nextInt(2) == 0)
            level.addParticle(VAPOR, x, y + 0.1 + random.nextDouble() * 0.3, z, 0.0, 0.02, 0.0);
    }
}
