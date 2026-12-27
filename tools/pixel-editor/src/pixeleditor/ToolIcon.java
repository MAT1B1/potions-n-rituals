package pixeleditor;

import javax.swing.Icon;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;

/** Dessin d'un outil, le même sur son bouton, dans le panneau et sous la souris. La pointe est en bas à gauche. */
record ToolIcon(PixelCanvas.Tool tool, int size) implements Icon {

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create(x, y, size, size);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.scale(size / 16.0, size / 16.0);
        g.setStroke(new BasicStroke(1));
        switch (tool) {
            case PENCIL -> {
                shape(g, new Color(0xF2B632), 4, 9, 11, 2, 14, 5, 7, 12);
                shape(g, new Color(0xE8746A), 11, 2, 13, 0, 16, 3, 14, 5);
                shape(g, new Color(0xF4DDB8), 4, 9, 7, 12, 1, 15);
            }
            case ERASER -> {
                shape(g, new Color(0xF29CA8), 1, 10, 6, 5, 11, 10, 6, 15);
                shape(g, new Color(0x5B8BD9), 6, 5, 10, 1, 15, 6, 11, 10);
            }
            case FILL -> {
                shape(g, new Color(0xB9C0CB), 3, 7, 9, 1, 15, 7, 9, 13);
                shape(g, new Color(0x3F8AE0), 3, 7, 12, 7, 9, 10, 4, 10, 3, 15, 1, 15, 1, 9);
            }
            case PICKER -> {
                shape(g, new Color(0xDCE6F2), 2, 12, 9, 5, 11, 7, 4, 14, 1, 15);
                shape(g, new Color(0x55606E), 8, 4, 12, 0, 16, 4, 12, 8);
            }
            case SELECT -> {
                g.setColor(new Color(0x2B2D30));
                g.setStroke(new BasicStroke(3));
                g.drawRect(2, 2, 12, 12);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(1.5F, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{4, 2}, 2));
                g.drawRect(2, 2, 12, 12);
            }
            case MOVE -> shape(g, new Color(0xDCE6F2), 8, 0, 11, 3, 9, 3, 9, 7, 13, 7, 13, 5, 16, 8, 13, 11, 13, 9, 9, 9,
                    9, 13, 11, 13, 8, 16, 5, 13, 7, 13, 7, 9, 3, 9, 3, 11, 0, 8, 3, 5, 3, 7, 7, 7, 7, 3, 5, 3);
        }
        g.dispose();
    }

    private static void shape(Graphics2D g, Color fill, int... points) {
        Polygon polygon = new Polygon();
        for (int i = 0; i < points.length; i += 2) polygon.addPoint(points[i], points[i + 1]);
        g.setColor(fill);
        g.fill(polygon);
        g.setColor(new Color(0x2B2D30));
        g.draw(polygon);
    }

    /** Curseur dont la pointe désigne le pixel visé. */
    Cursor cursor() {
        if (GraphicsEnvironment.isHeadless()) return Cursor.getDefaultCursor();
        Toolkit toolkit = Toolkit.getDefaultToolkit();
        Dimension best = toolkit.getBestCursorSize(32, 32);
        if (best.width < size || best.height < size) return Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR);
        BufferedImage image = new BufferedImage(best.width, best.height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        paintIcon(null, g, 0, 0);
        g.dispose();
        return toolkit.createCustomCursor(image, new Point(size / 16, size - size / 16 - 1), tool.name());
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}
