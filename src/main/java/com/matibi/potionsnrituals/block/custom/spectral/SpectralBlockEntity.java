package com.matibi.potionsnrituals.block.custom.spectral;

import com.matibi.potionsnrituals.block.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;

/** Le bloc d'origine d'un {@link SpectralBlock}. */
public class SpectralBlockEntity extends BlockEntity {

    private BlockState original = Blocks.AIR.defaultBlockState();

    public SpectralBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SPECTRAL, pos, state);
    }

    public BlockState original() {
        return original;
    }

    void setOriginal(BlockState original) {
        this.original = original;
        setChanged();
    }

    @Override
    protected void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
        output.store("original", BlockState.CODEC, original);
    }

    @Override
    protected void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
        original = input.read("original", BlockState.CODEC).orElse(Blocks.AIR.defaultBlockState());
    }
}
