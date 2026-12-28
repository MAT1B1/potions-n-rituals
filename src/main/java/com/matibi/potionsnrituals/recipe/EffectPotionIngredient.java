package com.matibi.potionsnrituals.recipe;

import com.matibi.potionsnrituals.util.ModUtils;
import com.mojang.serialization.MapCodec;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import org.jspecify.annotations.NonNull;

import java.util.stream.Stream;

/** N'importe quelle potion qui a au moins un effet : ni l'eau, ni une potion étrange. */
public final class EffectPotionIngredient implements CustomIngredient {

    public static final EffectPotionIngredient INSTANCE = new EffectPotionIngredient();

    private static final CustomIngredientSerializer<EffectPotionIngredient> SERIALIZER = new CustomIngredientSerializer<>() {
        @Override
        public @NonNull Identifier getIdentifier() {
            return ModUtils.id("effect_potion");
        }

        @Override
        public @NonNull MapCodec<EffectPotionIngredient> getCodec() {
            return MapCodec.unit(INSTANCE);
        }

        @Override
        public @NonNull StreamCodec<RegistryFriendlyByteBuf, EffectPotionIngredient> getStreamCodec() {
            return StreamCodec.unit(INSTANCE);
        }
    };

    private EffectPotionIngredient() {}

    public static void register() {
        CustomIngredientSerializer.register(SERIALIZER);
    }

    @Override
    public boolean test(ItemStack stack) {
        return stack.is(Items.POTION)
                && stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY).hasEffects();
    }

    @Override
    public @NonNull Stream<Holder<Item>> items() {
        return Stream.of(Items.POTION.builtInRegistryHolder());
    }

    @Override
    public boolean requiresTesting() {
        return true;
    }

    @Override
    public @NonNull CustomIngredientSerializer<?> getSerializer() {
        return SERIALIZER;
    }
}
