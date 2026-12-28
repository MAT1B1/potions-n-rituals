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

    private static final Identifier BOOK = ModUtils.id("textures/gui/book.png");
    private static final Identifier BOOKMARK = ModUtils.id("textures/gui/bookmark.png");
    private static final Identifier POTION_LIQUID = Identifier.withDefaultNamespace("textures/item/potion_overlay.png");
    private static final int LIQUID_COLOR = 0xFFAA3CC8;
    private static final int BOOK_WIDTH = 281, BOOK_HEIGHT = 180;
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

    /** Le livre à n'importe quelle taille, sans grossir ses pixels : bords et reliure fixes, papier répété. */
    void book(int x, int y, int width, int height) {
        int edge = 20, spine = 41;
        int left = (width - 2 * edge - spine) / 2, right = width - 2 * edge - spine - left;
        int[][] columns = {{0, edge, 0, edge}, {edge, 100, edge, left}, {120, spine, edge + left, spine},
                {161, 100, edge + left + spine, right}, {261, edge, width - edge, edge}};
        int[][] rows = {{0, 24, 0, 24}, {24, 126, 24, height - 54}, {150, 30, height - 30, 30}};
        for (int[] column : columns)
            for (int[] row : rows)
                for (int dx = 0; dx < column[3]; dx += column[1])
                    for (int dy = 0; dy < row[3]; dy += row[1])
                        this.graphics.blit(GuiPipeline.TEXTURED, BOOK, x + column[2] + dx, y + row[2] + dy, column[0], row[0],
                                Math.min(column[1], column[3] - dx), Math.min(row[1], row[3] - dy), BOOK_WIDTH, BOOK_HEIGHT);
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
        rect(x + 1, y, size - 2, size, 0xFF3B2A1E);
        rect(x, y + 1, size, size - 2, 0xFF3B2A1E);
        rect(x + 1, y + 1, size - 2, size - 2, 0xFF241912);
        int scale = size > 30 ? 2 : 1;
        int side = (icon.effect() != null ? 18 : 16) * scale;
        icon(icon, x + (size - side) / 2, y + (size - side) / 2, scale);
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
