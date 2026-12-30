package com.matibi.potionsnrituals.datagen;

import net.minecraft.tags.ItemTags;
import com.matibi.potionsnrituals.PotionsNRituals;
import com.matibi.potionsnrituals.block.ModBlocks;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.recipe.*;
import com.matibi.potionsnrituals.util.ModUtils;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.predicates.FluidPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.advancements.triggers.PlayerTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.advancements.Advancement;
import net.minecraft.data.recipes.*;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.material.Fluids;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends FabricRecipeProvider {

    public ModRecipeProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected @NonNull RecipeProvider createRecipeProvider(HolderLookup.@NonNull Provider registries,
                                                        @NonNull BootstrapContext<Recipe<?>> recipes,
                                                        @NonNull BootstrapContext<Advancement> advancements) {
        return new RecipeProvider(recipes, advancements) {
            @Override
            public void buildRecipes() {
                new ModBrewingProvider(output).buildRecipes();

                SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(Items.CINNABAR),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.MERCURY_BALL,
                        0.7F,
                        200)
                    .unlockedBy("has_cinnabar", has(Items.CINNABAR))
                    .save(output);
                SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(Items.SULFUR),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.SULFUR_BALL,
                        0.7F,
                        200)
                    .unlockedBy("has_sulfur", has(Items.SULFUR))
                    .save(output);
                SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(Items.WATER_BUCKET),
                        RecipeCategory.MISC,
                        CookingBookCategory.MISC,
                        ModItems.SALT,
                        0.35F,
                        200)
                    .unlockedBy("in_water", PlayerTrigger.TriggerInstance.located(
                        LocationPredicate.Builder.location()
                            .setFluid(FluidPredicate.Builder.fluid()
                                .of(Fluids.WATER))
                    ))
                    .save(output);

                // Sans charbon, contrairement à la torche : il reste à l'allumer.
                shaped(RecipeCategory.DECORATIONS, ModBlocks.TORCH_STICK, 4)
                        .pattern("W").pattern("S")
                        .define('W', ItemTags.WOOL)
                        .define('S', Items.STICK)
                        .unlockedBy("has_wool", has(ItemTags.WOOL))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.MATERIA_PRIMA, 8)
                        .requires(ModItems.SALT)
                        .requires(ModItems.SULFUR_BALL)
                        .requires(ModItems.MERCURY_BALL)
                        .requires(Items.WATER_BUCKET)
                        .requires(Items.LAVA_BUCKET)
                        .requires(Items.DIRT)
                        .requires(Items.GLASS_BOTTLE)
                        .requires(Items.GOLDEN_DANDELION)
                        .requires(Items.ROTTEN_FLESH)
                        .unlockedBy(getHasName(ModItems.SULFUR_BALL), has(ModItems.SULFUR_BALL))
                        .save(output);

                shaped(RecipeCategory.BREWING, ModItems.ALCHEMICAL_STONE, 8)
                        .pattern("SSS").pattern("SAS").pattern("SSS")
                        .define('A', ModItems.MATERIA_PRIMA)
                        .define('S', Items.COBBLESTONE)
                        .unlockedBy(getHasName(ModItems.MATERIA_PRIMA), has(ModItems.MATERIA_PRIMA))
                        .save(output);

                shaped(RecipeCategory.BREWING, ModItems.ALCHEMICAL_STONE, 8)
                        .pattern("SSS").pattern("SAS").pattern("SSS")
                        .define('A', Items.NETHER_WART)
                        .define('S', Items.COBBLESTONE)
                        .unlockedBy(getHasName(ModItems.MATERIA_PRIMA), has(ModItems.MATERIA_PRIMA))
                        .save(output, "alchemical_stone_from_nether_wart");

                ModBlocks.UNLIT_COPPER_LANTERN.zipUnwaxedWaxed((lantern, waxed) ->
                        shapeless(RecipeCategory.BUILDING_BLOCKS, waxed)
                                .requires(lantern)
                                .requires(Items.HONEYCOMB)
                                .group("waxed_unlit_copper_lantern")
                                .unlockedBy(getHasName(lantern), has(lantern))
                                .save(output));

                shaped(RecipeCategory.BREWING, ModItems.TALISMAN, 1)
                        .pattern(" G ").pattern("GQG").pattern(" G ")
                        .define('G', Items.GOLD_INGOT)
                        .define('Q', Items.QUARTZ)
                        .unlockedBy("has_quartz", has(Items.QUARTZ))
                        .save(output);

                shapeless(RecipeCategory.BREWING, ModItems.SYRINGE)
                        .requires(Items.GLASS_BOTTLE)
                        .requires(Items.IRON_NUGGET)
                        .unlockedBy(getHasName(Items.GLASS_BOTTLE), has(Items.GLASS_BOTTLE))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.ALCHEMICAL_NAIL, 3)
                        .requires(ModItems.PHILOSOPHERS_STONE)
                        .requires(Items.IRON_INGOT)
                        .unlockedBy(getHasName(ModItems.PHILOSOPHERS_STONE), has(ModItems.PHILOSOPHERS_STONE))
                        .save(output);

                // Le tissu prend la couleur du tapis ; un tapis rouge laisse le rouge d'origine.
                for (DyeColor dye : DyeColor.values()) {
                    boolean red = dye == DyeColor.RED;
                    DataComponentPatch cloth = red ? DataComponentPatch.EMPTY : DataComponentPatch.builder()
                            .set(DataComponents.DYED_COLOR, DyedItemColor.applyDyes((DyedItemColor) null, List.of(dye))).build();
                    CustomCraftingRecipeBuilder.customCrafting(RecipeCategory.BUILDING_BLOCKS, (commonInfo, bookInfo) ->
                                    new ShapedRecipe(commonInfo, bookInfo, ShapedRecipePattern.of(Map.of(
                                            'C', Ingredient.of(Items.CARPET.pick(dye)),
                                            'S', Ingredient.of(Items.STONE_SLAB),
                                            'W', Ingredient.of(Items.END_STONE_BRICK_WALL)), " C ", " S ", " W "),
                                            new ItemStackTemplate(ModBlocks.PEDESTAL.asItem(), cloth)))
                            .group("pedestal")
                            .unlockedBy(getHasName(Items.END_STONE), has(Items.END_STONE))
                            .save(output, "potions-n-rituals:pedestal" + (red ? "" : "_" + dye.getName()));
                }
                dyedItem(ModBlocks.PEDESTAL.asItem(), "dyed_pedestal");

                shaped(RecipeCategory.TOOLS, ModItems.ALCHEMICAL_BAG)
                        .pattern(" S ").pattern(" T ").pattern(" L ")
                        .define('S', Items.STRING)
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('L', Items.LEATHER)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.SPIRIT_MIRROR)
                        .pattern(" G ").pattern("GVG").pattern(" T ")
                        .define('G', Items.GOLD_INGOT)
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('V', Items.GLASS_PANE)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.NETHER_SEAL_BREAKER)
                        .pattern("OPO")
                        .pattern("RTB")
                        .pattern("OSO")
                        .define('O', Items.OBSIDIAN)
                        .define('P', Items.BASALT)
                        .define('S', Items.SOUL_SAND)
                        .define('R', Items.CRIMSON_STEM)
                        .define('B', Items.WARPED_STEM)
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.DECOY)
                        .pattern(" H ").pattern(" T ").pattern(" B ")
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('H', Items.SKELETON_SKULL)
                        .define('B', Items.HAY_BLOCK)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.GAUNTLET)
                        .pattern("GGG").pattern("GTG").pattern("CCC")
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('G', Items.GOLD_INGOT)
                        .define('C', Items.LEATHER)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.RING)
                        .pattern(" T ").pattern("GIG").pattern(" G ")
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('I', ModUtils.potionIngredient(Potions.INVISIBILITY))
                        .define('G', Items.GOLD_INGOT)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.CLOAK)
                        .pattern("LTL").pattern("LIL").pattern("L L")
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('I', ModUtils.potionIngredient(Potions.INVISIBILITY))
                        .define('L', Items.LEATHER)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.LOCK)
                        .pattern("III").pattern("GTG").pattern("GGG")
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('G', Items.GOLD_INGOT)
                        .define('I', Items.IRON_INGOT)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shaped(RecipeCategory.TOOLS, ModItems.CAPTURE_SPHERE)
                        .pattern("III").pattern("ITI").pattern("III")
                        .define('T', ModItems.TALISMAN_CHARGED)
                        .define('I', Items.IRON_BARS)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN_CHARGED))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.BASIC_GUIDE, 1)
                        .requires(Items.BOOK)
                        .requires(Items.DIRT)
                        .unlockedBy("has_dirt", has(Items.DIRT))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.NIGREDO_GUIDE, 1)
                        .requires(ModItems.BASIC_GUIDE)
                        .requires(ModItems.MATERIA_PRIMA)
                        .unlockedBy("has_materia_prima", has(ModItems.MATERIA_PRIMA))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.ALBEDO_GUIDE, 1)
                        .requires(ModItems.NIGREDO_GUIDE)
                        .requires(Items.POTION)
                        .unlockedBy("has_potion", has(Items.POTION))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.CITRINITAS_GUIDE, 1)
                        .requires(ModItems.ALBEDO_GUIDE)
                        .requires(ModItems.TALISMAN)
                        .unlockedBy("has_talisman", has(ModItems.TALISMAN))
                        .save(output);

                shapeless(RecipeCategory.MISC, ModItems.RUBEDO_GUIDE, 1)
                        .requires(ModItems.CITRINITAS_GUIDE)
                        .requires(ModBlocks.PEDESTAL.asItem())
                        .unlockedBy("has_pedestal", has(ModBlocks.PEDESTAL.asItem()))
                        .save(output);

                SpecialRecipeBuilder.special(FoodWithEffectRecipe::new)
                        .save(output, "potions-n-rituals:food_with_effect_recipe");
                SpecialRecipeBuilder.special(AlchemicalStoneRecipe::new)
                        .save(output, "potions-n-rituals:rune_recipe");
                SpecialRecipeBuilder.special(CombinationRecipe::new)
                        .save(output, "potions-n-rituals:combination_recipe");
                SpecialRecipeBuilder.special(ImbuedEffectRecipe::new)
                        .save(output, "potions-n-rituals:imbued_effect_recipe");
                SpecialRecipeBuilder.special(GauntletLoadRecipe::new)
                        .save(output, "potions-n-rituals:gauntlet_load_recipe");
                SpecialRecipeBuilder.special(HorcruxBindRecipe::new)
                        .save(output, "potions-n-rituals:horcrux_bind_recipe");
            }
        };
    }

    @Override
    public @NonNull String getName() {
        return PotionsNRituals.MOD_ID + " recipe";
    }
}