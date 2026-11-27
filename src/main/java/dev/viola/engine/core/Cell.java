package dev.viola.engine.core;

/**
 * One terminal cell. {@link #EMPTY} marks a transparent cell that backends must
 * skip entirely — used by the UI layer so overlays do not hide the game.
 */
public record Cell(int codepoint, Color fg, Color bg) {

    public static final int SPACE = ' ';
    public static final int WIDE_TAIL = 0;

    /** Transparent cell: nothing is drawn here. */
    public static final Cell EMPTY = new Cell(0, null, null);

    public static Cell blank(Color fg, Color bg) {
        return new Cell(SPACE, fg, bg);
    }

    public static Cell wideTail(Color bg) {
        return new Cell(WIDE_TAIL, bg, bg);
    }

    public boolean isEmpty() {
        return fg == null;
    }

    public boolean isWideTail() {
        return codepoint == WIDE_TAIL && fg != null;
    }
}
