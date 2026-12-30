package com.matibi.potionsnrituals.block.custom.pedestal;

import com.matibi.potionsnrituals.block.ModBlockEntities;
import com.matibi.potionsnrituals.ritual.staging.Stage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class PedestalBlockEntity extends BlockEntity {

    private ItemStack item = ItemStack.EMPTY;
    /** La teinture du tissu, ou rien pour le rouge d'origine. */
    private @Nullable DyedItemColor color;
    /** Côté client : le rituel qui anime cet objet. */
    public @Nullable Stage stage;

    public PedestalBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PEDESTAL, pos, state);
    }

    public ItemStack getItem() {
        return this.item;
    }

    public void setItem(ItemStack item) {
        this.item = item;
        this.setChanged();

        if (this.level != null)
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    public void clearItem() {
        this.setItem(ItemStack.EMPTY);
    }

    public @Nullable DyedItemColor getColor() {
        return this.color;
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);

        this.item = input.read("Item", ItemStack.CODEC).orElse(ItemStack.EMPTY);

        DyedItemColor before = this.color;
        this.color = input.read("Color", DyedItemColor.CODEC).orElse(null);
        // Le tissu fait partie du modèle du bloc : il faut le redessiner.
        if (this.level != null && this.level.isClientSide() && !Objects.equals(before, this.color))
            this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);

        if (!this.item.isEmpty())
            output.store("Item", ItemStack.CODEC, this.item);
        output.storeNullable("Color", DyedItemColor.CODEC, this.color);
    }

    @Override
    protected void applyImplicitComponents(@NonNull DataComponentGetter components) {
        super.applyImplicitComponents(components);
        this.color = components.get(DataComponents.DYED_COLOR);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.@NonNull Builder components) {
        super.collectImplicitComponents(components);
        components.set(DataComponents.DYED_COLOR, this.color);
    }

    @Override
    public void removeComponentsFromTag(@NonNull ValueOutput output) {
        output.discard("Color");
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public @NonNull CompoundTag getUpdateTag(HolderGetter.@NonNull Provider registries) {
        return this.saveWithoutMetadata(registries);
    }
}