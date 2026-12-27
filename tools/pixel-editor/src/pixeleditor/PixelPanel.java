package pixeleditor;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.UIManager;
import javax.swing.plaf.basic.BasicToggleButtonUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

/** Barre d'outils, zone de dessin, couleur, palette et aperçu. Du Swing pur, pour rester testable hors d'IntelliJ. */
public final class PixelPanel extends JPanel {
    private static final int MAX_PALETTE = 64;

    private final PixelCanvas canvas;
    private final Map<PixelCanvas.Tool, AbstractButton> tools = new EnumMap<>(PixelCanvas.Tool.class);
    private final JLabel activeTool = new JLabel();
    private final ColorPicker picker = new ColorPicker(this::chooseColor);
    private final Swatch current = new Swatch(0xFF000000, 26);
    private final JTextField hexField = new JTextField(7);
    private final JLabel opacity = new JLabel();
    private final JPanel palette = new JPanel(new GridLayout(0, 7, 2, 2));
    private final JPanel preview = new Preview();
    private final JLabel status = new JLabel(" ");
    private Runnable onChange = () -> {};

    public PixelPanel(BufferedImage image, Runnable save) {
        super(new BorderLayout());
        canvas = new PixelCanvas(image);

        JScrollPane scroll = new JScrollPane(canvas);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        // Zoom adapté à la place disponible, une seule fois.
        scroll.getViewport().addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                if (scroll.getViewport().getWidth() < 50) return;
                scroll.getViewport().removeComponentListener(this);
                canvas.fitTo(scroll.getViewport().getSize());
            }
        });

        status.setBorder(BorderFactory.createEmptyBorder(2, 8, 4, 8));
        add(createToolBar(save), BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(createSide(), BorderLayout.EAST);
        add(status, BorderLayout.SOUTH);

        canvas.setListeners(() -> {
            refresh();
            onChange.run();
        }, this::updateStatus, this::chooseColor);
        selectTool(PixelCanvas.Tool.PENCIL);
        setColor(0xFF000000);
        refresh();
    }

    // ── Construction ────────────────────────────────────────────────────────

    private JPanel createToolBar(Runnable save) {
        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        ButtonGroup group = new ButtonGroup();
        addTool(tools, group, PixelCanvas.Tool.PENCIL, "Crayon", "B");
        addTool(tools, group, PixelCanvas.Tool.ERASER, "Gomme", "E");
        addTool(tools, group, PixelCanvas.Tool.FILL, "Remplir", "G");
        addTool(tools, group, PixelCanvas.Tool.PICKER, "Pipette", "I ou clic droit");
        addTool(tools, group, PixelCanvas.Tool.SELECT, "Sélection", "S");
        addTool(tools, group, PixelCanvas.Tool.MOVE, "Déplacer", "V");
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        bar.add(button("Annuler", "Ctrl+Z", canvas::undo));
        bar.add(button("Rétablir", "Ctrl+Maj+Z", canvas::redo));
        bar.add(button("Enregistrer", "Ctrl+S", save));
        JCheckBox grid = new JCheckBox("Grille", true);
        grid.setFocusable(false);
        grid.addActionListener(_ -> canvas.setGrid(grid.isSelected()));
        bar.add(grid);
        // Deux rangées : tout reste visible dans un onglet étroit.
        JPanel rows = new JPanel(new GridLayout(2, 1));
        rows.add(tools);
        rows.add(bar);
        return rows;
    }

    private JPanel createSide() {
        activeTool.setFont(activeTool.getFont().deriveFont(Font.BOLD, 14.0F));
        activeTool.setIconTextGap(8);
        activeTool.setPreferredSize(new Dimension(ColorPicker.WIDTH, 26));
        activeTool.setMaximumSize(activeTool.getPreferredSize());

        hexField.setToolTipText("Code couleur, puis Entrée");
        hexField.addActionListener(_ -> {
            readHex();
            canvas.requestFocusInWindow();
        });
        hexField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                readHex();
            }
        });
        JPanel currentLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        currentLine.add(current);
        currentLine.add(Box.createHorizontalStrut(6));
        currentLine.add(hexField);
        currentLine.add(Box.createHorizontalStrut(6));
        currentLine.add(opacity);

        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 12));
        for (JComponent part : new JComponent[]{
                new JLabel("Outil actif"), activeTool,
                new JLabel("Couleur"), picker, currentLine,
                new JLabel("Couleurs de l'image"), palette,
                new JLabel("Aperçu"), preview}) {
            part.setAlignmentX(LEFT_ALIGNMENT);
            if (part == palette) part.setMaximumSize(new Dimension(ColorPicker.WIDTH, Integer.MAX_VALUE));
            else if (part == picker) part.setMaximumSize(part.getPreferredSize());
            side.add(part);
            side.add(Box.createVerticalStrut(6));
        }
        JPanel holder = new JPanel(new BorderLayout());
        holder.add(side, BorderLayout.NORTH);
        return holder;
    }

    private void addTool(JPanel bar, ButtonGroup group, PixelCanvas.Tool tool, String name, String key) {
        ToolButton button = new ToolButton(name, new ToolIcon(tool, 16));
        button.setToolTipText(name + " (" + key + ")");
        button.addActionListener(_ -> selectTool(tool));
        group.add(button);
        tools.put(tool, button);
        bar.add(button);
    }

    private static JButton button(String name, String key, Runnable action) {
        JButton button = new JButton(name);
        button.setToolTipText(name + " (" + key + ")");
        button.setFocusable(false);
        button.addActionListener(_ -> action.run());
        return button;
    }

    // ── Outil et couleur ────────────────────────────────────────────────────

    public void selectTool(PixelCanvas.Tool tool) {
        canvas.setTool(tool);
        canvas.setCursor(switch (tool) {
            case SELECT -> Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR);
            case MOVE -> Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR);
            default -> new ToolIcon(tool, 24).cursor();
        });
        canvas.repaint();
        AbstractButton button = tools.get(tool);
        button.setSelected(true);
        activeTool.setText(button.getText());
        activeTool.setIcon(new ToolIcon(tool, 24));
    }

    public void selectAll() {
        selectTool(PixelCanvas.Tool.SELECT);
        canvas.selectAll();
    }

    public void setColor(int argb) {
        current.argb = argb;
        current.repaint();
        canvas.setColor(argb);
        picker.setColor(argb);
        showColor();
        updateStatus();
    }

    /** Couleur choisie par l'utilisateur : la gomme et la pipette laissent la place au crayon. */
    private void chooseColor(int argb) {
        setColor(argb);
        if (canvas.tool() == PixelCanvas.Tool.ERASER || canvas.tool() == PixelCanvas.Tool.PICKER)
            selectTool(PixelCanvas.Tool.PENCIL);
    }

    /** Accepte #RVB et #RRVVBB, avec ou sans dièse ; l'opacité ne change pas. */
    private void readHex() {
        String text = hexField.getText().trim().replace("#", "");
        if (text.length() == 3) text = text.replaceAll("(.)", "$1$1");
        if (text.matches("[0-9a-fA-F]{6}")) {
            int argb = current.argb & 0xFF000000 | Integer.parseInt(text, 16);
            if (argb != current.argb) chooseColor(argb);
        }
        showColor();
    }

    private void showColor() {
        hexField.setText(String.format("#%06X", current.argb & 0xFFFFFF));
        opacity.setText((current.argb >>> 24) * 100 / 255 + " %");
    }

    // ── Rafraîchissement ────────────────────────────────────────────────────

    /** Palette (couleurs les plus utilisées d'abord) et aperçu. */
    private void refresh() {
        BufferedImage image = canvas.image();
        Map<Integer, Integer> counts = new HashMap<>();
        for (int y = 0; y < image.getHeight(); y++)
            for (int x = 0; x < image.getWidth(); x++)
                if (image.getRGB(x, y) >>> 24 != 0) counts.merge(image.getRGB(x, y), 1, Integer::sum);
        palette.removeAll();
        counts.entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed().thenComparing(Map.Entry.comparingByKey()))
                .limit(MAX_PALETTE)
                .forEach(entry -> palette.add(paletteSwatch(entry.getKey())));
        palette.revalidate();
        palette.repaint();
        preview.repaint();
    }

    private Swatch paletteSwatch(int argb) {
        Swatch swatch = new Swatch(argb, 22);
        swatch.setToolTipText(hex(argb));
        swatch.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                chooseColor(argb);
            }
        });
        return swatch;
    }

    private void updateStatus() {
        BufferedImage image = canvas.image();
        Point p = canvas.hover();
        String text = image.getWidth() + " × " + image.getHeight();
        if (p != null) text += "   (" + p.x + ", " + p.y + ") " + hex(image.getRGB(p.x, p.y));
        Rectangle selection = canvas.selection();
        if (selection != null) text += "   sélection " + selection.width + " × " + selection.height;
        status.setText(text + "   Ctrl+molette : zoom");
    }

    private static String hex(int argb) {
        if (argb >>> 24 == 0) return "transparent";
        String rgb = String.format("#%06X", argb & 0xFFFFFF);
        return argb >>> 24 == 255 ? rgb : rgb + " (" + (argb >>> 24) * 100 / 255 + " %)";
    }

    public PixelCanvas canvas() {
        return canvas;
    }

    public void setOnChange(Runnable action) {
        onChange = action;
    }

    public void replaceImage(BufferedImage image) {
        canvas.replaceImage(image);
        refresh();
        updateStatus();
    }

    // ── Petits composants ───────────────────────────────────────────────────

    /** Bouton qui se remplit en bleu quand son outil est actif, quel que soit le thème. */
    private static final class ToolButton extends JToggleButton {
        private static final Color ACTIVE = new Color(0x3574F0);

        private ToolButton(String name, Icon icon) {
            super(name, icon);
            setFocusable(false);
            setIconTextGap(6);
        }

        /** Dessin fixe : certains thèmes d'IntelliJ montrent à peine un bouton enfoncé. */
        @Override
        public void updateUI() {
            setUI(new BasicToggleButtonUI());
            setContentAreaFilled(false);
            setRolloverEnabled(true);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        }

        @Override
        public Color getForeground() {
            return isSelected() ? Color.WHITE : UIManager.getColor("Label.foreground");
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            if (isSelected() || getModel().isRollover()) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(isSelected() ? ACTIVE : new Color(128, 128, 128, 60));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g.dispose();
            }
            super.paintComponent(graphics);
        }
    }

    private static final class Swatch extends JComponent {
        private int argb;

        private Swatch(int argb, int size) {
            this.argb = argb;
            setPreferredSize(new Dimension(size, size));
        }

        @Override
        protected void paintComponent(Graphics g) {
            PixelCanvas.paintChecker(g, 0, 0, getWidth(), getHeight(), 5);
            g.setColor(new Color(argb, true));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.DARK_GRAY);
            g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
        }
    }

    /** L'image en tailles 1, 2 et 4. */
    private final class Preview extends JPanel {
        private Preview() {
            setPreferredSize(new Dimension(150, 80));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int x = 0;
            for (int scale : new int[]{1, 2, 4}) {
                int w = canvas.image().getWidth() * scale, h = canvas.image().getHeight() * scale;
                PixelCanvas.paintChecker(g, x, 0, w, h, 4);
                g.drawImage(canvas.image(), x, 0, w, h, null);
                x += w + 8;
            }
        }
    }
}
