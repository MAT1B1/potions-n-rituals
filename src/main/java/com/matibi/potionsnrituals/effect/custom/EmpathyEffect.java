package com.matibi.potionsnrituals.effect.custom;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.effect.helper.EmpathyLinks;
import com.matibi.potionsnrituals.world.data.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.player.Player;
import org.jspecify.annotations.Nullable;

public class EmpathyEffect extends MobEffect implements TerrainEffect {
    public EmpathyEffect() {
        super(MobEffectCategory.HARMFUL, 0xE8C5C8);
    }

    /** Première pierre : le bloc est retenu. Seconde pierre : les deux blocs agissent ensemble. Voir EmpathyLinks. */
    @Override
    public void useOnBlock(ServerLevel world, @Nullable Player player, BlockPos block, Direction face, int duration, int amplifier) {
        if (player == null) return;
        BlockPos pos = EmpathyLinks.anchor(world, block);
        GlobalPos first = player.getAttached(ModAttachments.EMPATHY_FIRST);
        boolean linked = first != null && first.dimension() == world.dimension()
                && EmpathyLinks.link(world, first.pos(), pos);
        player.setAttached(ModAttachments.EMPATHY_FIRST, linked ? null : GlobalPos.of(world.dimension(), pos));
        player.sendOverlayMessage(Component.translatable("message.potions-n-rituals.empathy." + (linked ? "linked" : "first")));
        world.sendParticles(ParticleTypes.HEART, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, linked ? 6 : 2, 0.4, 0.3, 0.4, 0.0);
        world.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 1.5F, linked ? 1.4F : 0.8F);
    }

    @Override
    public boolean needsPlayer() {
        return true;
    }

    /** Toucher deux fois le même bloc ne coûte pas de pierre. */
    @Override
    public boolean refuses(ServerLevel world, @Nullable Player player, BlockPos block, int amplifier) {
        return player == null || isBlockNonApplicable(world, block)
                || GlobalPos.of(world.dimension(), EmpathyLinks.anchor(world, block)).equals(player.getAttached(ModAttachments.EMPATHY_FIRST));
    }

    @Override
    public boolean isBlockNonApplicable(ServerLevel world, BlockPos block) {
        return !EmpathyLinks.canFeel(world.getBlockState(block));
    }
}
