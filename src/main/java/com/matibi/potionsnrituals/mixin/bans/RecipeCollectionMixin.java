package com.matibi.potionsnrituals.mixin.bans;

import com.matibi.potionsnrituals.config.Bans;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.function.Predicate;

/** Le livre de recettes ne propose pas ce qui est interdit. */
@Mixin(RecipeCollection.class)
public abstract class RecipeCollectionMixin {

    @ModifyVariable(method = "selectRecipes", at = @At("HEAD"), argsOnly = true)
    private Predicate<RecipeDisplay> onlyAllowed(Predicate<RecipeDisplay> selector) {
        var level = Minecraft.getInstance().level;
        if (Bans.allowsEverything() || level == null) return selector;
        return selector.and(display -> !Bans.isUnobtainable(display.result().resolveForFirstStack(SlotDisplayContext.fromLevel(level))));
    }
}
