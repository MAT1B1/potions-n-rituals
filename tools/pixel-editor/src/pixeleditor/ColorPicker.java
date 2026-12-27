package pixeleditor;

import javax.swing.JComponent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.IntConsumer;

/** Carré saturation / luminosité, barre de teinte et barre d'opacité, utilisables sans ouvrir de fenêtre. */
final class ColorPicker extends JComponent {
    static final int WIDTH = 168;
    private static final int SQUARE = 120, BAR = 16, GAP = 8;

    private enum Zone {SQUARE, HUE, ALPHA}

    private final IntConsumer onChoose;
    /** Teinte et saturation gardées à part : un gris ou un noir les ferait perdre. */
    private float hue, saturation, brightness;
    private int alpha = 255;
    private Zone dragged;

    ColorPicker(IntConsumer onChoose) {
        this.onChoose = onChoose;
        setPreferredSize(new Dimension(WIDTH, SQUARE + 2 * (GAP + BAR)));
        setToolTipText("Couleur, teinte, opacité");
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragged = e.getY() < SQUARE + GAP / 2 ? Zone.SQUARE : e.getY() < SQUARE + GAP + BAR + GAP / 2 ? Zone.HUE : Zone.ALPHA;
                choose(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                choose(e);
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    private void choose(MouseEvent e) {
        float x = Math.clamp(e.getX() / (float) (WIDTH - 1), 0.0F, 1.0F);
        switch (dragged) {
            case SQUARE -> {
                saturation = x;
                brightness = 1.0F - Math.clamp(e.getY() / (float) (SQUARE - 1), 0.0F, 1.0F);
            }
            // 1 et 0 sont le même rouge : s'arrêter juste avant garde le curseur au bout de la barre.
            case HUE -> hue = Math.min(x, 0.9999F);
            case ALPHA -> alpha = Math.round(x * 255);
        }
        repaint();
        onChoose.accept(argb());
    }

    private int argb() {
        return alpha << 24 | Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
    }

    void setColor(int argb) {
        if (argb == argb()) return;
        alpha = argb >>> 24;
        float[] hsb = Color.RGBtoHSB(argb >> 16 & 255, argb >> 8 & 255, argb & 255, null);
        if (hsb[1] > 0 && hsb[2] > 0) hue = hsb[0];
        if (hsb[2] > 0) saturation = hsb[1];
        brightness = hsb[2];
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setPaint(new GradientPaint(0, 0, Color.WHITE, WIDTH, 0, new Color(Color.HSBtoRGB(hue, 1, 1))));
        g.fillRect(0, 0, WIDTH, SQUARE);
        g.setPaint(new GradientPaint(0, 0, new Color(0, true), 0, SQUARE, Color.BLACK));
        g.fillRect(0, 0, WIDTH, SQUARE);

        int hueY = SQUARE + GAP, alphaY = hueY + BAR + GAP;
        for (int x = 0; x < WIDTH; x++) {
            g.setColor(new Color(Color.HSBtoRGB(x / (float) WIDTH, 1, 1)));
            g.fillRect(x, hueY, 1, BAR);
        }
        int rgb = argb() & 0xFFFFFF;
        PixelCanvas.paintChecker(g, 0, alphaY, WIDTH, BAR, 5);
        g.setPaint(new GradientPaint(0, 0, new Color(rgb, true), WIDTH, 0, new Color(rgb)));
        g.fillRect(0, alphaY, WIDTH, BAR);

        int cx = Math.round(saturation * (WIDTH - 1)), cy = Math.round((1 - brightness) * (SQUARE - 1));
        g.setStroke(new BasicStroke(3));
        g.setColor(Color.BLACK);
        g.drawOval(cx - 5, cy - 5, 10, 10);
        g.setStroke(new BasicStroke(1.5F));
        g.setColor(Color.WHITE);
        g.drawOval(cx - 5, cy - 5, 10, 10);
        paintMarker(g, Math.round(hue * (WIDTH - 1)), hueY);
        paintMarker(g, Math.round(alpha / 255.0F * (WIDTH - 1)), alphaY);
        g.dispose();
    }

    private static void paintMarker(Graphics2D g, int x, int y) {
        int left = Math.clamp(x - 2, 0, WIDTH - 5);
        g.setColor(Color.BLACK);
        g.fillRect(left, y - 2, 5, BAR + 4);
        g.setColor(Color.WHITE);
        g.fillRect(left + 1, y - 1, 3, BAR + 2);
    }
}
