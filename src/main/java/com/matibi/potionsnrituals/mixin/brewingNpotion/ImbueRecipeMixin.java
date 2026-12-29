package com.matibi.potionsnrituals.mixin.brewingNpotion;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.ImbueRecipe;
import org.jspecify.annotations.NonNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** À l'établi, une potion persistante ne trempe pas plus de flèches qu'un niveau de chaudron. */
@Mixin(ImbueRecipe.class)
public abstract class ImbueRecipeMixin implements CraftingRecipe {

    @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
    private void pnr$limitArrows(CraftingInput input, CallbackInfoReturnable<ItemStack> cir) {
        ItemStack result = cir.getReturnValue();
        if (result.is(Items.TIPPED_ARROW)) result.limitSize(pnr$arrows(result));
    }

    /** Les flèches restées sèches ne sont pas perdues. */
    @Override
    public @NonNull NonNullList<ItemStack> getRemainingItems(@NonNull CraftingInput input) {
        NonNullList<ItemStack> remaining = CraftingRecipe.defaultCraftingReminder(input);
        ItemStack result = this.assemble(input);
        if (!result.is(Items.TIPPED_ARROW)) return remaining;

        int dry = input.ingredientCount() - 1 - result.getCount();
        for (int slot = 0; slot < input.size() && dry > 0; slot++) {
            if (!input.getItem(slot).is(Items.ARROW)) continue;
            remaining.set(slot, new ItemStack(Items.ARROW));
            dry--;
        }
        return remaining;
    }

    @Unique
    private static int pnr$arrows(ItemStack arrows) {
        return ModUtils.amount(ModConfig.get().arrows_per_level,
                arrows.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY), arrows.getCount());
    }
}
