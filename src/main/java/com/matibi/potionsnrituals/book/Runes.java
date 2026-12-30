package com.matibi.potionsnrituals.book;

import com.matibi.potionsnrituals.screen.CustomBookScreen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

import java.util.Random;

/** L'écriture des pages scellées, dans l'alphabet de la table d'enchantement. Une même page a toujours les mêmes runes. */
public final class Runes {
    private Runes() {}

    public static final FontDescription FONT = new FontDescription.Resource(Identifier.withDefaultNamespace("alt"));

    public static char letter(Random random) {
        return (char) ('a' + random.nextInt(26));
    }

    /** Garde les lignes et la longueur des mots, mais pas leurs lettres : cet alphabet se déchiffre. */
    public static String scramble(String text, Random random) {
        StringBuilder scrambled = new StringBuilder();
        String words = text.replaceAll("§.", "").replaceAll("[^\\p{L}\n]+", " ").replaceAll(" ?\n ?", "\n");
        for (char c : words.stripTrailing().toCharArray())
            scrambled.append(Character.isWhitespace(c) ? c : letter(random));
        return scrambled.toString();
    }

    public static MutableComponent write(String letters) {
        return Component.literal(letters).withStyle(style -> style.withFont(FONT));
    }

    public static @Nullable Component title(@Nullable String pageId, @Nullable Component title) {
        return title == null ? null : write(scramble(title.getString(), titleRandom(pageId, title)).strip());
    }

    /** Un lien du sommaire. Il prend autant de lignes que l'original : sinon les pages, donc les marque-pages, se décaleraient. */
    @Environment(EnvType.CLIENT)
    static MutableComponent link(@Nullable String pageId, String prefix, Component title) {
        int lines = lines(Component.literal(prefix).append(title));
        String letters = scramble(title.getString(), titleRandom(pageId, title)).strip();
        while (letters.length() > 1 && lines(Component.literal(prefix).append(write(letters))) > lines)
            letters = letters.substring(0, letters.length() - 1).strip();
        MutableComponent link = Component.literal(prefix).append(write(letters));
        return link.append("\n".repeat(Math.max(0, lines - lines(link))));
    }

    @Environment(EnvType.CLIENT)
    private static int lines(Component text) {
        return Minecraft.getInstance().font.split(text, CustomBookScreen.PAGE_CONTENT_WIDTH).size();
    }

    private static Random titleRandom(@Nullable String pageId, Component title) {
        return new Random((pageId + "#" + title.getString()).hashCode());
    }
}
