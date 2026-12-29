package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.world.data.ModAttachments;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.AbstractCandleBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.RedstoneLampBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Paires de blocs liés par des pierres d'Empathie, dans une même dimension : ouvrir, allumer ou actionner l'un fait
 * pareil à l'autre. Chaque paire figure dans les deux sens. Sauvegardé avec le monde.
 */
public record EmpathyLinks(Map<BlockPos, BlockPos> partners) {

    /** À plat : les positions vont deux par deux. */
    public static final Codec<EmpathyLinks> CODEC = BlockPos.CODEC.listOf().xmap(EmpathyLinks::unpack, EmpathyLinks::pack);

    public static boolean canFeel(BlockState state) {
        return state.getBlock() instanceof DoorBlock || state.getBlock() instanceof TrapDoorBlock
                || state.getBlock() instanceof FenceGateBlock || state.getBlock() instanceof LeverBlock
                || state.getBlock() instanceof ButtonBlock || state.getBlock() instanceof RedstoneLampBlock
                || state.getBlock() instanceof CopperBulbBlock || state.getBlock() instanceof CampfireBlock
                || state.getBlock() instanceof AbstractCandleBlock;
    }

    /** Une porte se retient par sa moitié basse, quelle que soit celle qu'on touche. */
    public static BlockPos anchor(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        boolean top = state.getBlock() instanceof DoorBlock && state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER;
        return top ? pos.below() : pos.immutable();
    }

    /** Lie deux blocs ; chacun oublie son ancien lien. Faux si le premier n'est plus là, ou si c'est le même. */
    public static boolean link(ServerLevel level, BlockPos first, BlockPos second) {
        if (first.equals(second) || !canFeel(level.getBlockState(first))) return false;
        Map<BlockPos, BlockPos> partners = partners(level);
        forget(partners, first);
        forget(partners, second);
        partners.put(first, second);
        partners.put(second, first);
        level.setAttached(ModAttachments.EMPATHY_LINKS, new EmpathyLinks(partners));
        return true;
    }

    /** Appelé à chaque changement de bloc du monde. */
    public static void onBlockChanged(ServerLevel level, BlockPos pos, BlockState before, BlockState after) {
        EmpathyLinks links = level.getAttached(ModAttachments.EMPATHY_LINKS);
        BlockPos partner = links == null ? null : links.partners.get(pos);
        if (partner == null) return;
        if (!canFeel(after)) {
            Map<BlockPos, BlockPos> partners = partners(level);
            forget(partners, pos);
            level.setAttached(ModAttachments.EMPATHY_LINKS, partners.isEmpty() ? null : new EmpathyLinks(partners));
            return;
        }
        boolean active = isActive(after);
        // Un bloc lié à un chunk déchargé se rattrape au changement suivant. L'écho s'arrête seul : le premier est déjà dans cet état.
        if (canFeel(before) && isActive(before) != active && level.isLoaded(partner)) feel(level, partner, active);
    }

    private static void feel(ServerLevel level, BlockPos pos, boolean active) {
        BlockState state = level.getBlockState(pos);
        if (!canFeel(state) || isActive(state) == active) return;
        switch (state.getBlock()) {
            case DoorBlock door -> door.setOpen(null, level, state, pos, active);
            case LeverBlock lever -> lever.pull(state, level, pos, null);
            // Un bouton remonte tout seul, et ne se relâche pas sur commande.
            case ButtonBlock button -> {
                if (active) button.press(state, level, pos, null);
            }
            default -> {
                level.setBlock(pos, state.setValue(property(state), active), Block.UPDATE_ALL);
                level.playSound(null, pos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.7F, active ? 1.2F : 0.8F);
            }
        }
    }

    private static boolean isActive(BlockState state) {
        return state.getValue(property(state));
    }

    private static BooleanProperty property(BlockState state) {
        if (state.hasProperty(BlockStateProperties.OPEN)) return BlockStateProperties.OPEN;
        return state.hasProperty(BlockStateProperties.LIT) ? BlockStateProperties.LIT : BlockStateProperties.POWERED;
    }

    private static Map<BlockPos, BlockPos> partners(ServerLevel level) {
        EmpathyLinks links = level.getAttached(ModAttachments.EMPATHY_LINKS);
        return links == null ? new HashMap<>() : new HashMap<>(links.partners);
    }

    private static void forget(Map<BlockPos, BlockPos> partners, BlockPos pos) {
        BlockPos partner = partners.remove(pos);
        if (partner != null) partners.remove(partner);
    }

    private static EmpathyLinks unpack(List<BlockPos> flat) {
        Map<BlockPos, BlockPos> partners = new HashMap<>();
        for (int i = 0; i + 1 < flat.size(); i += 2) {
            partners.put(flat.get(i), flat.get(i + 1));
            partners.put(flat.get(i + 1), flat.get(i));
        }
        return new EmpathyLinks(partners);
    }

    private List<BlockPos> pack() {
        List<BlockPos> flat = new ArrayList<>();
        partners.forEach((first, second) -> {
            if (first.compareTo(second) < 0) {
                flat.add(first);
                flat.add(second);
            }
        });
        return flat;
    }
}
