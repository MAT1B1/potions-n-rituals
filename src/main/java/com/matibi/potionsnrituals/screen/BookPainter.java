package com.matibi.potionsnrituals.screen;

import com.matibi.potionsnrituals.config.ConfigCatalog;
import com.matibi.potionsnrituals.util.ModUtils;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleConsumer;

/** Dessine une image du livre et retient, au fur et à mesure, les zones où l'on peut cliquer. */
final class BookPainter {

    static final int INK = 0xFF24170F;
    static final int SOFT = 0xFF7A6248;
    static final int RED = 0xFFA01C1C;
    static final int LINE = 0xFFC2A67C;
    static final int HIGHLIGHT = 0xFFECD9B0;
    static final int HOVER = 0xFFF5E8C9;

    private static final Identifier BOOK = ModUtils.id("textures/gui/config_book.png");
    private static final Identifier BOOKMARK = ModUtils.id("textures/gui/bookmark.png");
    private static final Identifier POTION_LIQUID = Identifier.withDefaultNamespace("textures/item/potion_overlay.png");
    private static final int LIQUID_COLOR = 0xFFAA3CC8;
    /** Le même que derrière les effets du grimoire. */
    private static final int ICON_BACKGROUND = 0xFFE6D8BA;
    static final int BOOK_WIDTH = 572, BOOK_HEIGHT = 350;
    private static final int BOOKMARK_WIDTH = 24, BOOKMARK_HEIGHT = 73;
    static final int ARROW_WIDTH = 23, ARROW_HEIGHT = 13;

    /** {@code drag} reçoit l'abscisse de la souris au clic puis pendant le glissement ; sinon {@code click} répond au clic. */
    record Spot(int x, int y, int width, int height, @Nullable Runnable click, @Nullable DoubleConsumer drag) {
        boolean contains(double mouseX, double mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }
    }

    final GuiGraphicsExtractor graphics;
    final Font font;
    final int mouseX, mouseY;
    final List<Spot> spots = new ArrayList<>();

    BookPainter(GuiGraphicsExtractor graphics, Font font) {
        this.graphics = graphics;
        this.font = font;
        this.mouseX = graphics.mouseX();
        this.mouseY = graphics.mouseY();
    }

    // ── Zones ───────────────────────────────────────────────────────────────────────────

    boolean over(int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    void click(int x, int y, int width, int height, Runnable click) {
        this.spots.add(new Spot(x, y, width, height, click, null));
    }

    void drag(int x, int y, int width, int height, DoubleConsumer drag) {
        this.spots.add(new Spot(x, y, width, height, null, drag));
    }

    void tooltip(String text) {
        this.graphics.setTooltipForNextFrame(Component.literal(text), mouseX, mouseY);
    }

    // ── Texte ───────────────────────────────────────────────────────────────────────────

    int width(String text) {
        return this.font.width(text);
    }

    void text(String text, int x, int y, int color) {
        this.graphics.text(this.font, text, x, y, color, false);
    }

    void text(FormattedCharSequence text, int x, int y, int color) {
        this.graphics.text(this.font, text, x, y, color, false);
    }

    void centered(String text, int centerX, int y, int color) {
        text(text, centerX - width(text) / 2, y, color);
    }

    List<FormattedCharSequence> lines(String text, int width) {
        return this.font.split(Component.literal(text), Math.max(20, width));
    }

    /** Écrit sur autant de lignes qu'il faut et rend leur nombre. */
    int paragraph(String text, int x, int y, int width, int color) {
        List<FormattedCharSequence> lines = lines(text, width);
        for (int i = 0; i < lines.size(); i++) text(lines.get(i), x, y + i * 10, color);
        return lines.size();
    }

    String fit(String text, int width) {
        return width(text) <= width ? text : this.font.plainSubstrByWidth(text, width - width("...")).stripTrailing() + "...";
    }

    /** Mot sur lequel on clique : rouge sous la souris. */
    void link(String text, int x, int y, int color, Runnable click) {
        boolean hover = over(x - 2, y - 2, width(text) + 4, 12);
        text(text, x, y, hover ? RED : color);
        click(x - 2, y - 2, width(text) + 4, 12, click);
    }

    // ── Formes ──────────────────────────────────────────────────────────────────────────

    void rect(int x, int y, int width, int height, int color) {
        this.graphics.fill(x, y, x + width, y + height, color);
    }

    void frame(int x, int y, int width, int height, int color) {
        this.graphics.outline(x, y, width, height, color);
    }

    void leader(int from, int to, int y) {
        for (int x = Math.ceilDiv(from, 4) * 4; x < to; x += 4) rect(x, y, 1, 1, 0xFFB0946A);
    }

    /** Le livre, au plus à la taille de son image. Plus petit, il garde ses bords et sa reliure entiers : c'est le papier qui est coupé. */
    void book(int x, int y, int width, int height) {
        int edge = 20, spine = 41, foot = 30;
        int left = (width - 2 * edge - spine) / 2, right = width - 2 * edge - spine - left;
        int spineU = (BOOK_WIDTH - spine) / 2;
        // Colonnes et lignes : {position dans l'image, position dans le livre, taille}
        int[][] columns = {{0, 0, edge + left}, {spineU, edge + left, spine}, {BOOK_WIDTH - edge - right, width - edge - right, edge + right}};
        int[][] rows = {{0, 0, height - foot}, {BOOK_HEIGHT - foot, height - foot, foot}};
        for (int[] column : columns)
            for (int[] row : rows)
                this.graphics.blit(GuiPipeline.TEXTURED, BOOK, x + column[1], y + row[1], column[0], row[0],
                        column[2], row[2], BOOK_WIDTH, BOOK_HEIGHT);
    }

    /** Marque-page couché, dont {@code length} pixels dépassent du bord {@code x} du livre. */
    void bookmark(int x, int y, int length, int color, boolean right) {
        this.graphics.enableScissor(right ? x : x - length, y - 1, right ? x + length : x, y + 25);
        this.graphics.pose().pushMatrix();
        this.graphics.pose().translate(right ? x + length : x - length, y + BOOKMARK_WIDTH / 2f);
        this.graphics.pose().rotate((float) Math.toRadians(right ? 90 : -90));
        this.graphics.blit(GuiPipeline.TEXTURED, BOOKMARK, -BOOKMARK_WIDTH / 2, 0, 0, 0,
                BOOKMARK_WIDTH, BOOKMARK_HEIGHT, BOOKMARK_WIDTH, BOOKMARK_HEIGHT, color);
        this.graphics.pose().popMatrix();
        this.graphics.disableScissor();
    }

    /** Icône à sa taille, ou deux fois plus grande dans un grand médaillon. */
    void medallion(ConfigCatalog.Icon icon, int x, int y, int size) {
        rounded(x, y, size, size > 30 ? new int[]{4, 2, 1, 1} : new int[]{2, 1}, ICON_BACKGROUND);
        int scale = size > 30 ? 2 : 1;
        int side = (icon.effect() != null ? 18 : 16) * scale;
        icon(icon, x + (size - side) / 2, y + (size - side) / 2, scale);
    }

    /** Carré aux coins arrondis : {@code corner} dit de combien rentre chaque ligne, depuis le bord. */
    private void rounded(int x, int y, int size, int[] corner, int color) {
        for (int i = 0; i < corner.length; i++) {
            rect(x + corner[i], y + i, size - 2 * corner[i], 1, color);
            rect(x + corner[i], y + size - 1 - i, size - 2 * corner[i], 1, color);
        }
        rect(x, y + corner.length, size, size - 2 * corner.length, color);
    }

    void icon(ConfigCatalog.Icon icon, int x, int y, int scale) {
        if (icon.effect() != null) {
            this.graphics.blitSprite(GuiPipeline.TEXTURED, Hud.getMobEffectSprite(icon.effect()), x, y, 18 * scale, 18 * scale);
            return;
        }
        if (icon.liquid()) image(POTION_LIQUID, x, y, 16 * scale, LIQUID_COLOR);
        image(icon.texture(), x, y, 16 * scale, 0xFFFFFFFF);
    }

    private void image(Identifier texture, int x, int y, int side, int color) {
        this.graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, side, side, side, side, color);
    }

    void arrow(int x, int y, boolean forward, Runnable click) {
        String name = "textures/gui/sprites/widget/page_" + (forward ? "forward" : "backward")
                + (over(x, y, ARROW_WIDTH, ARROW_HEIGHT) ? "_highlighted" : "") + ".png";
        this.graphics.blit(GuiPipeline.TEXTURED, Identifier.withDefaultNamespace(name), x, y, 0, 0,
                ARROW_WIDTH, ARROW_HEIGHT, ARROW_WIDTH, ARROW_HEIGHT);
        click(x, y, ARROW_WIDTH, ARROW_HEIGHT, click);
    }
}
