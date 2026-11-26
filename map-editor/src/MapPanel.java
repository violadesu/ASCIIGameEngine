import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.Consumer;

/** Draws the map grid and paints tiles with the mouse, with undo/redo. */
public final class MapPanel extends JPanel {

    public enum Tool { BRUSH, FILL }

    /** One cell changed by an edit; grouped into strokes for undo. */
    private record CellChange(int x, int y, TileKind before, TileKind after) {
    }

    private static final int CELL_W = 14;
    private static final int CELL_H = 20;
    private static final Font FONT = new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private MapModel model;
    private TileKind brush = TileKind.FLOOR;
    private Tool tool = Tool.BRUSH;
    private int cursorX = -1;
    private int cursorY = -1;
    private Consumer<String> statusListener;

    private final Deque<List<CellChange>> undoStack = new ArrayDeque<>();
    private final Deque<List<CellChange>> redoStack = new ArrayDeque<>();
    private List<CellChange> currentStroke;

    public MapPanel(MapModel model) {
        this.model = model;
        setBackground(Color.BLACK);
        updatePreferredSize();

        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                onPressed(cellX(e), cellY(e));
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                onDragged(cellX(e), cellY(e));
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                endStroke();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                updateCursor(cellX(e), cellY(e));
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
    }

    public MapModel model() {
        return model;
    }

    public void setModel(MapModel model) {
        this.model = model;
        undoStack.clear();
        redoStack.clear();
        currentStroke = null;
        updatePreferredSize();
        revalidate();
        repaint();
    }

    public void setBrush(TileKind brush) {
        this.brush = brush;
        notifyStatus();
    }

    public void setTool(Tool tool) {
        this.tool = tool;
        notifyStatus();
    }

    public Tool tool() {
        return tool;
    }

    public void setStatusListener(Consumer<String> listener) {
        this.statusListener = listener;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public boolean undo() {
        if (undoStack.isEmpty()) {
            return false;
        }
        List<CellChange> stroke = undoStack.pop();
        for (int i = stroke.size() - 1; i >= 0; i--) {
            CellChange change = stroke.get(i);
            model.set(change.x(), change.y(), change.before());
        }
        redoStack.push(stroke);
        repaint();
        notifyStatus();
        return true;
    }

    public boolean redo() {
        if (redoStack.isEmpty()) {
            return false;
        }
        List<CellChange> stroke = redoStack.pop();
        for (CellChange change : stroke) {
            model.set(change.x(), change.y(), change.after());
        }
        undoStack.push(stroke);
        repaint();
        notifyStatus();
        return true;
    }

    private void onPressed(int x, int y) {
        cursorX = x;
        cursorY = y;
        if (tool == Tool.FILL) {
            floodFill(x, y);
            return;
        }
        currentStroke = new ArrayList<>();
        applyCell(x, y);
    }

    private void onDragged(int x, int y) {
        cursorX = x;
        cursorY = y;
        if (tool == Tool.BRUSH && currentStroke != null) {
            applyCell(x, y);
        }
        repaint();
    }

    private void endStroke() {
        if (currentStroke != null && !currentStroke.isEmpty()) {
            undoStack.push(currentStroke);
            redoStack.clear();
        }
        currentStroke = null;
        notifyStatus();
    }

    private void applyCell(int x, int y) {
        TileKind before = model.get(x, y);
        if (before == brush) {
            return;
        }
        model.set(x, y, brush);
        if (currentStroke != null) {
            currentStroke.add(new CellChange(x, y, before, brush));
        }
        repaint();
    }

    private void floodFill(int startX, int startY) {
        TileKind target = brush;
        TileKind original = model.get(startX, startY);
        if (original == target || startX < 0 || startY < 0
                || startX >= model.width() || startY >= model.height()) {
            return;
        }

        List<CellChange> changes = new ArrayList<>();
        boolean[][] visited = new boolean[model.height()][model.width()];
        Deque<int[]> stack = new ArrayDeque<>();
        stack.push(new int[]{startX, startY});

        while (!stack.isEmpty()) {
            int[] p = stack.pop();
            int x = p[0];
            int y = p[1];
            if (x < 0 || y < 0 || x >= model.width() || y >= model.height()
                    || visited[y][x] || model.get(x, y) != original) {
                continue;
            }
            visited[y][x] = true;
            changes.add(new CellChange(x, y, original, target));
            model.set(x, y, target);
            stack.push(new int[]{x + 1, y});
            stack.push(new int[]{x - 1, y});
            stack.push(new int[]{x, y + 1});
            stack.push(new int[]{x, y - 1});
        }

        if (!changes.isEmpty()) {
            undoStack.push(changes);
            redoStack.clear();
        }
        repaint();
        notifyStatus();
    }

    private void updateCursor(int x, int y) {
        if (x != cursorX || y != cursorY) {
            cursorX = x;
            cursorY = y;
            repaint();
            notifyStatus();
        }
    }

    private void notifyStatus() {
        if (statusListener != null) {
            statusListener.accept(String.format("(%d, %d)  brush=%s  tool=%s  undo=%d redo=%d",
                    cursorX, cursorY, brush.label,
                    tool == Tool.FILL ? "fill" : "brush",
                    undoStack.size(), redoStack.size()));
        }
    }

    private int cellX(MouseEvent e) {
        return Math.max(0, Math.min(model.width() - 1, e.getX() / CELL_W));
    }

    private int cellY(MouseEvent e) {
        return Math.max(0, Math.min(model.height() - 1, e.getY() / CELL_H));
    }

    private void updatePreferredSize() {
        setPreferredSize(new Dimension(model.width() * CELL_W, model.height() * CELL_H));
    }

    /** Call after the model was resized externally. */
    public void refreshSize() {
        updatePreferredSize();
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setFont(FONT);
        for (int y = 0; y < model.height(); y++) {
            for (int x = 0; x < model.width(); x++) {
                TileKind kind = model.get(x, y);
                g2.setColor(kind.color);
                g2.drawString(String.valueOf(kind.symbol), x * CELL_W + 2, y * CELL_H + 15);
            }
        }
        if (cursorX >= 0 && cursorX < model.width() && cursorY >= 0 && cursorY < model.height()) {
            g2.setColor(Color.WHITE);
            g2.drawRect(cursorX * CELL_W, cursorY * CELL_H, CELL_W - 1, CELL_H - 1);
        }
    }
}
