package com.matibi.potionsnrituals.datagen;

import com.matibi.potionsnrituals.potion.ModPotions;
import net.minecraft.data.recipes.BrewingProvider;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.Items;

/**
 * Recettes d'alambic du mod. Depuis la 26.3, l'alambic est piloté par des recettes (données) :
 * chaque mélange est généré pour les potions, jetables et persistantes, avec les transformations de contenant.
 * Un mélange du mod qui reprend la même entrée qu'un mélange vanilla le remplace (ex. Larme de Ghast).
 */
public class ModBrewingProvider extends BrewingProvider {

    public ModBrewingProvider(RecipeOutput output) {
        super(output);
    }

    @Override
    protected void addContainers() {
        addContainer(Items.POTION);
        addContainer(Items.SPLASH_POTION);
        addContainer(Items.LINGERING_POTION);
    }

    @Override
    protected void addContainerTransformations() {
        addContainerTransformation(Items.POTION, Items.GUNPOWDER, Items.SPLASH_POTION);
        addContainerTransformation(Items.SPLASH_POTION, Items.DRAGON_BREATH, Items.LINGERING_POTION);
    }

    @Override
    protected void buildMixes() {
        for (ModPotions.Mix mix : ModPotions.mixes())
            buildMix(mix.from(), mix.ingredient(), mix.to());
    }
}
