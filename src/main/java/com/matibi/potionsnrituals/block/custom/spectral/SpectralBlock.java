package com.matibi.potionsnrituals.block.custom.spectral;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.horcrux.HorcruxManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.piston.PistonBaseBlock;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;

/**
 * Bloc rendu traversable par une pierre de Marche spectrale. Il garde le bloc d'origine et le rend au bout d'un moment ;
 * son tick programmé et son contenu sont sauvegardés avec le monde, le mur revient donc même après un arrêt du serveur.
 */
public class SpectralBlock extends Block implements EntityBlock {

    /** Ni mise à jour des voisins ni forme recalculée : une torche ou du sable posés contre le mur ne remarquent rien. */
    private static final int SILENT = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    /** Délai avant un nouvel essai quand quelqu'un se tient encore dans le passage. */
    private static final int RETRY_TICKS = 10;
    private static final DustParticleOptions MIST = new DustParticleOptions(0xA9E5FF, 0.8F);

    public SpectralBlock(Properties properties) {
        super(properties);
    }

    /** Vrai pour un bloc plein qu'on peut rendre à l'identique : ni coffre, ni bloc incassable, ni Horcruxe. */
    public static boolean canFade(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return !state.hasBlockEntity() && state.getFluidState().isEmpty()
                && state.getDestroySpeed(level, pos) >= 0
                && !state.getCollisionShape(level, pos).isEmpty()
                && !(state.getBlock() instanceof PistonBaseBlock) && !(state.getBlock() instanceof PistonHeadBlock)
                && !HorcruxManager.isHorcruxBlock(level, pos);
    }

    public void fade(ServerLevel level, BlockPos pos) {
        BlockState original = level.getBlockState(pos);
        level.setBlock(pos, defaultBlockState(), SILENT);
        if (level.getBlockEntity(pos) instanceof SpectralBlockEntity spectral) spectral.setOriginal(original);
        level.scheduleTick(pos, this, Math.max(1, ModConfig.get().ghost_passage_duration));
    }

    /** Rend le bloc, sauf si quelqu'un s'y tient : personne ne finit emmuré. */
    @Override
    protected void tick(@NonNull BlockState state, @NonNull ServerLevel level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (!level.getEntities((Entity) null, new AABB(pos), entity -> entity instanceof LivingEntity && !entity.isSpectator()).isEmpty()) {
            level.scheduleTick(pos, this, RETRY_TICKS);
            return;
        }
        BlockState original = level.getBlockEntity(pos) instanceof SpectralBlockEntity spectral
                ? spectral.original() : Blocks.AIR.defaultBlockState();
        level.setBlock(pos, original, SILENT);
        level.sendParticles(MIST, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.4, 0.4, 0.4, 0.0);
    }

    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state) {
        return new SpectralBlockEntity(pos, state);
    }

    @Override
    protected @NonNull RenderShape getRenderShape(@NonNull BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return Shapes.empty();
    }

    /** Ce qui est accroché au mur y reste. */
    @Override
    protected @NonNull VoxelShape getBlockSupportShape(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos) {
        return Shapes.block();
    }

    /** Un seau vidé ici effacerait le bloc gardé. */
    @Override
    protected boolean canBeReplaced(@NonNull BlockState state, @NonNull Fluid fluid) {
        return false;
    }

    @Override
    protected boolean propagatesSkylightDown(@NonNull BlockState state) {
        return true;
    }

    @Override
    protected float getShadeBrightness(@NonNull BlockState state, @NonNull BlockGetter level, @NonNull BlockPos pos) {
        return 1.0F;
    }

    @Override
    public void animateTick(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (random.nextInt(3) == 0)
            level.addParticle(MIST, pos.getX() + random.nextDouble(), pos.getY() + random.nextDouble(), pos.getZ() + random.nextDouble(), 0.0, 0.02, 0.0);
    }
}
