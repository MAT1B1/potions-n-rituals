package com.matibi.potionsnrituals.util;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class ModItemTintSources {

    public static final MapCodec<TintItemColor> TINT_POTION_CODEC = MapCodec.unit(new TintItemColor(0xFFFFFFFF));

    public static void register() {
        Registry.register(
                BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE,
                ModUtils.id("tint_potion"),
                TINT_POTION_CODEC
        );
    }

    public record TintItemColor(int defaultColor) implements ItemTintSource {
        @Override
        public int calculate(@NonNull ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
            PotionContents contents = itemStack.get(DataComponents.POTION_CONTENTS);
            if (contents == null || contents.equals(PotionContents.EMPTY)) return defaultColor;
            return contents.getColor();
        }

        @Override
        public @NonNull MapCodec<? extends ItemTintSource> type() {
            return TINT_POTION_CODEC;
        }
    }
}