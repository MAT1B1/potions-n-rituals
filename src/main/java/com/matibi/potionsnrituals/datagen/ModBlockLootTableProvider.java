package com.matibi.potionsnrituals.datagen;

import com.matibi.potionsnrituals.block.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Items;

import java.util.concurrent.CompletableFuture;

public class ModBlockLootTableProvider extends FabricBlockLootSubProvider {
    public ModBlockLootTableProvider(FabricPackOutput packOutput, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(packOutput, registriesFuture);
    }

    @Override
    public void generate() {
        dropSelf(ModBlocks.PEDESTAL);
        dropSelf(ModBlocks.TORCH_STICK);
        dropSelf(ModBlocks.UNLIT_TORCH);
        dropSelf(ModBlocks.UNLIT_LANTERN);
        ModBlocks.UNLIT_COPPER_LANTERN.forEach(this::dropSelf);
        dropOther(ModBlocks.BREWING_CAULDRON, Items.CAULDRON);
    }
}
