package dev.viola.engine.render;

import dev.viola.engine.core.Cell;
import dev.viola.engine.core.Color;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.TextWidth;
import dev.viola.engine.terminal.Terminal;

/**
 * Double-buffered ANSI renderer. Compares the current {@link Grid} against the
 * previously presented frame and emits only changed cells, coalescing color and
 * cursor state so a still screen costs a single flush with no escape traffic.
 */
public final class AnsiGridRenderer implements GridRenderer {

    private final Terminal terminal;
    private final StringBuilder sb = new StringBuilder(1 << 15);

    private Cell[] front;
    private int fw;
    private int fh;

    public AnsiGridRenderer(Terminal terminal) {
        this.terminal = terminal;
        this.fw = terminal.width();
        this.fh = terminal.height();
        this.front = new Cell[fw * fh];
    }

    @Override
    public void present(Grid grid) {
        if (grid.width() != fw || grid.height() != fh) {
            fw = grid.width();
            fh = grid.height();
            front = new Cell[fw * fh];
            terminal.clear();
        }

        sb.setLength(0);
        int curX = -1;
        int curY = -1;
        Color curFg = null;
        Color curBg = null;

        for (int y = 0; y < fh; y++) {
            for (int x = 0; x < fw; x++) {
                int i = y * fw + x;
                Cell c = grid.get(x, y);
                if (c.equals(front[i])) {
                    continue;
                }
                front[i] = c;

                if (c.isWideTail()) {
                    // The terminal already advanced past the glyph's second column.
                    continue;
                }
                if (x != curX || y != curY) {
                    appendCursor(sb, x, y);
                }
                if (!c.fg().equals(curFg)) {
                    appendFg(sb, c.fg());
                    curFg = c.fg();
                }
                if (!c.bg().equals(curBg)) {
                    appendBg(sb, c.bg());
                    curBg = c.bg();
                }
                sb.appendCodePoint(c.codepoint());
                curX = x + TextWidth.of(c.codepoint());
                curY = y;
            }
        }

        if (sb.length() > 0) {
            terminal.write(sb.toString());
        }
        terminal.flush();
    }

    private static void appendCursor(StringBuilder out, int x, int y) {
        out.append("\u001b[").append(y + 1).append(';').append(x + 1).append('H');
    }

    private static void appendFg(StringBuilder out, Color c) {
        out.append("\u001b[38;2;").append(c.r()).append(';').append(c.g()).append(';').append(c.b()).append('m');
    }

    private static void appendBg(StringBuilder out, Color c) {
        out.append("\u001b[48;2;").append(c.r()).append(';').append(c.g()).append(';').append(c.b()).append('m');
    }
}
