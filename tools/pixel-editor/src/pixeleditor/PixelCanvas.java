package pixeleditor;

import javax.swing.JComponent;
import javax.swing.JViewport;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.function.IntConsumer;

/** Zone de dessin : un pixel de l'image = un carré de {@code zoom} pixels à l'écran. */
public final class PixelCanvas extends JComponent {
    public enum Tool {PENCIL, ERASER, FILL, PICKER, SELECT, MOVE}

    private static final int MAX_UNDO = 200;
    private static final int MIN_ZOOM = 1, MAX_ZOOM = 64;
    private static final Color LIGHT = new Color(0xC8C8C8), DARK = new Color(0xA0A0A0);

    private BufferedImage image;
    private int zoom = 24;
    private Tool tool = Tool.PENCIL;
    private int color = 0xFF000000;
    private boolean grid = true;

    private final Deque<State> undo = new ArrayDeque<>();
    private final Deque<State> redo = new ArrayDeque<>();
    /** État avant le geste en cours, pour qu'un trait ou un déplacement entier s'annule d'un coup. */
    private State strokeStart;

    /** Zone sélectionnée ; elle peut dépasser de l'image une fois déplacée. */
    private Rectangle selection;
    /** Pixels soulevés par un déplacement, et l'image sans eux. Jamais modifiés après coup : les états les partagent. */
    private int[] lifted, base;
    /** Coin de départ de la sélection en train d'être tracée. */
    private Point anchor;

    private record State(int[] pixels, Rectangle selection, int[] base, int[] lifted) {}

    private Point last;
    private Point hover;

    private Runnable onChange = () -> {};
    private Runnable onHover = () -> {};
    private IntConsumer onPick = _ -> {};

    public PixelCanvas(BufferedImage source) {
        image = toArgb(source);
        setOpaque(true);
        setFocusable(true);
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                press(e);
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                setHover(e);
                drag(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                endStroke();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                setHover(e);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = null;
                onHover.run();
                repaint();
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                if (e.isControlDown()) zoomAt(e.getPoint(), e.getWheelRotation() < 0);
                else if (getParent() != null) getParent().dispatchEvent(SwingUtilities.convertMouseEvent(PixelCanvas.this, e, getParent()));
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
    }

    public static BufferedImage toArgb(BufferedImage source) {
        BufferedImage copy = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < source.getHeight(); y++)
            for (int x = 0; x < source.getWidth(); x++)
                copy.setRGB(x, y, source.getRGB(x, y));
        return copy;
    }

    // ── Dessin ──────────────────────────────────────────────────────────────

    private void press(MouseEvent e) {
        Point p = toPixel(e.getPoint());
        // Clic droit : pipette, quel que soit l'outil.
        if (SwingUtilities.isRightMouseButton(e) || tool == Tool.PICKER) {
            if (inImage(p)) pick(p);
            return;
        }
        if (!SwingUtilities.isLeftMouseButton(e)) return;
        if (selects(tool)) {
            pressSelection(p);
            return;
        }
        if (!inImage(p)) return;
        strokeStart = state();
        last = p;
        if (tool == Tool.FILL) {
            fill(p, color);
            endStroke();
        } else line(p, p);
        repaint();
    }

    private void drag(MouseEvent e) {
        Point p = toPixel(e.getPoint());
        if (anchor != null) {
            Point end = clamp(p);
            selection = new Rectangle(Math.min(anchor.x, end.x), Math.min(anchor.y, end.y),
                    Math.abs(anchor.x - end.x) + 1, Math.abs(anchor.y - end.y) + 1);
            onHover.run();
            return;
        }
        if (strokeStart == null) return;
        if (selects(tool)) moveBy(p.x - last.x, p.y - last.y);
        else line(last, p);
        last = p;
        repaint();
    }

    private void endStroke() {
        anchor = null;
        if (strokeStart == null) return;
        State before = strokeStart;
        strokeStart = null;
        if (Arrays.equals(before.pixels, pixels())) return;
        undo.push(before);
        if (undo.size() > MAX_UNDO) undo.removeLast();
        redo.clear();
        changed();
    }

    private void pick(Point p) {
        int argb = image.getRGB(p.x, p.y);
        if (argb >>> 24 == 0) return;
        onPick.accept(argb);
    }

    /** Bresenham : un geste rapide ne laisse pas de trous. */
    private void line(Point from, Point to) {
        int argb = tool == Tool.ERASER ? 0 : color;
        int x = from.x, y = from.y;
        int dx = Math.abs(to.x - x), dy = -Math.abs(to.y - y);
        int sx = x < to.x ? 1 : -1, sy = y < to.y ? 1 : -1;
        int error = dx + dy;
        while (true) {
            if (inImage(new Point(x, y))) image.setRGB(x, y, argb);
            if (x == to.x && y == to.y) return;
            int twice = 2 * error;
            if (twice >= dy) {
                error += dy;
                x += sx;
            }
            if (twice <= dx) {
                error += dx;
                y += sy;
            }
        }
    }

    private void fill(Point start, int argb) {
        int target = image.getRGB(start.x, start.y);
        if (target == argb) return;
        Deque<Point> todo = new ArrayDeque<>();
        todo.push(start);
        while (!todo.isEmpty()) {
            Point p = todo.pop();
            if (!inImage(p) || image.getRGB(p.x, p.y) != target) continue;
            image.setRGB(p.x, p.y, argb);
            todo.push(new Point(p.x + 1, p.y));
            todo.push(new Point(p.x - 1, p.y));
            todo.push(new Point(p.x, p.y + 1));
            todo.push(new Point(p.x, p.y - 1));
        }
    }

    // ── Sélection et déplacement ────────────────────────────────────────────

    private static boolean selects(Tool tool) {
        return tool == Tool.SELECT || tool == Tool.MOVE;
    }

    private void pressSelection(Point p) {
        boolean inside = selection != null && selection.contains(p);
        if (tool == Tool.MOVE || inside) {
            strokeStart = state();
            last = p;
            return;
        }
        // Cliquer à côté désélectionne ; glisser trace une nouvelle zone.
        boolean hadSelection = selection != null;
        deselect();
        anchor = clamp(p);
        if (!hadSelection && inImage(p)) selection = new Rectangle(p.x, p.y, 1, 1);
        onHover.run();
    }

    /** Déplace la sélection, ou toute l'image sans sélection. Ce qui sort de l'image revient tant qu'on ne désélectionne pas. */
    private void moveBy(int dx, int dy) {
        if (dx == 0 && dy == 0) return;
        if (selection == null) selection = imageBounds();
        if (lifted == null) lift();
        selection.translate(dx, dy);
        int w = image.getWidth();
        int[] result = base.clone();
        for (int y = 0; y < selection.height; y++)
            for (int x = 0; x < selection.width; x++) {
                int argb = lifted[y * selection.width + x];
                Point p = new Point(selection.x + x, selection.y + y);
                // Le vide de la sélection n'efface pas ce qu'il survole.
                if (argb >>> 24 != 0 && inImage(p)) result[p.y * w + p.x] = argb;
            }
        setPixels(result);
        onHover.run();
    }

    private void lift() {
        lifted = image.getRGB(selection.x, selection.y, selection.width, selection.height, null, 0, selection.width);
        base = pixels();
        for (int y = selection.y; y < selection.y + selection.height; y++) {
            int row = y * image.getWidth();
            Arrays.fill(base, row + selection.x, row + selection.x + selection.width, 0);
        }
    }

    /** Flèches du clavier : un pixel à la fois. */
    public void nudge(int dx, int dy) {
        if (busy() || !(tool == Tool.MOVE || tool == Tool.SELECT && selection != null)) return;
        strokeStart = state();
        moveBy(dx, dy);
        endStroke();
        repaint();
    }

    public void selectAll() {
        if (busy()) return;
        deselect();
        selection = imageBounds();
        onHover.run();
    }

    /** Efface le contenu de la sélection. */
    public void deleteSelection() {
        if (busy() || selection == null) return;
        strokeStart = state();
        if (lifted == null) lift();
        setPixels(base);
        clearSelection();
        endStroke();
    }

    /** Pose la sélection là où elle est. */
    public void deselect() {
        endStroke();
        clearSelection();
    }

    private void clearSelection() {
        selection = null;
        lifted = null;
        base = null;
        onHover.run();
        repaint();
    }

    private boolean busy() {
        return strokeStart != null || anchor != null;
    }

    private Rectangle imageBounds() {
        return new Rectangle(0, 0, image.getWidth(), image.getHeight());
    }

    private Point clamp(Point p) {
        return new Point(Math.clamp(p.x, 0, image.getWidth() - 1), Math.clamp(p.y, 0, image.getHeight() - 1));
    }

    public Rectangle selection() {
        return selection == null ? null : new Rectangle(selection);
    }

    // ── Annuler / rétablir ──────────────────────────────────────────────────

    public void undo() {
        swap(undo, redo);
    }

    public void redo() {
        swap(redo, undo);
    }

    private void swap(Deque<State> from, Deque<State> to) {
        if (busy() || from.isEmpty()) return;
        to.push(state());
        State state = from.pop();
        setPixels(state.pixels);
        // Une sélection n'a de sens qu'avec les outils qui s'en servent.
        boolean keep = selects(tool) && state.selection != null;
        selection = keep ? new Rectangle(state.selection) : null;
        base = keep ? state.base : null;
        lifted = keep ? state.lifted : null;
        onHover.run();
        changed();
        repaint();
    }

    private State state() {
        return new State(pixels(), selection == null ? null : new Rectangle(selection), base, lifted);
    }

    private void setPixels(int[] pixels) {
        image.setRGB(0, 0, image.getWidth(), image.getHeight(), pixels, 0, image.getWidth());
    }

    private int[] pixels() {
        return image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
    }

    // ── Vue ─────────────────────────────────────────────────────────────────

    private void zoomAt(Point mouse, boolean in) {
        int step = Math.max(1, zoom / 6);
        int next = Math.clamp(in ? zoom + step : zoom - step, MIN_ZOOM, MAX_ZOOM);
        if (next == zoom) return;
        Point origin = origin();
        double px = (mouse.x - origin.x) / (double) zoom, py = (mouse.y - origin.y) / (double) zoom;
        Point onScreen = getParent() instanceof JViewport view
                ? new Point(mouse.x - view.getViewPosition().x, mouse.y - view.getViewPosition().y) : mouse;
        setZoom(next);
        // Le pixel sous la souris reste sous la souris.
        if (getParent() instanceof JViewport view) {
            view.validate();
            Point moved = origin();
            view.setViewPosition(new Point(
                    Math.clamp((int) (moved.x + px * zoom) - onScreen.x, 0, Math.max(0, getWidth() - view.getWidth())),
                    Math.clamp((int) (moved.y + py * zoom) - onScreen.y, 0, Math.max(0, getHeight() - view.getHeight()))));
        }
    }

    public void setZoom(int value) {
        zoom = Math.clamp(value, MIN_ZOOM, MAX_ZOOM);
        revalidate();
        repaint();
    }

    public void fitTo(Dimension area) {
        setZoom(Math.min(area.width / (image.getWidth() + 1), area.height / (image.getHeight() + 1)));
    }

    private Point origin() {
        return new Point(Math.max(0, (getWidth() - image.getWidth() * zoom) / 2),
                Math.max(0, (getHeight() - image.getHeight() * zoom) / 2));
    }

    private Point toPixel(Point p) {
        Point o = origin();
        return new Point(Math.floorDiv(p.x - o.x, zoom), Math.floorDiv(p.y - o.y, zoom));
    }

    private boolean inImage(Point p) {
        return p.x >= 0 && p.y >= 0 && p.x < image.getWidth() && p.y < image.getHeight();
    }

    private void setHover(MouseEvent e) {
        Point p = toPixel(e.getPoint());
        hover = inImage(p) ? p : null;
        if (tool == Tool.SELECT) setCursor(Cursor.getPredefinedCursor(anchor == null && selection != null && selection.contains(p)
                ? Cursor.MOVE_CURSOR : Cursor.CROSSHAIR_CURSOR));
        onHover.run();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(image.getWidth() * zoom, image.getHeight() * zoom);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        Rectangle clip = g.getClipBounds();
        g.setColor(getBackground());
        g.fillRect(clip.x, clip.y, clip.width, clip.height);
        Point o = origin();
        int w = image.getWidth() * zoom, h = image.getHeight() * zoom;
        paintChecker(g, o.x, o.y, w, h, Math.max(4, zoom / 2));
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(image, o.x, o.y, w, h, null);
        if (grid && zoom >= 6) {
            g.setColor(new Color(0, 0, 0, 50));
            for (int x = 0; x <= image.getWidth(); x++) g.drawLine(o.x + x * zoom, o.y, o.x + x * zoom, o.y + h);
            for (int y = 0; y <= image.getHeight(); y++) g.drawLine(o.x, o.y + y * zoom, o.x + w, o.y + y * zoom);
        }
        if (hover != null) {
            // Le crayon et le remplissage montrent leur couleur, la gomme la transparence.
            int hx = o.x + hover.x * zoom, hy = o.y + hover.y * zoom;
            if (tool == Tool.ERASER) paintChecker(g, hx, hy, zoom, zoom, Math.max(4, zoom / 2));
            else if (tool == Tool.PENCIL || tool == Tool.FILL) {
                g.setColor(new Color(color, true));
                g.fillRect(hx, hy, zoom, zoom);
            }
            g.setColor(Color.BLACK);
            g.drawRect(o.x + hover.x * zoom, o.y + hover.y * zoom, zoom, zoom);
            g.setColor(Color.WHITE);
            g.drawRect(o.x + hover.x * zoom + 1, o.y + hover.y * zoom + 1, Math.max(0, zoom - 2), Math.max(0, zoom - 2));
        }
        if (selection != null) {
            int sx = o.x + selection.x * zoom, sy = o.y + selection.y * zoom;
            int sw = selection.width * zoom, sh = selection.height * zoom;
            g.setStroke(new BasicStroke(2));
            g.setColor(Color.BLACK);
            g.drawRect(sx, sy, sw, sh);
            g.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 6}, 0));
            g.setColor(Color.WHITE);
            g.drawRect(sx, sy, sw, sh);
        }
        g.dispose();
    }

    /** Damier qui montre la transparence. */
    static void paintChecker(Graphics g, int x0, int y0, int w, int h, int cell) {
        Graphics c = g.create();
        c.clipRect(x0, y0, w, h);
        Rectangle clip = c.getClipBounds();
        for (int y = (clip.y - y0) / cell; y0 + y * cell < clip.y + clip.height; y++)
            for (int x = (clip.x - x0) / cell; x0 + x * cell < clip.x + clip.width; x++) {
                c.setColor((x + y) % 2 == 0 ? LIGHT : DARK);
                c.fillRect(x0 + x * cell, y0 + y * cell, cell, cell);
            }
        c.dispose();
    }

    // ── Accès ───────────────────────────────────────────────────────────────

    private void changed() {
        onChange.run();
    }

    public BufferedImage image() {
        return image;
    }

    /** Le fichier a changé ailleurs : on repart de la nouvelle version. */
    public void replaceImage(BufferedImage source) {
        image = toArgb(source);
        undo.clear();
        redo.clear();
        strokeStart = null;
        anchor = null;
        selection = null;
        lifted = null;
        base = null;
        hover = null;
        revalidate();
        repaint();
    }

    public Point hover() {
        return hover;
    }

    public Tool tool() {
        return tool;
    }

    public void setTool(Tool value) {
        endStroke();
        // Dessiner pose d'abord la sélection.
        if (!selects(value)) clearSelection();
        tool = value;
    }

    public void setColor(int argb) {
        color = argb;
    }

    public void setGrid(boolean value) {
        grid = value;
        repaint();
    }

    public void setListeners(Runnable change, Runnable hovered, IntConsumer picked) {
        onChange = change;
        onHover = hovered;
        onPick = picked;
    }
}
