package com.matibi.potionsnrituals.effect.helper;

import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Cherche le minerai le plus proche dans le champ de vision, et le plus proche ailleurs. Le monde est lu par zones de 16×16×16,
 * de la plus proche à la plus lointaine : celles sans minerai sont sautées, et la recherche s'arrête dès que rien de plus proche
 * ne peut rester.
 */
public final class OreScan {
    /** Au-dessus de ce produit scalaire avec le regard, un bloc est dans le champ de vision. */
    private static final double IN_VIEW = 0.3;
    /** À distance égale, toujours le même minerai : la lueur ne change pas de couleur d'un scan à l'autre. */
    private static final Comparator<BlockPos> TIES = Comparator.<BlockPos>comparingInt(BlockPos::getZ).thenComparingInt(BlockPos::getY).thenComparingInt(BlockPos::getX);

    public record Found(Block block, BlockPos pos, double distSq) {}

    /** {@code null} : aucun minerai de ce côté. */
    public record Result(@Nullable Found inView, @Nullable Found offView) {}

    /** Part d'une zone comprise dans le cube à fouiller. */
    private record Zone(LevelChunkSection section, BlockPos min, BlockPos max, double distSq) {}

    private final ServerLevel level;
    private final Vec3 eye, look;
    private final Map<Block, Integer> added = OreBlocks.of(ModConfig.get());
    private @Nullable Found inView, offView;

    private OreScan(ServerLevel level, Vec3 eye, Vec3 look) {
        this.level = level;
        this.eye = eye;
        this.look = look;
    }

    /** Fouille le cube qui s'étend à {@code range} blocs de {@code center}. Les chunks non chargés sont ignorés, jamais chargés. */
    public static Result closest(ServerLevel level, BlockPos center, Vec3 eye, Vec3 look, int range) {
        OreScan scan = new OreScan(level, eye, look);
        for (Zone zone : scan.zones(center.offset(-range, -range, -range), center.offset(range, range, range))) {
            if (zone.distSq > scan.farthest()) break;
            scan.search(zone);
        }
        return new Result(scan.inView, scan.offView);
    }

    /** Les zones qui contiennent peut-être un minerai, de la plus proche à la plus lointaine. */
    private List<Zone> zones(BlockPos min, BlockPos max) {
        List<Zone> zones = new ArrayList<>();
        int lowest = Math.max(this.level.getMinSectionY(), SectionPos.blockToSectionCoord(min.getY()));
        int highest = Math.min(this.level.getMaxSectionY(), SectionPos.blockToSectionCoord(max.getY()));
        for (int x = SectionPos.blockToSectionCoord(min.getX()); x <= SectionPos.blockToSectionCoord(max.getX()); x++)
            for (int z = SectionPos.blockToSectionCoord(min.getZ()); z <= SectionPos.blockToSectionCoord(max.getZ()); z++) {
                LevelChunk chunk = this.level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) continue;
                for (int y = lowest; y <= highest; y++) {
                    LevelChunkSection section = chunk.getSection(chunk.getSectionIndexFromSectionY(y));
                    if (!section.maybeHas(this::isWanted)) continue;
                    BlockPos corner = new BlockPos(SectionPos.sectionToBlockCoord(x), SectionPos.sectionToBlockCoord(y), SectionPos.sectionToBlockCoord(z));
                    BlockPos from = BlockPos.max(corner, min), to = BlockPos.min(corner.offset(15, 15, 15), max);
                    zones.add(new Zone(section, from, to, this.distSq(
                            Math.clamp(this.eye.x, from.getX() + 0.5, to.getX() + 0.5),
                            Math.clamp(this.eye.y, from.getY() + 0.5, to.getY() + 0.5),
                            Math.clamp(this.eye.z, from.getZ() + 0.5, to.getZ() + 0.5))));
                }
            }
        zones.sort(Comparator.comparingDouble(Zone::distSq));
        return zones;
    }

    private void search(Zone zone) {
        for (int y = zone.min.getY(); y <= zone.max.getY(); y++)
            for (int z = zone.min.getZ(); z <= zone.max.getZ(); z++)
                for (int x = zone.min.getX(); x <= zone.max.getX(); x++) {
                    double distSq = this.distSq(x + 0.5, y + 0.5, z + 0.5);
                    if (distSq > this.farthest()) continue;
                    BlockState state = zone.section.getBlockState(SectionPos.sectionRelative(x), SectionPos.sectionRelative(y), SectionPos.sectionRelative(z));
                    if (this.isWanted(state)) this.keep(state, new BlockPos(x, y, z), distSq);
                }
    }

    private void keep(BlockState state, BlockPos pos, double distSq) {
        // Un minerai chargé par une pierre se détecte comme les autres.
        if (state.getBlock() instanceof DisguiseBlock) state = DisguiseBlock.original(this.level, pos);
        if (!this.isOre(state)) return;
        boolean seen = Vec3.atCenterOf(pos).subtract(this.eye).normalize().dot(this.look) > IN_VIEW;
        Found best = seen ? this.inView : this.offView;
        if (best != null && (distSq > best.distSq || distSq == best.distSq && TIES.compare(pos, best.pos) > 0)) return;
        Found found = new Found(state.getBlock(), pos, distSq);
        if (seen) this.inView = found;
        else this.offView = found;
    }

    /** Un minerai, ou un bloc qui peut en cacher un. */
    private boolean isWanted(BlockState state) {
        return state.getBlock() instanceof DisguiseBlock || this.isOre(state);
    }

    private boolean isOre(BlockState state) {
        return Ore.of(state) != null || this.added.containsKey(state.getBlock());
    }

    /** Au-delà, plus rien ne peut améliorer le résultat. */
    private double farthest() {
        return this.inView == null || this.offView == null ? Double.MAX_VALUE : Math.max(this.inView.distSq, this.offView.distSq);
    }

    private double distSq(double x, double y, double z) {
        return this.eye.distanceToSqr(x, y, z);
    }
}
