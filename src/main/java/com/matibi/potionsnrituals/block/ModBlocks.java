package com.matibi.potionsnrituals.block;

import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.block.custom.BagExitBlock;
import com.matibi.potionsnrituals.block.custom.BagWallBlock;
import com.matibi.potionsnrituals.block.custom.BloodTrailBlock;
import com.matibi.potionsnrituals.block.custom.MiasmaticResidueBlock;
import com.matibi.potionsnrituals.block.custom.StalagmiteBlock;
import com.matibi.potionsnrituals.block.custom.StoneGlowBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlock;
import com.matibi.potionsnrituals.block.custom.spectral.SpectralBlock;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public class ModBlocks {

    public static final Block
            BLOOD_TRAIL = regBlockOnly("blood", properties ->
                new BloodTrailBlock(properties.strength(0.0F).noOcclusion())),

            PEDESTAL = reg("pedestal",
                properties -> new PedestalBlock(properties.strength(3.0F).noOcclusion().randomTicks()
                    .lightLevel(state -> state.getValue(PedestalBlock.LIT) ? 12 : 0))),

            BREWING_CAULDRON = regBlockOnly("brewing_cauldron",
                properties -> new BrewingCauldronBlock(properties.strength(2.0F).noOcclusion())),

            MIASMATIC_RESIDUE = regBlockOnly("miasmatic_residue", properties ->
                    new MiasmaticResidueBlock(properties
                            .strength(0.5F)
                            .sound(BlockSoundSets.SCULK_VEIN)
                            .forceSolidOff()
                            .noOcclusion()
                            .noLootTable()
                            .pushReaction(PushReaction.POPPED))),

            BAG_WALL = regBlockOnly("bag_wall", properties ->
                    new BagWallBlock(properties
                            .strength(-1.0F, 3600000.0F)
                            .lightLevel(_ -> 10)
                            .isValidSpawn((_, _, _, _) -> false))),

            BAG_EXIT = regBlockOnly("bag_exit", properties ->
                    new BagExitBlock(properties
                            .strength(-1.0F, 3600000.0F)
                            .lightLevel(_ -> 10)
                            .noOcclusion())),

            STONE_GLOW = regBlockOnly("stone_glow", properties ->
                    new StoneGlowBlock(properties
                            .strength(-1.0F, 3600000.8F)
                            .lightLevel(LightBlock.LIGHT_EMISSION)
                            .noCollision()
                            .noLootTable()
                            .noTerrainParticles()
                            .replaceable()
                            .pushReaction(PushReaction.POPPED))),

            STALAGMITE = regBlockOnly("stalagmite", properties ->
                    new StalagmiteBlock(properties
                            .strength(1.0F)
                            .sound(BlockSoundSets.POINTED_DRIPSTONE)
                            .noCollision()
                            .noLootTable()
                            .pushReaction(PushReaction.POPPED)));

    public static final SpectralBlock SPECTRAL = regBlockOnly("spectral_block", properties ->
            new SpectralBlock(properties
                    .strength(-1.0F, 3600000.0F)
                    .noCollision()
                    .noLootTable()
                    .noTerrainParticles()
                    .pushReaction(PushReaction.IMMOVEABLE)));

    private static Block reg(String name, Function<BlockBehaviour.Properties, Block> function, Component... tooltips) {
        Block toRegister = function.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ModUtils.id(name))));
        registerBlockItem(name, toRegister, tooltips);
        return Registry.register(BuiltInRegistries.BLOCK, ModUtils.id(name), toRegister);
    }

    private static <T extends Block> T regBlockOnly(String name, Function<BlockBehaviour.Properties, T> function) {
        T toRegister = function.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, ModUtils.id(name))));
        return Registry.register(BuiltInRegistries.BLOCK, ModUtils.id(name), toRegister);
    }

    private static void registerBlockItem(String name, Block block, Component... tooltips) {
        List<Component> lines = new ArrayList<>(List.of(tooltips));
        Registry.register(BuiltInRegistries.ITEM, ModUtils.id(name),
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix()
                        .setId(ResourceKey.create(Registries.ITEM, ModUtils.id(name)))
                        .component(DataComponents.LORE, new ItemLore(lines))
        ));
    }

    public static void register() {
        PotionsNRituals.LOGGER.info("Registering mod blocks for " + PotionsNRituals.MOD_ID);
    }
}
