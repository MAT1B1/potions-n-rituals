package com.matibi.potionsnrituals.recipe;

import com.matibi.potionsnrituals.config.Bans;
import com.matibi.potionsnrituals.datacomponent.ModDataComponents;
import com.matibi.potionsnrituals.item.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.NonNull;

import java.util.List;
import java.util.UUID;

/**
 * Clou Alchimique + n'importe quel objet (ou bloc) = Horcruxe.
 * Le propriétaire est enregistré quand le résultat est retiré de l'établi (voir {@code HorcruxCraftMixin}).
 */
public class HorcruxBindRecipe extends CustomRecipe {

    public static final MapCodec<HorcruxBindRecipe> MAP_CODEC = MapCodec.unit(new HorcruxBindRecipe());
    public static final StreamCodec<RegistryFriendlyByteBuf, HorcruxBindRecipe> STREAM_CODEC = StreamCodec.unit(new HorcruxBindRecipe());
    public static final RecipeSerializer<HorcruxBindRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    @Override
    public boolean matches(CraftingInput input, @NonNull Level level) {
        int nails = 0;
        ItemStack target = ItemStack.EMPTY;

        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty()) continue;

            if (stack.is(ModItems.ALCHEMICAL_NAIL)) {
                nails++;
            } else {
                if (!target.isEmpty()) return false;
                target = stack;
            }
        }

        return nails == 1 && !Bans.isItemBanned(ModItems.ALCHEMICAL_NAIL)
                && !target.isEmpty()
                && target.get(ModDataComponents.HORCRUX_ID) == null;
    }

    @Override
    public @NonNull ItemStack assemble(CraftingInput input) {
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack stack = input.getItem(slot);
            if (stack.isEmpty() || stack.is(ModItems.ALCHEMICAL_NAIL)) continue;

            ItemStack result = stack.copyWithCount(1);
            result.set(ModDataComponents.HORCRUX_ID, UUID.randomUUID());
            result.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            result.set(DataComponents.LORE, new ItemLore(List.of(
                    Component.translatable("tooltip.potions-n-rituals.horcrux").withStyle(s -> s.withItalic(false))
            ), List.of()));
            return result;
        }
        return ItemStack.EMPTY;
    }

    @Override
    public @NonNull RecipeSerializer<HorcruxBindRecipe> getSerializer() {
        return SERIALIZER;
    }
}
