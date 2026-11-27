package dev.viola.engine.core.grid;
import dev.viola.engine.core.*;

import java.util.Arrays;

/**
 * Back buffer of {@link Cell}s. Scenes draw into this; the renderer diffs it
 * against the previous frame and emits only changed cells.
 */
public final class Grid {

    private final int width;
    private final int height;
    private final Cell[] cells;

    private Color clearFg = Color.WHITE;
    private Color clearBg = Color.BLACK;
    private Rect clip;
    private final java.util.List<FloatGlyph> floatGlyphs = new java.util.ArrayList<>();

    public Grid(int width, int height) {
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.cells = new Cell[this.width * this.height];
        clear();
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public Rect bounds() {
        return new Rect(0, 0, width, height);
    }

    public void setClearColor(Color fg, Color bg) {
        this.clearFg = fg;
        this.clearBg = bg;
    }

    public void clear() {
        clear(clearFg, clearBg);
    }

    public void clear(Color fg, Color bg) {
        Arrays.fill(cells, Cell.blank(fg, bg));
        floatGlyphs.clear();
    }

    /** Adds a glyph drawn at a fractional grid position (sub-cell motion). */
    public void addFloatGlyph(double x, double y, Cell cell) {
        floatGlyphs.add(new FloatGlyph(x, y, cell));
    }

    public java.util.List<FloatGlyph> floatGlyphs() {
        return floatGlyphs;
    }

    /**
     * Fill every cell with one value, e.g. {@link Cell#EMPTY} for a transparent
     * layer. Also clears the float-glyph layer: this is called every frame on
     * the UI grid, so stale glyphs must not accumulate across frames.
     */
    public void clearTo(Cell cell) {
        Arrays.fill(cells, cell);
        floatGlyphs.clear();
    }


    public Cell get(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return Cell.blank(clearFg, clearBg);
        }
        return cells[y * width + x];
    }

    public void put(int x, int y, Cell c) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }
        if (clip != null && !clip.contains(x, y)) {
            return;
        }
        cells[y * width + x] = c;
    }

    /**
     * Cheap signature of the whole buffer. Backends use it to skip re-rendering
     * a layer whose contents have not changed.
     */
    public int contentHash() {
        int h = Arrays.hashCode(cells);
        for (FloatGlyph glyph : floatGlyphs) {
            h = 31 * h + Double.hashCode(glyph.x());
            h = 31 * h + Double.hashCode(glyph.y());
            h = 31 * h + glyph.cell().hashCode();
        }
        return h;
    }

    /** Current clip rectangle, or null when unclipped. */
    public Rect clip() {
        return clip;
    }

    /** Restricts drawing to {@code rect} until {@link #clearClip()} or replaced. */
    public void setClip(Rect rect) {
        this.clip = rect;
    }

    public void clearClip() {
        this.clip = null;
    }

    public void fillRect(Rect r, Cell c) {
        Rect clipped = r.intersect(bounds());
        for (int y = clipped.y(); y < clipped.bottom(); y++) {
            int row = y * width;
            for (int x = clipped.x(); x < clipped.right(); x++) {
                cells[row + x] = c;
            }
        }
    }

    public void drawBox(Rect r, BoxStyle s, Color fg, Color bg) {
        if (r.w() < 2 || r.h() < 2) {
            return;
        }
        int x0 = r.x();
        int y0 = r.y();
        int x1 = r.right() - 1;
        int y1 = r.bottom() - 1;
        for (int x = x0 + 1; x < x1; x++) {
            put(x, y0, new Cell(s.horizontal(), fg, bg));
            put(x, y1, new Cell(s.horizontal(), fg, bg));
        }
        for (int y = y0 + 1; y < y1; y++) {
            put(x0, y, new Cell(s.vertical(), fg, bg));
            put(x1, y, new Cell(s.vertical(), fg, bg));
        }
        put(x0, y0, new Cell(s.topLeft(), fg, bg));
        put(x1, y0, new Cell(s.topRight(), fg, bg));
        put(x0, y1, new Cell(s.bottomLeft(), fg, bg));
        put(x1, y1, new Cell(s.bottomRight(), fg, bg));
    }

    /**
     * Draw text at (x, y). Handles double-width glyphs. Text that would run past
     * the right edge is clipped; a wide glyph straddling the edge becomes a space.
     */
    public void drawText(int x, int y, String text, Color fg, Color bg) {
        if (y < 0 || y >= height) {
            return;
        }
        int cx = x;
        for (int i = 0; i < text.length(); ) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            int w = TextWidth.of(cp);
            if (w == 0) {
                continue;
            }
            if (cx >= width) {
                break;
            }
            if (cx >= 0) {
                if (w == 2 && cx + 1 >= width) {
                    put(cx, y, Cell.blank(fg, bg));
                } else {
                    put(cx, y, new Cell(cp, fg, bg));
                    if (w == 2) {
                        put(cx + 1, y, Cell.wideTail(bg));
                    }
                }
            }
            cx += w;
        }
    }

    public void drawText(int x, int y, String text) {
        drawText(x, y, text, clearFg, clearBg);
    }

    /** Draw text centered horizontally inside {@code r}. */
    public void drawTextCentered(Rect r, int y, String text, Color fg, Color bg) {
        drawText(r.x() + (r.w() - TextWidth.ofString(text)) / 2, y, text, fg, bg);
    }
}
