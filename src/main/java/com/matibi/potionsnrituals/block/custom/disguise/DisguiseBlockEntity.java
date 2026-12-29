package com.matibi.potionsnrituals.block.custom.disguise;

import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.effect.helper.StoredXp;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

/** Le bloc d'origine d'un {@link DisguiseBlock}, et l'XP qu'il garde. Le client en a besoin pour l'afficher. */
public class DisguiseBlockEntity extends BlockEntity {

    private BlockState original = Blocks.AIR.defaultBlockState();
    private int xp;

    public DisguiseBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DISGUISE, pos, state);
    }

    public BlockState original() {
        return original;
    }

    public int xp() {
        return xp;
    }

    void setOriginal(BlockState original) {
        this.original = original;
        changed();
    }

    public void addXp(int points) {
        this.xp = (int) Math.min(Integer.MAX_VALUE, (long) xp + points);
        changed();
    }

    /** Rend l'XP telle quelle à celui qui casse le bloc : aucun effet ne la multiplie. */
    void giveXp(ServerPlayer player) {
        if (xp <= 0) return;
        StoredXp.give(player, xp);
        xp = 0;
        setChanged();
    }

    private void changed() {
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (xp > 0 && level instanceof ServerLevel server) ExperienceOrb.award(server, Vec3.atCenterOf(pos), xp);
        xp = 0;
    }

    @Override
    public Object getRenderData() {
        return original;
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.store("original", BlockState.CODEC, original);
        if (xp > 0) output.putInt("xp", xp);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        original = input.read("original", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
        xp = input.getIntOr("xp", 0);
        if (level != null && level.isClientSide()) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(final HolderGetter.@NonNull Provider registries) {
        return saveCustomOnly(registries);
    }
}
