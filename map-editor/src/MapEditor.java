import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JToggleButton;
import javax.swing.JToolBar;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.BorderLayout;
import java.awt.KeyEventDispatcher;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;

/**
 * Standalone Swing map editor.
 *
 * <p>Toolbar: terrain presets, brush/fill tool, New / Options / Save / Load.
 * Mouse paints; Ctrl+Z / Ctrl+Y undo and redo.
 */
public final class MapEditor {

    private MapEditor() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MapEditor::createAndShow);
    }

    private static void createAndShow() {
        MapModel model = new MapModel(80, 30);
        MapPanel panel = new MapPanel(model);

        JLabel status = new JLabel("Ready");
        panel.setStatusListener(status::setText);
        panel.setBrush(TileKind.FLOOR);

        JToolBar toolbar = new JToolBar();
        toolbar.setFloatable(false);

        ButtonGroup tiles = new ButtonGroup();
        for (TileKind kind : TileKind.values()) {
            JToggleButton button = new JToggleButton(kind.symbol + " " + kind.label);
            button.setForeground(kind.color.darker());
            button.addActionListener(e -> panel.setBrush(kind));
            tiles.add(button);
            toolbar.add(button);
            if (kind == TileKind.FLOOR) {
                button.setSelected(true);
            }
        }

        toolbar.addSeparator();
        ButtonGroup tools = new ButtonGroup();
        JToggleButton brush = new JToggleButton("Brush");
        brush.setSelected(true);
        brush.addActionListener(e -> panel.setTool(MapPanel.Tool.BRUSH));
        JToggleButton fill = new JToggleButton("Fill");
        fill.addActionListener(e -> panel.setTool(MapPanel.Tool.FILL));
        tools.add(brush);
        tools.add(fill);
        toolbar.add(brush);
        toolbar.add(fill);

        toolbar.addSeparator();
        toolbar.add(actionButton("Undo", panel::undo));
        toolbar.add(actionButton("Redo", panel::redo));
        toolbar.addSeparator();
        toolbar.add(actionButton("New…", () -> newMap(panel)));
        toolbar.add(actionButton("Options…", () -> options(panel)));
        toolbar.add(actionButton("Save…", () -> save(panel)));
        toolbar.add(actionButton("Load…", () -> load(panel)));

        // Global shortcuts work regardless of which component has focus.
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addKeyEventDispatcher(new KeyEventDispatcher() {
            @Override
            public boolean dispatchKeyEvent(KeyEvent e) {
                if (e.getID() != KeyEvent.KEY_PRESSED || !e.isControlDown()) {
                    return false;
                }
                if (e.getKeyCode() == KeyEvent.VK_Z) {
                    panel.undo();
                    return true;
                }
                if (e.getKeyCode() == KeyEvent.VK_Y) {
                    panel.redo();
                    return true;
                }
                return false;
            }
        });

        JFrame frame = new JFrame("ASCII Map Editor");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(toolbar, BorderLayout.NORTH);
        frame.add(new JScrollPane(panel), BorderLayout.CENTER);
        frame.add(status, BorderLayout.SOUTH);
        frame.pack();
        frame.setSize(Math.min(1200, Math.max(720, frame.getWidth() + 60)),
                Math.min(800, Math.max(420, frame.getHeight() + 80)));
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        // Make Ctrl+Z work even before the user clicks into the canvas.
        SwingUtilities.invokeLater(panel::requestFocusInWindow);
    }

    private static JButton actionButton(String label, Runnable action) {
        JButton button = new JButton(label);
        button.addActionListener(e -> action.run());
        return button;
    }

    private static void newMap(MapPanel panel) {
        Integer width = askInt(panel, "Width:", String.valueOf(panel.model().width()));
        if (width == null) {
            return;
        }
        Integer height = askInt(panel, "Height:", String.valueOf(panel.model().height()));
        if (height == null) {
            return;
        }
        panel.setModel(new MapModel(width, height));
    }

    /** Adjusts the canvas size while keeping existing content. */
    private static void options(MapPanel panel) {
        MapModel model = panel.model();
        Integer width = askInt(panel, "Map width:", String.valueOf(model.width()));
        if (width == null) {
            return;
        }
        Integer height = askInt(panel, "Map height:", String.valueOf(model.height()));
        if (height == null) {
            return;
        }
        model.resize(width, height);
        panel.refreshSize();
    }

    private static Integer askInt(MapPanel panel, String message, String initial) {
        String input = JOptionPane.showInputDialog(panel, message, initial);
        if (input == null) {
            return null;
        }
        try {
            int value = Integer.parseInt(input.trim());
            if (value < 1) {
                JOptionPane.showMessageDialog(panel, "Value must be at least 1.");
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(panel, "Please enter an integer.");
            return null;
        }
    }

    private static void save(MapPanel panel) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Map text (*.txt)", "txt"));
        if (chooser.showSaveDialog(panel) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = chooser.getSelectedFile();
        try {
            panel.model().save(file.toPath());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(panel, "Save failed: " + e.getMessage());
        }
    }

    private static void load(MapPanel panel) {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Map text (*.txt)", "txt"));
        if (chooser.showOpenDialog(panel) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        try {
            panel.setModel(MapModel.load(chooser.getSelectedFile().toPath()));
        } catch (IOException e) {
            JOptionPane.showMessageDialog(panel, "Load failed: " + e.getMessage());
        }
    }
}
