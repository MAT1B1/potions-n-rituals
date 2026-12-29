package com.matibi.potionsnrituals.block.custom.disguise;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.effect.helper.Ore;
import com.matibi.potionsnrituals.effect.TerrainEffect;
import com.matibi.potionsnrituals.mixin.DropExperienceBlockAccessor;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;

/**
 * Minerai touché par une pierre de Boost d'XP (tout en XP, aucun objet) ou de Réduction d'XP (un objet de plus, aucune XP).
 * Avec Toucher de soie, il tombe tel quel, sans bonus : sinon on le doublerait sans fin.
 */
public class ChargedOreBlock extends DisguiseBlock {
    private final boolean moreXp;
    private final DustParticleOptions dust;

    public ChargedOreBlock(Properties properties, boolean moreXp, int color) {
        super(properties);
        this.moreXp = moreXp;
        this.dust = new DustParticleOptions(color, 0.7F);
    }

    /** Pas les débris antiques : ils n'ont pas d'XP et se récoltent tels quels. */
    public static boolean canCharge(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Ore ore = Ore.of(state);
        return ore != Ore.ANCIENT_DEBRIS && (ore != null || state.is(ConventionalBlockTags.ORES)) && canDisguise(level, pos);
    }

    /** Charge le minerai touché ; puis tous ceux du cube autour, selon le rayon. */
    public void charge(ServerLevel level, BlockPos block, int radius) {
        for (BlockPos pos : TerrainEffect.cube(block, radius)) {
            if (!canCharge(level, pos)) continue;
            disguise(level, pos, 0);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 8, 0.5, 0.5, 0.5, 0.0);
        }
    }

    /** {@code state} est ici le minerai d'origine : voir {@link #playerWillDestroy}. */
    @Override
    public void playerDestroy(@NonNull ServerLevel level, @NonNull ServerPlayer player, @NonNull BlockPos pos, @NonNull BlockState state,
                              @Nullable BlockEntity blockEntity, @NonNull ItemStack tool) {
        List<ItemStack> drops = Block.getDrops(state, level, pos, blockEntity, player, tool);
        if (state.is(this) || drops.stream().anyMatch(drop -> drop.is(state.getBlock().asItem()))) {
            super.playerDestroy(level, player, pos, state, blockEntity, tool);
            return;
        }
        player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
        player.causeFoodExhaustion(0.005F);
        if (moreXp) {
            int times = Math.max(1, ModConfig.get().xp_boost_stone_multiplier);
            // Le fer, l'or et le cuivre ne donnent d'XP qu'au four : ils comptent pour un point.
            if (hasNoXp(state)) popExperience(level, pos, times);
            else for (int i = 0; i < times; i++) state.spawnAfterBreak(level, pos, tool, true, player);
        } else {
            int divisor = Math.max(1, ModConfig.get().xp_reduction_stone_divisor);
            if (state.getBlock() instanceof DropExperienceBlock block) {
                int xp = EnchantmentHelper.processBlockExperience(level, tool, ((DropExperienceBlockAccessor) block).pnr$getXpRange().sample(level.getRandom()));
                // Le reste de la division se joue au hasard : un seul point ne disparaît pas toujours.
                popExperience(level, pos, (xp + level.getRandom().nextInt(divisor)) / divisor);
            }
            // Redstone et minerais d'autres mods : leur XP ne se lit pas d'avance, elle tombe donc une fois sur {@code divisor}.
            else if (level.getRandom().nextInt(divisor) == 0) state.spawnAfterBreak(level, pos, tool, true, player);
            drops.forEach(drop -> popResource(level, pos, drop));
            if (!drops.isEmpty()) popResource(level, pos, drops.getFirst().copyWithCount(Math.max(1, ModConfig.get().xp_reduction_stone_items)));
        }
    }

    private static boolean hasNoXp(BlockState ore) {
        return ore.getBlock() instanceof DropExperienceBlock block
                && ((DropExperienceBlockAccessor) block).pnr$getXpRange().maxInclusive() <= 0;
    }

    @Override
    public void animateTick(@NonNull BlockState state, @NonNull Level level, @NonNull BlockPos pos, @NonNull RandomSource random) {
        if (random.nextInt(3) == 0)
            level.addParticle(dust, pos.getX() - 0.1 + random.nextDouble() * 1.2, pos.getY() - 0.1 + random.nextDouble() * 1.2,
                    pos.getZ() - 0.1 + random.nextDouble() * 1.2, 0.0, 0.0, 0.0);
    }
}
