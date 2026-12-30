package com.matibi.potionsnrituals.block;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.core.Direction;
import com.matibi.potionsnrituals.block.custom.flame.UnlitCopperLanternBlock;
import com.matibi.potionsnrituals.block.custom.flame.UnlitLanternBlock;
import com.matibi.potionsnrituals.block.custom.flame.UnlitWallTorchBlock;
import com.matibi.potionsnrituals.block.custom.flame.UnlitTorchBlock;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.block.custom.BagExitBlock;
import com.matibi.potionsnrituals.block.custom.BagWallBlock;
import com.matibi.potionsnrituals.block.custom.BloodTrailBlock;
import com.matibi.potionsnrituals.block.custom.MiasmaticResidueBlock;
import com.matibi.potionsnrituals.block.custom.StalagmiteBlock;
import com.matibi.potionsnrituals.block.custom.StoneGlowBlock;
import com.matibi.potionsnrituals.block.custom.disguise.ChargedOreBlock;
import com.matibi.potionsnrituals.block.custom.disguise.DisguiseBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlock;
import com.matibi.potionsnrituals.block.custom.spectral.SpectralBlock;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.registry.OxidizableBlocksRegistry;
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
import net.minecraft.world.level.block.WeatheringCopperCollection;
import net.minecraft.world.level.material.PushReaction;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.UnaryOperator;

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

    /** Garde l'apparence du bloc, mais se traverse (Marche spectrale). */
    public static final DisguiseBlock VEILED = regDisguise("veiled_block", properties -> properties.strength(1.5F, 6.0F).noCollision().noOcclusion());
    /** Garde l'apparence du bloc, mais glisse comme la glace (Maladresse). */
    public static final DisguiseBlock SLIPPERY = regDisguise("slippery_block", properties -> properties.strength(1.5F, 6.0F).friction(0.98F));
    /** Garde l'apparence du bloc, et l'XP d'un joueur (Vie d'XP). Aucune explosion ne la disperse. */
    public static final DisguiseBlock XP_STORE = regDisguise("xp_store", properties -> properties.strength(1.5F, 3600000.0F));

    /** Minerais changés par les pierres de Boost et de Réduction d'XP. */
    public static final ChargedOreBlock XP_ORE = regDisguise("xp_ore", properties -> properties.strength(3.0F, 3.0F), properties -> new ChargedOreBlock(properties, true, 0x80FF20));
    public static final ChargedOreBlock LOOT_ORE = regDisguise("loot_ore", properties -> properties.strength(3.0F, 3.0F), properties -> new ChargedOreBlock(properties, false, 0xFFC83D));

    public static final List<DisguiseBlock> DISGUISES = List.of(VEILED, SLIPPERY, XP_STORE, XP_ORE, LOOT_ORE);

/** Torches et lanternes sans flamme : tout de l'original, sauf la lumière. */
public static final Block
        TORCH_STICK = regUnlit("torch_stick", Blocks.TORCH, UnlitTorchBlock::new),
        TORCH_STICK_WALL = regUnlit("torch_stick_wall", Blocks.TORCH, properties -> new UnlitWallTorchBlock(likeStanding(properties, TORCH_STICK))),
        UNLIT_TORCH = regUnlit("unlit_torch", Blocks.TORCH, UnlitTorchBlock::new),
        UNLIT_WALL_TORCH = regUnlit("unlit_wall_torch", Blocks.TORCH, properties -> new UnlitWallTorchBlock(likeStanding(properties, UNLIT_TORCH))),
        UNLIT_LANTERN = regUnlit("unlit_lantern", Blocks.LANTERN, UnlitLanternBlock::new);

/** Une par oxydation, cirée ou non, comme les lanternes de cuivre allumées. */
private static final WeatheringCopperCollection<String> UNLIT_COPPER_LANTERNS =
        WeatheringCopperCollection.prefixWithState(WeatheringCopperCollection.create("copper_lantern")).map("unlit_"::concat);
public static final WeatheringCopperCollection<Block> UNLIT_COPPER_LANTERN = WeatheringCopperCollection.registerBlocks(UNLIT_COPPER_LANTERNS,
        (name, block, properties) -> Registry.register(BuiltInRegistries.BLOCK, ModUtils.id(name),
                block.apply(properties.setId(ResourceKey.create(Registries.BLOCK, ModUtils.id(name))))),
        (_, properties) -> new UnlitLanternBlock(properties), UnlitCopperLanternBlock::new,
        oxidation -> BlockBehaviour.Properties.ofFullCopy(Blocks.COPPER_LANTERN.weathering().pick(oxidation)).lightLevel(_ -> 0));

static {
    registerTorchItem("torch_stick", TORCH_STICK, TORCH_STICK_WALL);
    registerTorchItem("unlit_torch", UNLIT_TORCH, UNLIT_WALL_TORCH);
    Registry.register(BuiltInRegistries.ITEM, ModUtils.id("unlit_lantern"), new BlockItem(UNLIT_LANTERN, blockItem("unlit_lantern")));
    WeatheringCopperCollection.registerItems(UNLIT_COPPER_LANTERNS, UNLIT_COPPER_LANTERN,
            (name, block) -> Registry.register(BuiltInRegistries.ITEM, ModUtils.id(name), new BlockItem(block, blockItem(name))));
    OxidizableBlocksRegistry.registerWeatheringCopperBlocks(UNLIT_COPPER_LANTERN);
}

private static Block regUnlit(String name, Block original, Function<BlockBehaviour.Properties, Block> function) {
    return Registry.register(BuiltInRegistries.BLOCK, ModUtils.id(name), function.apply(BlockBehaviour.Properties.ofFullCopy(original)
            .lightLevel(_ -> 0).setId(ResourceKey.create(Registries.BLOCK, ModUtils.id(name)))));
}

private static BlockBehaviour.Properties likeStanding(BlockBehaviour.Properties properties, Block standing) {
    return properties.overrideLootTable(standing.getLootTable()).overrideDescription(standing.getDescriptionId());
}

private static Item.Properties blockItem(String name) {
    return new Item.Properties().useBlockDescriptionPrefix().setId(ResourceKey.create(Registries.ITEM, ModUtils.id(name)));
}

private static void registerTorchItem(String name, Block standing, Block wall) {
    Registry.register(BuiltInRegistries.ITEM, ModUtils.id(name), new StandingAndWallBlockItem(standing, wall, Direction.DOWN, blockItem(name)));
}

private static DisguiseBlock regDisguise(String name, UnaryOperator<BlockBehaviour.Properties> settings) {
        return regDisguise(name, settings, DisguiseBlock::new);
    }

    private static <T extends DisguiseBlock> T regDisguise(String name, UnaryOperator<BlockBehaviour.Properties> settings, Function<BlockBehaviour.Properties, T> function) {
        return regBlockOnly(name, properties -> function.apply(settings.apply(properties)
                .lightLevel(state -> state.getValue(DisguiseBlock.LIGHT))
                .noLootTable()
                .pushReaction(PushReaction.IMMOVEABLE)));
    }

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
