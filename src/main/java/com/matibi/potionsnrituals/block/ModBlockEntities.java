package com.matibi.potionsnrituals.block;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlockEntity;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlockEntity;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlockEntity;
import com.matibi.potionsnrituals.block.custom.spectral.SpectralBlockEntity;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import java.util.Set;

public class ModBlockEntities {

    public static final BlockEntityType<BrewingCauldronBlockEntity> BREWING_CAULDRON =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ModUtils.id("brewing_cauldron"),
                    new BlockEntityType<>(
                            BrewingCauldronBlockEntity::new,
                            Set.of(ModBlocks.BREWING_CAULDRON)
                    )
            );

    public static final BlockEntityType<PedestalBlockEntity> PEDESTAL =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ModUtils.id("pedestal"),
                    new BlockEntityType<>(
                            PedestalBlockEntity::new,
                            Set.of(ModBlocks.PEDESTAL)
                    )
            );

    public static final BlockEntityType<SpectralBlockEntity> SPECTRAL =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ModUtils.id("spectral_block"),
                    new BlockEntityType<>(
                            SpectralBlockEntity::new,
                            Set.of(ModBlocks.SPECTRAL)
                    )
            );

    public static final BlockEntityType<DisguiseBlockEntity> DISGUISE =
            Registry.register(
                    BuiltInRegistries.BLOCK_ENTITY_TYPE,
                    ModUtils.id("disguise"),
                    new BlockEntityType<>(
                            DisguiseBlockEntity::new,
                            Set.copyOf(ModBlocks.DISGUISES)
                    )
            );

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering mod block entities for " + PotionsNRituals.MOD_ID);
    }
}