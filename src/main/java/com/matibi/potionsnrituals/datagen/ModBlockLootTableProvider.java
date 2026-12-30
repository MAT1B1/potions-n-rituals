package com.matibi.potionsnrituals.datagen;

import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.functions.CopyBlockState;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.core.Holder;
import com.matibi.potionsnrituals.block.custom.flame.UnlitCopperLanternBlock;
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
        add(ModBlocks.UNLIT_COPPER_LANTERN, lantern -> LootTable.lootTable().withPool(applyExplosionCondition(lantern, LootPool.lootPool()
                .setRolls(Holder.direct(new ConstantValue(1)))
                .add(LootItem.lootTableItem(lantern).apply(CopyBlockState.copyState(lantern)
                        .copy(UnlitCopperLanternBlock.OXIDATION).copy(UnlitCopperLanternBlock.WAXED))))));
        dropOther(ModBlocks.BREWING_CAULDRON, Items.CAULDRON);
    }
}
