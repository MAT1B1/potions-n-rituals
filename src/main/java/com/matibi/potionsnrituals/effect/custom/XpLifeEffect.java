package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlockEntity;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.effect.helper.StoredXp;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.TrailParticleOption;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class XpLifeEffect extends MobEffect implements TerrainEffect {
    private static final int XP_GREEN = 0x9BFF3C;
    public XpLifeEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x37D66B);
    }

    /** Range toute l'XP du joueur dans le bloc, qui la rend à celui qui le casse. Voir DisguiseBlock. */
    @Override
    public void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        if (!(player instanceof ServerPlayer owner)) return;
        if (!world.getBlockState(block).is(ModBlocks.XP_STORE)) ModBlocks.XP_STORE.disguise(world, block, 0);
        if (world.getBlockEntity(block) instanceof DisguiseBlockEntity store) store.addXp(StoredXp.take(owner));
        Vec3 from = owner.position().add(0, owner.getBbHeight() * 0.6, 0);
        for (int i = 0; i < 20; i++)
            world.sendParticles(new TrailParticleOption(Vec3.atCenterOf(block).offsetRandom(world.getRandom(), 0.8F), XP_GREEN, 10 + i),
                    from.x, from.y, from.z, 1, 0.25, 0.3, 0.25, 0.0);
        world.playSound(null, block, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 1.0F, 0.5F);
    }

    @Override
    public boolean needsPlayer() {
        return true;
    }

    @Override
    public boolean refuses(ServerLevel world, @Nullable Player player, BlockPos block, int amplifier) {
        return !(player instanceof ServerPlayer owner) || StoredXp.points(owner) == 0 || isBlockNonApplicable(world, block);
    }

    /** Un bloc qui garde déjà de l'XP en accepte encore. */
    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !world.getBlockState(block).is(ModBlocks.XP_STORE) && !DisguiseBlock.canDisguise(world, block);
    }
}
