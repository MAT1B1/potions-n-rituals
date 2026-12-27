package com.matibi.potionsnrituals.recipe;

import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.util.CombinationUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.item.Item;
import org.jspecify.annotations.NonNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CombinationRecipe extends CustomRecipe {

    public static final MapCodec<CombinationRecipe> MAP_CODEC = MapCodec.unit(new CombinationRecipe());
    public static final StreamCodec<RegistryFriendlyByteBuf, CombinationRecipe> STREAM_CODEC = StreamCodec.unit(new CombinationRecipe());
    public static final RecipeSerializer<CombinationRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, @NonNull Level level) {
        int validPotionCount = 0;
        Item basePotionItem = null;

        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (!stack.isEmpty()) {
                if (!isPotionItem(stack)) return false;

                PotionContents component = stack.get(DataComponents.POTION_CONTENTS);
                if (component == null || !component.hasEffects() || stack.getItem() == ModItems.ALCHEMICAL_STONE)
                    return false;

                if (basePotionItem == null) basePotionItem = stack.getItem();
                else if (stack.getItem() != basePotionItem) return false;

                validPotionCount++;
            }
        }
        if (validPotionCount < 2) return false;
        List<CombinationUtils.Portion> portions = portions(input);
        // Des potions identiques ne font que s'empiler : inutile si la pile ne peut pas les contenir.
        if (CombinationUtils.areIdentical(portions)) return validPotionCount <= new ItemStack(basePotionItem).getMaxStackSize();
        return CombinationUtils.canMix(portions);
    }

    private boolean isPotionItem(ItemStack stack) {
        return stack.is(Items.POTION)
                || stack.is(Items.SPLASH_POTION)
                || stack.is(Items.LINGERING_POTION) || stack.is(ModItems.BREAKABLE_POTION)
                || stack.is(ModItems.ALCHEMICAL_STONE);
    }

    private static List<CombinationUtils.Portion> portions(CraftingInput input) {
        List<CombinationUtils.Portion> portions = new ArrayList<>();
        for (int slot = 0; slot < input.size(); slot++) {
            PotionContents contents = input.getItem(slot).get(DataComponents.POTION_CONTENTS);
            if (contents != null) portions.add(CombinationUtils.Portion.of(contents, 1));
        }
        return portions;
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        List<CombinationUtils.Portion> portions = portions(input);
        ItemStack first = ItemStack.EMPTY;
        for (int slot = 0; slot < input.size() && first.isEmpty(); slot++)
            if (isPotionItem(input.getItem(slot))) first = input.getItem(slot);
        if (first.isEmpty() || portions.isEmpty()) return ItemStack.EMPTY;
        if (CombinationUtils.areIdentical(portions)) return first.copyWithCount(portions.size());

        CombinationUtils.Portion mixture = CombinationUtils.mix(portions);
        ItemStack result = new ItemStack(first.getItem());
        result.setCount(Math.min(mixture.doses(), result.getMaxStackSize()));
        result.set(DataComponents.POTION_CONTENTS, new PotionContents(
                Optional.empty(), Optional.empty(), mixture.effects(), Optional.of("mixed")));
        return result;
    }

    /** Les fioles qui ne tiennent pas dans la pile obtenue (les cassables ne s'empilent pas) restent dans la grille. */
    @Override
    public @NonNull NonNullList<ItemStack> getRemainingItems(@NonNull CraftingInput input) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        ItemStack result = assemble(input);
        if (result.isEmpty()) return remaining;

        int left = CombinationUtils.mix(portions(input)).doses() - result.getCount();
        for (int slot = 0; slot < input.size() && left > 0; slot++) {
            if (input.getItem(slot).isEmpty()) continue;
            ItemStack kept = result.copyWithCount(Math.min(left, result.getMaxStackSize()));
            left -= kept.getCount();
            remaining.set(slot, kept);
        }
        return remaining;
    }

    @Override
    public @NonNull RecipeSerializer<CombinationRecipe> getSerializer() {
        return SERIALIZER;
    }
}