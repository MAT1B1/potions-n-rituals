package com.matibi.potionsnrituals.recipe;

import com.matibi.potionsnrituals.config.ModConfig;
import com.matibi.potionsnrituals.item.ModItems;
import com.matibi.potionsnrituals.item.custom.alchemicalStone.AlchemicalStone;
import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;


public class AlchemicalStoneRecipe extends CustomRecipe {

    private static final int STONES = 8;

    /** Pierres chargées par une potion ou par un niveau de chaudron. */
    public static int charged(PotionContents contents) {
        return ModUtils.amount(ModConfig.get().stones_per_level, contents, STONES);
    }

    public static final MapCodec<AlchemicalStoneRecipe> MAP_CODEC =
            MapCodec.unit(new AlchemicalStoneRecipe());

    public static final StreamCodec<RegistryFriendlyByteBuf, AlchemicalStoneRecipe> STREAM_CODEC =
            StreamCodec.unit(new AlchemicalStoneRecipe());

    public static final RecipeSerializer<AlchemicalStoneRecipe> SERIALIZER =
            new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, @NonNull Level level) {
        if (input.width() == 3 && input.height() == 3 && input.ingredientCount() == 9) {
            for (int i = 0; i < input.height(); i++) {
                for (int j = 0; j < input.width(); j++) {
                    ItemStack stack = input.getItem(j + i * input.width());
                    if (stack.isEmpty()) return false;
                    if (j == 1 && i == 1) {
                        if (!stack.is(Items.POTION)) return false;
                        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
                        if (contents == null || !contents.hasEffects() || charged(contents) == 0) return false;
                    } else if (!stack.is(ModItems.ALCHEMICAL_STONE)) return false;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        ItemStack center = input.getItem(1 + input.width());
        if (!center.is(Items.POTION)) return ItemStack.EMPTY;
        PotionContents contents = center.get(DataComponents.POTION_CONTENTS);
        if (contents == null) return ItemStack.EMPTY;
        ItemStack result = AlchemicalStone.getItemStack(contents, charged(contents));
        result.limitSize(result.getMaxStackSize());
        return result;
    }

    /** Les pierres qui ne tiennent pas dans la pile obtenue restent dans la grille, comme celles restées vides. */
    @Override
    public @NonNull NonNullList<ItemStack> getRemainingItems(@NonNull CraftingInput input) {
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        ItemStack result = assemble(input);
        if (result.isEmpty()) return remaining;

        int charged = charged(input.getItem(1 + input.width()).getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY));
        int left = charged - result.getCount(), empty = STONES - charged;
        for (int slot = 0; slot < input.size() && left + empty > 0; slot++) {
            if (!remaining.get(slot).isEmpty()) continue;
            if (left == 0) {
                remaining.set(slot, new ItemStack(ModItems.ALCHEMICAL_STONE));
                empty--;
                continue;
            }
            ItemStack kept = result.copyWithCount(Math.min(left, result.getMaxStackSize()));
            left -= kept.getCount();
            remaining.set(slot, kept);
        }
        return remaining;
    }

    @Override
    public @NonNull RecipeSerializer<AlchemicalStoneRecipe> getSerializer() {
        return SERIALIZER;
    }
}