package com.matibi.potionsnrituals.block.custom.pedestal;

import net.minecraft.util.Prediction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import com.matibi.potionsnrituals.entity.RitualControllerEntity;
import com.matibi.potionsnrituals.ritual.RitualTriggerManager;
import com.matibi.potionsnrituals.ritual.datagen.Ritual;
import com.matibi.potionsnrituals.block.ModBlocks;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class PedestalBlock extends Block implements EntityBlock {
    public static final BooleanProperty LIT = BooleanProperty.create("lit");
    public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 13, 16);
    /** Le rouge du tissu tant qu'il n'est pas teint. */
    public static final int CLOTH_COLOR = 0xFFD01010;

    public PedestalBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return SHAPE;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new PedestalBlockEntity(pos, state);
    }

    @Override
    protected @NonNull InteractionResult useItemOn(@NonNull ItemStack stack, @NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull InteractionHand hand, @NonNull BlockHitResult hitResult) {
        if (stack.isEmpty())
            return InteractionResult.TRY_WITH_EMPTY_HAND;

        if (stack.getItem() == Items.FLINT_AND_STEEL)
            return this.ignite(state, level, pos, player, hand, stack);

        if (player.isShiftKeyDown() && stack.getItem() instanceof BlockItem)
            return InteractionResult.PASS;

        // L'objet en main garde son usage (lever un bouclier, boire) ; un bloc, lui, serait posé sur le piédestal.
        if (RitualControllerEntity.isInUse(level, pos))
            return stack.getItem() instanceof BlockItem ? InteractionResult.CONSUME : InteractionResult.PASS;

        if (level.getBlockEntity(pos) instanceof PedestalBlockEntity blockEntity) {

            if (!level.isClientSide()) {
                ItemStack previousStack = blockEntity.getItem().copy();
                ItemStack pedestalStack = stack.copyWithCount(1);
                blockEntity.setItem(pedestalStack);

                if (!player.isCreative())
                    stack.shrink(1);

                if (!previousStack.isEmpty())
                    player.getInventory().placeItemBackInInventory(previousStack, Prediction.SERVER_ONLY);

                return InteractionResult.SUCCESS;
            }

            return InteractionResult.SUCCESS;
        }
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected @NonNull InteractionResult useWithoutItem(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull Player player, @NonNull BlockHitResult hitResult) {
        if (RitualControllerEntity.isInUse(level, pos))
            return InteractionResult.PASS;

        if (level.getBlockEntity(pos) instanceof PedestalBlockEntity blockEntity) {
            if (state.getValue(LIT)) {
                level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
                return InteractionResult.SUCCESS;
            }

            ItemStack previousStack = blockEntity.getItem().copy();
            if (!previousStack.isEmpty()) {
                if (!level.isClientSide()) {
                    player.getInventory().placeItemBackInInventory(previousStack, Prediction.SERVER_ONLY);
                    blockEntity.clearItem();
                }
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    /** La couche 0 du modèle, sans teinte, est la pierre ; la couche 1 est le tissu. */
    public static void registerTint() {
        BlockColorRegistry.register((_, level, pos, tintValues) -> {
            DyedItemColor color = level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal ? pedestal.getColor() : null;
            tintValues.add(0xFFFFFFFF);
            tintValues.add(color == null ? CLOTH_COLOR : 0xFF000000 | color.rgb());
        }, ModBlocks.PEDESTAL);
    }

    @Override
    protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, boolean includeData) {
        ItemStack stack = super.getCloneItemStack(level, pos, state, includeData);
        if (level.getBlockEntity(pos) instanceof PedestalBlockEntity pedestal && pedestal.getColor() != null)
            stack.set(DataComponents.DYED_COLOR, pedestal.getColor());
        return stack;
    }

    private InteractionResult ignite(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack stack) {
        if (!state.getValue(LIT)) {
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.getRandom().nextFloat() * 0.4F + 0.8F);

                if (!player.isCreative())
                    stack.hurtAndBreak(1, player, hand);

                RitualTriggerManager.tryTriggerRitual(level, pos, Ritual.Catalysts.IGNITE);
            }

            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public void animateTick(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!state.getValue(LIT))
            return;

        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.95D;
        double z = pos.getZ() + 0.5D;

        level.addParticle(ParticleTypes.SMALL_FLAME, x, y, z, 0.0D, 0.02D, 0.0D);

        if (random.nextInt(3) == 0)
            level.addParticle(ParticleTypes.SMOKE, x, y, z, 0.0D, 0.02D, 0.0D);
    }

    @Override
    protected void randomTick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (level.isDarkOutside()) RitualTriggerManager.tryTriggerRitual(level, pos, Ritual.Catalysts.MOONLIGHT);
        super.randomTick(state, level, pos, random);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    private void drop(@NonNull Level level, @NonNull BlockPos pos, @Nullable BlockEntity blockEntity) {
        if (!level.isClientSide() && blockEntity instanceof PedestalBlockEntity pedestalBlockEntity) {
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), pedestalBlockEntity.getItem());
            pedestalBlockEntity.clearItem();
        }
    }

    @Override
    protected void spawnAfterBreak(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull ItemStack tool, boolean dropExperience, @Nullable Entity breaker) {
        drop(level, pos, level.getBlockEntity(pos));
        super.spawnAfterBreak(state, level, pos, tool, dropExperience, breaker);
    }

    @Override
    public void playerDestroy(@NonNull ServerLevel level, @NonNull ServerPlayer player, @NonNull BlockPos pos, @NonNull BlockState state, @Nullable BlockEntity blockEntity, @NonNull ItemStack tool) {
        drop(level, pos, blockEntity);
        super.playerDestroy(level, player, pos, state, blockEntity, tool);
    }
}
