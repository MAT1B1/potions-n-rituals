package com.matibi.potionsnrituals.mixin.bans;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.matibi.potionsnrituals.config.Bans;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

/** Établi, fourneau et alambic : une recette qui donne un objet interdit n'existe plus. */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {

    @ModifyReturnValue(method = {
            "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;)Ljava/util/Optional;",
            "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;"
    }, at = @At("RETURN"))
    private <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> withoutBanned(
            Optional<RecipeHolder<T>> found, @Local(argsOnly = true) RecipeInput input) {
        if (found.isEmpty() || Bans.allowsEverything()) return found;
        @SuppressWarnings("unchecked") I typed = (I) input;
        return Bans.isUnobtainable(found.get().value().assemble(typed)) ? Optional.empty() : found;
    }
}
