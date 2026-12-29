package com.matibi.potionsnrituals.datagen;

import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.potion.ModPotions;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.BrewingProvider;
import net.minecraft.data.recipes.BrewingRecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.packs.VanillaBrewingProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.BrewingRecipe;
import net.minecraft.world.item.crafting.PotionIngredient;

import java.util.HashSet;
import java.util.Set;

/**
 * Recettes d'alambic du mod. Depuis la 26.3, l'alambic est piloté par des recettes (données) :
 * chaque mélange est généré pour les potions, jetables, persistantes et cassables, avec les transformations de contenant.
 * Un mélange du mod qui reprend la même entrée qu'un mélange vanilla le remplace (ex. Larme de Ghast).
 */
public class ModBrewingProvider extends BrewingProvider {
    private record Brew(Holder<Potion> input, Item reagent) {}

    private final Set<Brew> modBrews = new HashSet<>();
    private final RecipeOutput output;

    public ModBrewingProvider(RecipeOutput output) {
        super(output);
        this.output = output;
    }

    @Override
    protected void addContainers() {
        addContainer(Items.POTION);
        addContainer(Items.SPLASH_POTION);
        addContainer(Items.LINGERING_POTION);
        addContainer(ModItems.BREAKABLE_POTION);
    }

    @Override
    protected void addContainerTransformations() {
        addContainerTransformation(Items.POTION, Items.GUNPOWDER, Items.SPLASH_POTION);
        addContainerTransformation(Items.SPLASH_POTION, Items.DRAGON_BREATH, Items.LINGERING_POTION);
    }

    @Override
    protected void buildMixes() {
        for (ModPotions.Mix mix : ModPotions.mixes()) {
            modBrews.add(new Brew(mix.from(), mix.ingredient()));
            buildMix(mix.from(), mix.ingredient(), mix.to());
        }
        new BreakableVanillaMixes().buildRecipes();
        // Depuis une fiole vide : la Potion étrange et l'éclat d'écho donnent déjà la Résonance.
        output.accept(ResourceKey.create(Registries.RECIPE, ModUtils.id("brewing/echo_bottle")), new BrewingRecipe(
                PotionIngredient.of(Items.GLASS_BOTTLE), PotionIngredient.of(Items.ECHO_SHARD), new ItemStackTemplate(ModItems.ECHO_BOTTLE)), null);
    }

    /** Toute potion enregistrée a sa version cassable, même sans recette dans le mod. */
    @Override
    protected void buildTransformations() {
        super.buildTransformations();
        for (Potion potion : BuiltInRegistries.POTION)
            save(BrewingRecipeBuilder.brewingContainerTransform(Items.SPLASH_POTION, BuiltInRegistries.POTION.wrapAsHolder(potion),
                    Items.AMETHYST_SHARD, ModItems.BREAKABLE_POTION));
    }

    /** Les mélanges vanilla n'existent que pour les trois contenants vanilla : on les ajoute pour la cassable. */
    private class BreakableVanillaMixes extends VanillaBrewingProvider {
        private BreakableVanillaMixes() {
            super(ModBrewingProvider.this.output);
        }

        @Override
        protected void addContainers() {
            addContainer(ModItems.BREAKABLE_POTION);
        }

        @Override
        protected void addContainerTransformations() {}

        @Override
        protected void buildMix(Holder<Potion> input, Item reagent, Holder<Potion> result) {
            if (!modBrews.contains(new Brew(input, reagent))) super.buildMix(input, reagent, result);
        }
    }
}
