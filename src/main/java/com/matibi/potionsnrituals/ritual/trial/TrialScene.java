package com.matibi.potionsnrituals.ritual.trial;

import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.entity.RitualControllerEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Le rituel vu par ses épreuves.
 *
 * @param cells  cases du motif
 * @param radius rayon du cercle qui l'entoure
 */
public record TrialScene(ServerLevel level, RitualControllerEntity controller, BlockPos center,
                         List<BlockPos> cells, double radius, int tick, int duration) {

    public List<BlockPos> pedestals() {
        return this.cells.stream()
                .filter(cell -> this.level.getBlockState(cell).getBlock() instanceof PedestalBlock)
                .toList();
    }

    public boolean isInCircle(ServerPlayer player) {
        Vec3 middle = Vec3.atBottomCenterOf(this.center);
        return Math.hypot(player.getX() - middle.x, player.getZ() - middle.z) <= this.radius
                && Math.abs(player.getY() - middle.y) <= 4;
    }

    public List<ServerPlayer> livingPlayers() {
        return this.level.getPlayers(player -> player.isAlive() && !player.isSpectator());
    }

    /** Prévient tous ceux qui sont autour du rituel. */
    public void tell(Component message) {
        Vec3 middle = Vec3.atBottomCenterOf(this.center);
        for (ServerPlayer player : this.level.getPlayers(player -> player.position().closerThan(middle, this.radius + 16)))
            player.sendOverlayMessage(message);
    }
}
