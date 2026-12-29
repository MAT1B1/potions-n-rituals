package com.matibi.potionsnrituals.block.custom.cauldron;

import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.config.ModConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;

import java.util.UUID;

public class BrewingCauldronBlockEntity extends BlockEntity {

    private PotionContents potionContents = PotionContents.EMPTY;

    /** Temps restant avant l'explosion d'une potion instable ; -1 quand rien ne menace. */
    private int fuse = -1;
    /** Le joueur qui a raté son mélange, pour son progrès. */
    private @Nullable UUID culprit;

    public BrewingCauldronBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BREWING_CAULDRON, pos, state);
    }

    public PotionContents getPotionContents() {
        return potionContents;
    }

    public void setPotionContents(PotionContents contents) {
        this.potionContents = contents;
        this.setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            if (this.level instanceof ServerLevel serverLevel)
                serverLevel.getChunkSource().blockChanged(this.worldPosition);
        }
    }

    /** Allume la mèche ; en rajouter ne la rallonge pas. */
    public void startFuse(Player player) {
        if (fuse >= 0) return;
        fuse = Math.max(0, ModConfig.get().unstable_cauldron_fuse);
        culprit = player.getUUID();
        setChanged();
    }

    /** Vider le chaudron ou le casser retire ce bloc-entité, donc la menace avec. */
    static void serverTick(Level level, BlockPos pos, BlockState state, BrewingCauldronBlockEntity be) {
        if (be.fuse < 0 || !(level instanceof ServerLevel server)) return;
        if (be.fuse-- == 0) {
            BrewingCauldronBlock.explode(server, pos, be.culprit == null ? null : server.getServer().getPlayerList().getPlayer(be.culprit));
            return;
        }
        be.setChanged();
        double x = pos.getX() + 0.5, y = pos.getY() + 1.0, z = pos.getZ() + 0.5;
        server.sendParticles(ParticleTypes.LARGE_SMOKE, x, y, z, 4, 0.2, 0.1, 0.2, 0.02);
        if (be.fuse % 2 == 0) server.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 1, 0.2, 0.1, 0.2, 0.02);
    }

    @Override
    public Object getRenderData() {
        if (this.potionContents != null && !this.potionContents.equals(PotionContents.EMPTY))
            return this.potionContents.getColor();
        return 0;
    }

    public int getLiquidLevel() {
        return getBlockState().getValue(BrewingCauldronBlock.LEVEL);
    }

    public boolean isFull() {
        return getLiquidLevel() >= BrewingCauldronBlock.MAX_LEVEL;
    }

    public boolean isEmpty() {
        return getLiquidLevel() <= 0;
    }

    public void clear() {
        this.potionContents = PotionContents.EMPTY;
        setChanged();
        if (level != null)
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        if (!potionContents.equals(PotionContents.EMPTY))
            output.store("potion_contents", PotionContents.CODEC, this.potionContents);
        if (fuse >= 0) output.putInt("fuse", fuse);
        output.storeNullable("culprit", UUIDUtil.CODEC, culprit);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        this.potionContents = input.read("potion_contents", PotionContents.CODEC)
                .orElse(PotionContents.EMPTY);
        this.fuse = input.getIntOr("fuse", -1);
        this.culprit = input.read("culprit", UUIDUtil.CODEC).orElse(null);
        if (this.level != null && this.level.isClientSide())
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(final HolderGetter.@NonNull Provider registries) {
        return this.saveCustomOnly(registries);
    }
}