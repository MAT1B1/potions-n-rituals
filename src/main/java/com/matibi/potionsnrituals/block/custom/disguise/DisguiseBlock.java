package com.matibi.potionsnrituals.block.custom.disguise;

import com.matibi.potionsnrituals.block.custom.spectral.SpectralBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Bloc qui garde l'apparence d'un autre : passage secret (Marche spectrale), sol glissant (Maladresse), réserve d'XP (Vie d'XP), minerai chargé.
 * Le bloc d'origine est dans son contenu ; casser, copier ou miner le déguisement revient à le faire sur l'original.
 */
public class DisguiseBlock extends Block implements EntityBlock {

    /** L'original arrêtait-il la lumière ? Sinon, une vitre déguisée ferait de l'ombre. */
    public static final BooleanProperty OPAQUE = BooleanProperty.create("opaque");
    public static final IntegerProperty LIGHT = IntegerProperty.create("light", 0, 15);

    /** Ni mise à jour des voisins ni forme recalculée : ce qui est posé contre le bloc ne remarque rien. */
    private static final int SILENT = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final int RETRY_TICKS = 10;
    private static final DustParticleOptions XP_GLOW = new DustParticleOptions(0x80FF20, 0.7F);

    public DisguiseBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(OPAQUE, true).setValue(LIGHT, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder) {
        builder.add(OPAQUE, LIGHT);
    }

    /** Vrai pour un bloc plein sans contenu, sur lequel ne pousse aucune plante : elle ne reconnaîtrait plus son sol. */
    public static boolean canDisguise(ServerLevel level, BlockPos pos) {
        Block above = level.getBlockState(pos.above()).getBlock();
        boolean plant = above instanceof VegetationBlock || above instanceof SugarCaneBlock
                || above instanceof CactusBlock || above instanceof BambooStalkBlock;
        return !plant && SpectralBlock.canFade(level, pos) && level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    /** Remplace le bloc par ce déguisement. {@code ticks} : le temps avant son retour, ou 0 pour toujours. */
    public void disguise(ServerLevel level, BlockPos pos, int ticks) {
        BlockState original = level.getBlockState(pos);
        level.setBlock(pos, defaultBlockState().setValue(OPAQUE, original.canOcclude())
                .setValue(LIGHT, original.getLightEmission()), SILENT);
        if (level.getBlockEntity(pos) instanceof DisguiseBlockEntity disguise) disguise.setOriginal(original);
        if (ticks > 0) level.scheduleTick(pos, this, ticks);
    }

    /** Rend le bloc d'origine dès que personne ne s'y tient : personne ne finit emmuré. */
    @Override
    protected void tick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!hasCollision && !level.getEntities((Entity) null, new AABB(pos), entity -> entity instanceof LivingEntity && !entity.isSpectator()).isEmpty()) {
            level.scheduleTick(pos, this, RETRY_TICKS);
            return;
        }
        level.setBlock(pos, original(level, pos), SILENT);
    }

    /** Retire au plus {@code max} points de la réserve ; une fois vide, le bloc d'origine revient. */
    public static int drainXp(ServerLevel level, BlockPos pos, DisguiseBlockEntity disguise, int max) {
        int taken = disguise.takeXp(max);
        if (disguise.xp() == 0) level.setBlock(pos, disguise.original(), SILENT);
        return taken;
    }

    /** Le bloc caché ici, ou de l'air si son contenu a disparu. */
    public static BlockState original(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DisguiseBlockEntity disguise ? disguise.original() : Blocks.AIR.defaultBlockState();
    }

    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new DisguiseBlockEntity(pos, state);
    }

    // ── Casser le déguisement, c'est casser l'original ────────────────────────

    @Override
    protected float getDestroyProgress(@NonNull BlockState state, @NonNull Player player, @NonNull BlockGetter level, @NonNull BlockPos pos) {
        BlockState original = original(level, pos);
        return original.isAir() ? super.getDestroyProgress(state, player, level, pos) : original.getDestroyProgress(player, level, pos);
    }

    /** Le jeu prend l'état rendu ici pour l'outil, le butin, l'XP et les éclats. */
    @Override
    public @NonNull BlockState playerWillDestroy(@NonNull Level level, @NonNull BlockPos pos, @NonNull BlockState state, @NonNull Player player) {
        if (!(level.getBlockEntity(pos) instanceof DisguiseBlockEntity disguise) || disguise.original().isAir())
            return super.playerWillDestroy(level, pos, state, player);
        if (player instanceof ServerPlayer owner) disguise.giveXp(owner);
        BlockState original = disguise.original();
        return original.getBlock().playerWillDestroy(level, pos, original, player);
    }

    /** {@code state} est l'original : c'est lui qui sait ce qu'il devient une fois cassé. */
    @Override
    public void playerDestroy(@NonNull ServerLevel level, @NonNull ServerPlayer player, @NonNull BlockPos pos, @NonNull BlockState state,
                              @Nullable BlockEntity blockEntity, @NonNull ItemStack tool) {
        if (state.is(this)) super.playerDestroy(level, player, pos, state, blockEntity, tool);
        else state.getBlock().playerDestroy(level, player, pos, state, blockEntity, tool);
    }

    /** Explosions et commandes : un joueur, lui, passe par {@link #playerWillDestroy}. */
    @Override
    protected @NonNull List<ItemStack> getDrops(@NonNull BlockState state, LootParams.@NonNull Builder params) {
        return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof DisguiseBlockEntity disguise
                ? disguise.original().getDrops(params) : List.of();
    }

    @Override
    protected @NonNull ItemStack getCloneItemStack(@NonNull LevelReader level, @NonNull BlockPos pos, @NonNull BlockState state, boolean includeData) {
        return original(level, pos).getCloneItemStack(level, pos, includeData);
    }

    // ── Lumière et formes de l'original ───────────────────────────────────────

    /** Ce qui est accroché au bloc y reste, même si on le traverse. */
    @Override
    protected @NonNull VoxelShape getBlockSupportShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos) {
        return Shapes.block();
    }

    @Override
    protected @NonNull VoxelShape getOcclusionShape(@NonNull BlockState state) {
        return state.getValue(OPAQUE) ? Shapes.block() : Shapes.empty();
    }

    @Override
    protected int getLightDampening(@NonNull BlockState state) {
        return state.getValue(OPAQUE) ? 15 : 0;
    }

    @Override
    protected boolean propagatesSkylightDown(@NonNull BlockState state) {
        return !state.getValue(OPAQUE);
    }

    @Override
    protected float getShadeBrightness(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos) {
        return state.getValue(OPAQUE) ? 0.2F : 1.0F;
    }

    /** Un liquide ou un seau vidé ici effacerait le bloc gardé. */
    @Override
    protected boolean canBeReplaced(@NonNull BlockState state, @NonNull Fluid fluid) {
        return false;
    }

    /** Une réserve d'XP se devine à quelques éclats verts ; un passage secret, lui, ne se trahit pas. */
    @Override
    public void animateTick(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (random.nextInt(4) == 0 && level.getBlockEntity(pos) instanceof DisguiseBlockEntity disguise && disguise.xp() > 0)
            level.addParticle(XP_GLOW, pos.getX() - 0.1 + random.nextDouble() * 1.2, pos.getY() + 1.05, pos.getZ() - 0.1 + random.nextDouble() * 1.2, 0.0, 0.03, 0.0);
    }
}
