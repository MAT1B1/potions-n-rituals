package com.matibi.potionsnrituals.book;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.List;

public sealed interface BookPage permits
        BookPage.EmptyPage,
        BookPage.ImagePage,
        BookPage.RecipePage,
        BookPage.SealedPage,
        BookPage.SidedPage,
        BookPage.TextPage
{
    @Nullable String id();
    @Nullable Component title();

    /** Impose la page de gauche : si elle tombait à droite, une page vide est laissée avant. */
    default BookPage onLeftSide() {
        return new SidedPage(this, Side.LEFT);
    }

    /** Impose la page de droite : si elle tombait à gauche, une page vide est laissée avant. */
    default BookPage onRightSide() {
        return new SidedPage(this, Side.RIGHT);
    }

    enum Side {
        LEFT,
        RIGHT;

        /** Dans une double page, l'index pair est à gauche. */
        public boolean accepts(int pageIndex) {
            return (pageIndex % 2 == 0) == (this == LEFT);
        }
    }

    /** Page dont le côté est imposé. CustomBookScreen la remplace par son contenu au moment de répartir les pages. */
    record SidedPage(BookPage page, Side side) implements BookPage {
        public SidedPage {
            // Le dernier côté demandé l'emporte.
            if (page instanceof SidedPage sided) page = sided.page();
        }

        @Override
        public @Nullable String id() {
            return page.id();
        }

        @Override
        public @Nullable Component title() {
            return page.title();
        }
    }

    /** Page que le joueur ne peut pas encore lire. CustomBookScreen la montre en runes. */
    record SealedPage(BookPage page) implements BookPage {
        @Override
        public @Nullable String id() {
            return page.id();
        }

        @Override
        public @Nullable Component title() {
            return page.title();
        }
    }

    record TextPage(
            @Nullable String id,
            @Nullable Component title,
            @Nullable Component bodyText
    ) implements BookPage {}

    record ImagePage(
            @Nullable String id,
            @Nullable Component title,
            List<Image> images,
            @Nullable Component bodyText
    ) implements BookPage {
        public ImagePage {
            if (images == null) images = List.of();
            images = List.copyOf(images);
        }
    }

    record EmptyPage(String id) implements BookPage {

        public EmptyPage() {
            this("blank_" + System.nanoTime());
        }

        @Override
        public @Nullable Component title() {
            return null;
        }
    }

    record RecipePage(
            @Nullable String id,
            @Nullable Component title,
            Recipe recipe,
            @Nullable Component bodyText
    ) implements BookPage {}

    // --- Sous-Records utilitaires (Images et Recettes) ---
    record Image(@Nullable Identifier texture, @Nullable ItemStack itemStack, @Nullable BlockState blockState, int width, int height, @Nullable String caption, int bgColor) {

        public static Image fromItem(ItemStack stack) {
            return new Image(null, stack, null, 64, 64, null, 0x00000000);
        }

        public static Image compound(Identifier bgTexture, ItemStack stack) {
            return new Image(bgTexture, stack, null, 64, 64, null, 0x00000000);
        }

        public static Image fromTexture(Identifier texture) {
            return new Image(texture, null, null, 64, 64, null, 0x00000000);
        }

        public static Image fromBlockState(BlockState state) {
            return new Image(null, null, state, 64, 64, null, 0x00000000);
        }

        public static Image fromItem(ItemStack stack, int width, int height, @Nullable String caption, int bgColor) {
            return new Image(null, stack, null, width, height, caption, bgColor);
        }

        public static Image compound(Identifier bgTexture, ItemStack stack, int width, int height, @Nullable String caption, int bgColor) {
            return new Image(bgTexture, stack, null, width, height, caption, bgColor);
        }

        public static Image fromTexture(Identifier texture, int width, int height, @Nullable String caption, int bgColor) {
            return new Image(texture, null, null, width, height, caption, bgColor);
        }

        public static Image fromBlockState(BlockState state, int width, int height, @Nullable String caption, int bgColor) {
            return new Image(null, null, state, width, height, caption, bgColor);
        }
    }

    record Recipe(Recipe.Type type, List<ItemStack> inputs, ItemStack output) {
        public enum Type {
            CRAFTING,
            FURNACE,
            BREWING
        }

        public static Recipe crafting(List<ItemStack> inputs, ItemStack output) {
            return new Recipe(Recipe.Type.CRAFTING, inputs, output);
        }

        public static Recipe furnace(ItemStack input, ItemStack output) {
            return new Recipe(Recipe.Type.FURNACE, List.of(input), output);
        }

        public static Recipe brewing(ItemStack ingredient, ItemStack potionInput, ItemStack potionOutput) {
            return new Recipe(Recipe.Type.BREWING, List.of(ingredient, potionInput), potionOutput);
        }
    }
}