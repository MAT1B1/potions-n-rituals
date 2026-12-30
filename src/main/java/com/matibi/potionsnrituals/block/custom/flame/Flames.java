package com.matibi.potionsnrituals.block.custom.flame;

import com.matibi.potionsnrituals.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Passe les torches et les lanternes de l'état allumé à l'état éteint, et retour. */
public final class Flames {

    private Flames() {}

    /** La torche éteinte correspondante, ou null si ce n'est pas une torche allumée. Celle de redstone n'a pas de flamme. */
    public static @Nullable BlockState dousedTorch(BlockState state) {
        if (state.is(Blocks.TORCH) || state.is(Blocks.SOUL_TORCH) || state.is(Blocks.COPPER_TORCH))
            return ModBlocks.UNLIT_TORCH.defaultBlockState();
        if (state.is(Blocks.WALL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH) || state.is(Blocks.COPPER_WALL_TORCH))
            return ModBlocks.UNLIT_WALL_TORCH.withPropertiesOf(state);
        return null;
    }

    /** La torche ou la lanterne éteinte correspondante, ou null si rien n'y brûle. */
    public static @Nullable BlockState doused(BlockState state) {
        if (state.is(Blocks.LANTERN) || state.is(Blocks.SOUL_LANTERN)) return ModBlocks.UNLIT_LANTERN.withPropertiesOf(state);
        if (state.getBlock() instanceof LanternBlock)
            for (WeatherState weather : WeatherState.values()) {
                boolean waxed = state.is(Blocks.COPPER_LANTERN.waxed().pick(weather));
                if (waxed || state.is(Blocks.COPPER_LANTERN.weathering().pick(weather)))
                    return ModBlocks.UNLIT_COPPER_LANTERN.withPropertiesOf(state)
                            .setValue(UnlitCopperLanternBlock.OXIDATION, weather).setValue(UnlitCopperLanternBlock.WAXED, waxed);
            }
        return dousedTorch(state);
    }

    /** Le cuivre brûle toujours vert. */
    private static BlockState lit(BlockState unlit, boolean soul) {
        Block block;
        if (unlit.is(ModBlocks.UNLIT_COPPER_LANTERN)) {
            var lanterns = unlit.getValue(UnlitCopperLanternBlock.WAXED) ? Blocks.COPPER_LANTERN.waxed() : Blocks.COPPER_LANTERN.weathering();
            block = lanterns.pick(unlit.getValue(UnlitCopperLanternBlock.OXIDATION));
        } else if (unlit.is(ModBlocks.UNLIT_LANTERN)) block = soul ? Blocks.SOUL_LANTERN : Blocks.LANTERN;
        else if (unlit.getBlock() instanceof UnlitWallTorchBlock) block = soul ? Blocks.SOUL_WALL_TORCH : Blocks.WALL_TORCH;
        else block = soul ? Blocks.SOUL_TORCH : Blocks.TORCH;
        return block.withPropertiesOf(unlit);
    }

    private static boolean isUnlit(BlockState state) {
        return state.getBlock() instanceof UnlitTorchBlock || state.getBlock() instanceof UnlitWallTorchBlock
                || state.is(ModBlocks.UNLIT_LANTERN) || state.is(ModBlocks.UNLIT_COPPER_LANTERN);
    }

    /** Une torche ou une lanterne, allumée ou non. */
    public static boolean canBurn(BlockState state) {
        return isUnlit(state) || doused(state) != null;
    }

    /** Ce bloc avec une flamme bleue ou ordinaire, ou null s'il ne peut pas brûler. Le cuivre garde sa flamme verte. */
    public static @Nullable BlockState burning(BlockState state, boolean soul) {
        if (isUnlit(state)) return state.getValue(BlockStateProperties.WATERLOGGED) ? null : lit(state, soul);
        if (state.is(Blocks.COPPER_TORCH) || state.is(Blocks.COPPER_WALL_TORCH)) return state;
        BlockState unlit = doused(state);
        return unlit == null ? null : lit(unlit, soul);
    }

    /** Où brûle la flamme de ce bloc. */
    public static Vec3 wick(BlockState state, BlockPos pos) {
        Vec3 bottom = Vec3.atBottomCenterOf(pos);
        if (state.getBlock() instanceof LanternBlock) return bottom.add(0, state.getValue(LanternBlock.HANGING) ? 0.35 : 0.25, 0);
        return state.getOptionalValue(BlockStateProperties.HORIZONTAL_FACING)
                .map(facing -> bottom.add(-0.27 * facing.getStepX(), 0.92, -0.27 * facing.getStepZ()))
                .orElse(bottom.add(0, 0.7, 0));
    }

    /** La flammèche de la couleur de ce bloc. */
    public static ParticleOptions particle(BlockState state) {
        if (state.is(Blocks.SOUL_TORCH) || state.is(Blocks.SOUL_WALL_TORCH) || state.is(Blocks.SOUL_LANTERN)) return ParticleTypes.SOUL_FIRE_FLAME;
        return state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH) || state.is(Blocks.LANTERN) ? ParticleTypes.FLAME : ParticleTypes.COPPER_FIRE_FLAME;
    }

    /** Un briquet allume tout ; une torche allumée passe sa flamme à une lanterne, sans se consumer. Rien ne prend sous l'eau. */
    static InteractionResult light(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand) {
        boolean lighter = stack.is(Items.FLINT_AND_STEEL), soul = stack.is(Items.SOUL_TORCH);
        boolean torch = state.getBlock() instanceof LanternBlock && (soul || stack.is(Items.TORCH) || stack.is(Items.COPPER_TORCH));
        if (!lighter && !torch || !player.mayBuild()) return InteractionResult.TRY_WITH_EMPTY_HAND;
        if (state.getValue(BlockStateProperties.WATERLOGGED)) return InteractionResult.FAIL;

        if (level instanceof ServerLevel) {
            level.setBlockAndUpdate(pos, lit(state, soul));
            level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            level.playSound(null, pos, lighter ? SoundEvents.FLINTANDSTEEL_USE : SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS,
                    lighter ? 1.0F : 0.4F, level.getRandom().nextFloat() * 0.4F + 0.8F);
            if (lighter) stack.hurtAndBreak(1, player, hand);
        }
        return InteractionResult.SUCCESS;
    }

    /** Fumée et grésillement d'une flamme noyée. */
    public static void hiss(ServerLevel level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.0F);
        level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.7, pos.getZ() + 0.5, 5, 0.1, 0.1, 0.1, 0.01);
    }
}
