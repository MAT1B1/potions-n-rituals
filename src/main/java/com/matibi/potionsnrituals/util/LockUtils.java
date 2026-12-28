package com.matibi.potionsnrituals.util;

import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import org.jspecify.annotations.Nullable;

import java.util.UUID;

/** Un double coffre partage son cadenas : verrouiller une moitié protège les deux. */
public final class LockUtils {

    private LockUtils() {
    }

    /** Cadenas qui protège ce bloc, posé sur lui ou sur l'autre moitié du double coffre. */
    public static @Nullable UUID getPadlock(BlockGetter level, BlockPos pos) {
        // Cadenas interdits : les coffres déjà fermés s'ouvrent à tous.
        if (Bans.isItemBanned(ModItems.LOCK)) return null;
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return null;

        UUID own = ((ILockable) be).potions_n_rituals$getPadlockId();
        if (own != null) return own;

        BlockEntity other = getOtherHalf(level, be);
        return other == null ? null : ((ILockable) other).potions_n_rituals$getPadlockId();
    }

    public static boolean isLocked(BlockGetter level, BlockPos pos) {
        return getPadlock(level, pos) != null;
    }

    public static void lock(Level level, BlockPos pos, UUID id) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return;
        setPadlock(level, be, id);

        BlockEntity other = getOtherHalf(level, be);
        if (other != null) setPadlock(level, other, id);
    }

    /** Retire ce cadenas des deux moitiés ; un autre cadenas éventuel reste en place. */
    public static void unlock(Level level, BlockPos pos, UUID id) {
        BlockEntity be = level.getBlockEntity(pos);
        if (be == null) return;
        BlockEntity other = getOtherHalf(level, be);

        if (id.equals(((ILockable) be).potions_n_rituals$getPadlockId()))
            setPadlock(level, be, null);
        if (other != null && id.equals(((ILockable) other).potions_n_rituals$getPadlockId()))
            setPadlock(level, other, null);
    }

    private static void setPadlock(Level level, BlockEntity be, @Nullable UUID id) {
        ((ILockable) be).potions_n_rituals$setPadlockId(id);
        level.sendBlockUpdated(be.getBlockPos(), be.getBlockState(), be.getBlockState(), 3);
    }

    private static @Nullable BlockEntity getOtherHalf(BlockGetter level, BlockEntity be) {
        BlockPos pos = be.getBlockPos();
        BlockPos otherPos = connectedPos(pos, be.getBlockState());
        if (otherPos == null) return null;

        BlockEntity other = level.getBlockEntity(otherPos);
        return other != null && pos.equals(connectedPos(otherPos, other.getBlockState())) ? other : null;
    }

    private static @Nullable BlockPos connectedPos(BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof ChestBlock) || state.getValue(ChestBlock.TYPE) == ChestType.SINGLE) return null;
        return ChestBlock.getConnectedBlockPos(pos, state);
    }
}
