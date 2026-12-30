package com.matibi.potionsnrituals.datagen;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.WeatheringCopper.WeatherState;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.data.models.model.TextureMapping;
import com.matibi.potionsnrituals.block.custom.flame.UnlitCopperLanternBlock;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.block.custom.BloodTrailBlock;
import com.matibi.potionsnrituals.block.custom.MiasmaticResidueBlock;
import com.matibi.potionsnrituals.block.custom.StalagmiteBlock;
import com.matibi.potionsnrituals.block.custom.cauldron.BrewingCauldronBlock;
import com.matibi.potionsnrituals.block.custom.pedestal.PedestalBlock;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.ModItemTintSources;
import com.matibi.potionsnrituals.util.ModUtils;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.math.Quadrant;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.blockstates.ConditionBuilder;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.renderer.block.dispatch.VariantMutator;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;

public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(@NonNull BlockModelGenerators gen) {
        generateBlockNItem(gen, ModBlocks.BAG_WALL);
        generateBlockNItem(gen, ModBlocks.BAG_EXIT);
        generatePedestalModel(gen);
        generateCauldronModel(gen);
        generateBloodTrailModel(gen);
        generateResidueModel(gen);
        generateStalagmiteModel(gen);
        generateUnlitTorchModels(gen, ModBlocks.TORCH_STICK, ModBlocks.TORCH_STICK_WALL);
        generateUnlitTorchModels(gen, ModBlocks.UNLIT_TORCH, ModBlocks.UNLIT_WALL_TORCH);
        gen.createLantern(ModBlocks.UNLIT_LANTERN);
        generateUnlitCopperLanternModels(gen);
        // Invisibles : un modèle vide suffit, sans aucune texture. Les blocs déguisés prennent celui de leur original : voir DisguiseModel.
        List<Block> unseenBlocks = new ArrayList<>(ModBlocks.DISGUISES);
        unseenBlocks.addAll(List.of(ModBlocks.STONE_GLOW, ModBlocks.SPECTRAL));
        for (Block unseen : unseenBlocks)
            gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(unseen, BlockModelGenerators.plainVariant(Identifier.withDefaultNamespace("block/air"))));
    }

    private void generateBlockNItem(BlockModelGenerators gen, Block block) {
        gen.createTrivialCube(block);
        if (block.asItem() != Items.AIR)
            gen.registerSimpleItemModel(block, ModelLocationUtils.getModelLocation(block));
    }

    private void generatePedestalModel(BlockModelGenerators gen) {
        Identifier pedestalModel = ModelLocationUtils.getModelLocation(ModBlocks.PEDESTAL);
        Identifier pedestalFireModel = createPedestalFireModel(gen);

        gen.blockStateOutput.accept(
                MultiPartGenerator.multiPart(ModBlocks.PEDESTAL)
                        .with(BlockModelGenerators.plainVariant(pedestalModel))
                        .with(new ConditionBuilder().term(PedestalBlock.LIT, true),
                                BlockModelGenerators.plainVariant(pedestalFireModel))
        );
    }

    private void generateCauldronModel(BlockModelGenerators gen) {
        gen.blockStateOutput.accept(
                MultiVariantGenerator.dispatch(ModBlocks.BREWING_CAULDRON)
                        .with(PropertyDispatch.initial(BrewingCauldronBlock.LEVEL)
                                .select(0, BlockModelGenerators.plainVariant(
                                        ModelLocationUtils.getModelLocation(Blocks.CAULDRON)))
                                .select(1, BlockModelGenerators.plainVariant(
                                        ModelLocationUtils.getModelLocation(Blocks.WATER_CAULDRON, "_level1")))
                                .select(2, BlockModelGenerators.plainVariant(
                                        ModelLocationUtils.getModelLocation(Blocks.WATER_CAULDRON, "_level2")))
                                .select(3, BlockModelGenerators.plainVariant(
                                        ModelLocationUtils.getModelLocation(Blocks.WATER_CAULDRON, "_full")))
                        )
        );
    }

    private void genVariant(MultiPartGenerator bloodMultipart, Identifier model,
                            boolean north, boolean east, boolean south, boolean west, VariantMutator rotation) {
        var variant = BlockModelGenerators.plainVariant(model);
        if (rotation != null)
            variant = variant.with(rotation);

        bloodMultipart.with(new ConditionBuilder()
                        .term(BloodTrailBlock.NORTH, north)
                        .term(BloodTrailBlock.EAST, east)
                        .term(BloodTrailBlock.SOUTH, south)
                        .term(BloodTrailBlock.WEST, west),
                variant);
    }

    // Méthode utilitaire sans rotation
    private void genVariant(MultiPartGenerator bloodMultipart, Identifier model,
                            boolean north, boolean east, boolean south, boolean west) {
        genVariant(bloodMultipart, model, north, east, south, west, null);
    }

    private void generateBloodTrailModel(BlockModelGenerators gen) {
        Identifier bloodBaseModelId = createBloodBaseModel(gen);

        Identifier puddleModel = createBloodTextureModel(gen, "blood_puddle", bloodBaseModelId);
        Identifier trailModel = createBloodTextureModel(gen, "blood_trail", bloodBaseModelId);
        Identifier curveModel = createBloodTextureModel(gen, "blood_curve", bloodBaseModelId);
        Identifier crossModel = createBloodTextureModel(gen, "blood_cross", bloodBaseModelId);

        MultiPartGenerator bloodMultipart = MultiPartGenerator.multiPart(ModBlocks.BLOOD_TRAIL);

        // --- SANS CONNEXION (FLAQUE) ---
        genVariant(bloodMultipart, puddleModel, false, false, false, false);

        // --- LIGNES DROITES (TRAIL) ---
        genVariant(bloodMultipart, trailModel, true, false, false, false, VariantMutator.Y_ROT.withValue(Quadrant.R90));
        genVariant(bloodMultipart, trailModel, false, false, true, false, VariantMutator.Y_ROT.withValue(Quadrant.R90));
        genVariant(bloodMultipart, trailModel, true, false, true, false, VariantMutator.Y_ROT.withValue(Quadrant.R90));
        genVariant(bloodMultipart, trailModel, false, true, false, false);
        genVariant(bloodMultipart, trailModel, false, false, false, true);
        genVariant(bloodMultipart, trailModel, false, true, false, true);

        // --- VIRAGES (CURVE) ---
        genVariant(bloodMultipart, curveModel, true, true, false, false, VariantMutator.Y_ROT.withValue(Quadrant.R270));
        genVariant(bloodMultipart, curveModel, false, true, true, false);
        genVariant(bloodMultipart, curveModel, false, false, true, true, VariantMutator.Y_ROT.withValue(Quadrant.R90));
        genVariant(bloodMultipart, curveModel, true, false, false, true, VariantMutator.Y_ROT.withValue(Quadrant.R180));

        // --- INTERSECTIONS (CROSS) ---
        genVariant(bloodMultipart, crossModel, false, true, true, true);
        genVariant(bloodMultipart, crossModel, true, false, true, true);
        genVariant(bloodMultipart, crossModel, true, true, false, true);
        genVariant(bloodMultipart, crossModel, true, true, true, false);
        genVariant(bloodMultipart, crossModel, true, true, true, true);

        gen.blockStateOutput.accept(bloodMultipart);
    }

    /** Les modèles vanilla de la stalagmite. */
    private void generateStalagmiteModel(BlockModelGenerators gen) {
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.STALAGMITE)
                .with(PropertyDispatch.initial(StalagmiteBlock.TIP).generate(tip -> BlockModelGenerators.plainVariant(
                        ModelLocationUtils.getModelLocation(Blocks.POINTED_DRIPSTONE, tip ? "_up_tip" : "_up_frustum")))));
    }

    /** Un modèle par nombre de couches, comme la neige. Pas de rotation : les vagues de la texture se suivent d'un dépôt à l'autre. */
    private void generateResidueModel(BlockModelGenerators gen) {
        gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.MIASMATIC_RESIDUE)
                .with(PropertyDispatch.initial(MiasmaticResidueBlock.LAYERS).generate(layers ->
                        BlockModelGenerators.plainVariant(createResidueModel(gen, MiasmaticResidueBlock.height(layers))))));
    }

    private Identifier createResidueModel(BlockModelGenerators gen, int height) {
        Identifier modelId = ModUtils.id("block/miasmatic_residue_height" + height);
        gen.modelOutput.accept(modelId, () -> {
            String texture = ModUtils.id("block/miasmatic_residue").toString();
            JsonObject textures = new JsonObject();
            textures.addProperty("particle", texture);
            textures.addProperty("texture", texture);

            JsonObject faces = new JsonObject();
            faces.add("up", createFace(0.0F, null));
            faces.add("down", createFace(0.0F, "down"));
            for (String side : List.of("north", "south", "west", "east"))
                faces.add(side, createFace(16.0F - height, side));

            JsonObject element = new JsonObject();
            element.add("from", createVector(0.0F, 0.0F, 0.0F));
            element.add("to", createVector(16.0F, height, 16.0F));
            element.add("faces", faces);
            JsonArray elements = new JsonArray();
            elements.add(element);

            JsonObject model = new JsonObject();
            model.addProperty("parent", "minecraft:block/thin_block");
            model.add("textures", textures);
            model.add("elements", elements);
            return model;
        });
        return modelId;
    }

    /** Face texturée du bas de l'image jusqu'à {@code top}. */
    private JsonObject createFace(float top, String cullface) {
        JsonObject face = new JsonObject();
        face.add("uv", createVector(0.0F, top, 16.0F, 16.0F));
        face.addProperty("texture", "#texture");
        if (cullface != null) face.addProperty("cullface", cullface);
        return face;
    }

    private Identifier createBloodBaseModel(BlockModelGenerators gen) {
        Identifier modelId = ModUtils.id("block/blood_base");
        gen.modelOutput.accept(modelId, () -> {
            JsonObject model = new JsonObject();
            model.addProperty("ambientocclusion", false);

            JsonArray elements = new JsonArray();
            JsonObject element = new JsonObject();
            element.add("from", createVector(0.0F, 0.1F, 0.0F));
            element.add("to", createVector(16.0F, 0.1F, 16.0F));

            JsonObject faces = new JsonObject();

            JsonObject upFace = new JsonObject();
            upFace.add("uv", createVector(0.0F, 0.0F, 16.0F, 16.0F));
            upFace.addProperty("texture", "#texture");
            faces.add("up", upFace);

            JsonObject downFace = new JsonObject();
            downFace.add("uv", createVector(0.0F, 0.0F, 16.0F, 16.0F));
            downFace.addProperty("texture", "#texture");
            faces.add("down", downFace);

            element.add("faces", faces);
            elements.add(element);

            model.add("elements", elements);
            return model;
        });
        return modelId;
    }

    private Identifier createBloodTextureModel(BlockModelGenerators gen, String name, Identifier baseModelId) {
        Identifier modelId = ModUtils.id("block/" + name);
        gen.modelOutput.accept(modelId, () -> {
            JsonObject model = new JsonObject();
            model.addProperty("parent", baseModelId.toString());

            JsonObject textures = new JsonObject();
            textures.addProperty("particle", ModUtils.id("block/" + name).toString());
            textures.addProperty("texture", ModUtils.id("block/" + name).toString());
            model.add("textures", textures);

            return model;
        });
        return modelId;
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {
        List<Item> items = List.of(
                ModItems.CLAW,
                ModItems.BAT_WING,
                ModItems.WITCH_S_FINGER,
                ModItems.ZOMBIE_BRAIN,
                ModItems.ZOMBIE_LUNG,
                ModItems.POISONOUS_BEETROOT,
                ModItems.POISONOUS_CARROT,
                ModItems.MATERIA_PRIMA,
                ModItems.CHARGED_COPPER,
                ModItems.OXYDATION,
                ModItems.BLOOD_BAG,
                ModItems.SULFUR_BALL,
                ModItems.MERCURY_BALL,
                ModItems.SALT,
                ModItems.BASIC_GUIDE,
                ModItems.NIGREDO_GUIDE,
                ModItems.ALBEDO_GUIDE,
                ModItems.CITRINITAS_GUIDE,
                ModItems.RUBEDO_GUIDE,
                ModItems.TALISMAN,
                ModItems.ALCHEMICAL_BAG,
                ModItems.NETHER_SEAL_BREAKER,
                ModItems.TALISMAN_CHARGED,
                ModItems.SPIRIT_MIRROR,
                ModItems.DECOY,
                ModItems.GAUNTLET,
                ModItems.RING,
                ModItems.CLOAK,
                ModItems.PHOENIX_QUILL,
                ModItems.LOCK,
                ModItems.KEY,
                ModItems.CAPTURE_SPHERE,
                ModItems.ALCHEMICAL_NAIL,
                ModItems.ALCHEMIST_ASHES,
                ModItems.PHILOSOPHERS_STONE,
                ModItems.YOUNG_BLOOD_BAG,
                ModItems.MIASMATIC_BUCKET,
                ModItems.ECHO_BOTTLE
        );

        items.forEach(item -> gen.generateFlatItem(item, ModelTemplates.FLAT_ITEM));

        gen.generateItemWithTintedOverlay(ModItems.ALCHEMICAL_STONE, new ModItemTintSources.TintItemColor(0xFFFFFFFF));
        gen.generateItemWithTintedOverlay(ModItems.SYRINGE, new ModItemTintSources.TintItemColor(0xFFFFFFFF));

        gen.itemModelOutput.accept(ModItems.BREAKABLE_POTION, ItemModelUtils.tintedModel(
                gen.generateLayeredItem(ModelLocationUtils.getModelLocation(ModItems.BREAKABLE_POTION),
                        new Material(Identifier.withDefaultNamespace("item/potion_overlay")), new Material(ModUtils.id("item/breakable_potion"))),
                new ModItemTintSources.TintItemColor(0xFFFFFFFF)));

        Identifier modelTarget = ModUtils.id("item/potion");
        Identifier idOverlay = ModUtils.id("item/potion_overlay");
        Identifier idBouteille = ModUtils.id("item/potion");
        Material layer0 = new Material(idOverlay);
        Material layer1 = new Material(idBouteille);
        gen.generateLayeredItem(modelTarget, layer0, layer1);
    }

private static void generateUnlitTorchModels(BlockModelGenerators gen, Block standing, Block wall) {
    TextureMapping texture = TextureMapping.torch(standing);
    gen.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(standing,
            BlockModelGenerators.plainVariant(ModelTemplates.TORCH_UNLIT.create(standing, texture, gen.modelOutput))));
    gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(wall,
            BlockModelGenerators.plainVariant(ModelTemplates.WALL_TORCH_UNLIT.create(wall, texture, gen.modelOutput)))
            .with(BlockModelGenerators.ROTATION_TORCH));
    gen.registerSimpleFlatItemModel(standing);
}

/** Une image par oxydation, pour le bloc comme pour l'objet ; la cire ne se voit pas. */
private static void generateUnlitCopperLanternModels(BlockModelGenerators gen) {
    Map<WeatherState, ItemModel.Unbaked> items = new EnumMap<>(WeatherState.class);
    for (WeatherState state : WeatherState.values()) {
        String name = unlitCopperLantern(state);
        TextureMapping texture = new TextureMapping().put(TextureSlot.LANTERN, new Material(ModUtils.id("block/" + name)));
        ModelTemplates.LANTERN.create(ModUtils.id("block/" + name), texture, gen.modelOutput);
        ModelTemplates.HANGING_LANTERN.create(ModUtils.id("block/" + name + "_hanging"), texture, gen.modelOutput);
        Identifier item = ModUtils.id("item/" + name);
        items.put(state, ItemModelUtils.plainModel(ModelTemplates.FLAT_ITEM.create(item, TextureMapping.layer0(new Material(item)), gen.modelOutput)));
    }
    gen.blockStateOutput.accept(MultiVariantGenerator.dispatch(ModBlocks.UNLIT_COPPER_LANTERN)
            .with(PropertyDispatch.initial(BlockStateProperties.HANGING, UnlitCopperLanternBlock.OXIDATION).generate((hanging, state) ->
                    BlockModelGenerators.plainVariant(ModUtils.id("block/" + unlitCopperLantern(state) + (hanging ? "_hanging" : ""))))));
    gen.itemModelOutput.accept(ModBlocks.UNLIT_COPPER_LANTERN.asItem(),
            ItemModelUtils.selectBlockItemProperty(UnlitCopperLanternBlock.OXIDATION, items.get(WeatherState.UNAFFECTED), items));
}

private static String unlitCopperLantern(WeatherState state) {
    return "unlit_" + (state == WeatherState.UNAFFECTED ? "" : state.getSerializedName() + "_") + "copper_lantern";
}

private static Identifier createPedestalFireModel(BlockModelGenerators gen) {
        Identifier modelId = ModUtils.id("block/pedestal_fire");
        gen.modelOutput.accept(modelId, () -> {
            JsonObject model = new JsonObject();
            model.addProperty("ambientocclusion", false);
            model.addProperty("render_type", "cutout");

            JsonObject textures = new JsonObject();
            textures.addProperty("particle", "minecraft:block/fire_0");
            textures.addProperty("fire", "minecraft:block/fire_0");
            model.add("textures", textures);

            JsonArray elements = new JsonArray();

            // --- STRUCTURE EN 4 COTÉS ---

            elements.add(createFirePlane(
                    createVector(2.0F, 13.0F, 4.0F),
                    createVector(14.0F, 24.0F, 4.0F),
                    "north", "south"
            ));

            elements.add(createFirePlane(
                    createVector(2.0F, 13.0F, 12.0F),
                    createVector(14.0F, 24.0F, 12.0F),
                    "north", "south"
            ));

            elements.add(createFirePlane(
                    createVector(4.0F, 13.0F, 2.0F),
                    createVector(4.0F, 24.0F, 14.0F),
                    "east", "west"
            ));

            elements.add(createFirePlane(
                    createVector(12.0F, 13.0F, 2.0F),
                    createVector(12.0F, 24.0F, 14.0F),
                    "east", "west"
            ));

            model.add("elements", elements);

            return model;
        });
        return modelId;
    }

    private static JsonObject createFirePlane(JsonArray from, JsonArray to, String firstFace, String secondFace) {
        JsonObject element = new JsonObject();
        element.add("from", from);
        element.add("to", to);
        element.addProperty("shade", false);

        JsonObject faces = new JsonObject();
        faces.add(firstFace, createFireFace());
        faces.add(secondFace, createFireFace());
        element.add("faces", faces);

        return element;
    }

    private static JsonObject createFireFace() {
        JsonObject face = new JsonObject();
        face.add("uv", createVector(0.0F, 0.0F, 16.0F, 16.0F));
        face.addProperty("texture", "#fire");
        return face;
    }

    private static JsonArray createVector(float... values) {
        JsonArray vector = new JsonArray();
        for (float value : values)
            vector.add(value);
        return vector;
    }
}