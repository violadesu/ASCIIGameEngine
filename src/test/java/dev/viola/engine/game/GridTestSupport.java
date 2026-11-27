package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.core.grid.Grid;

/** Helpers for inspecting a rendered grid without touching private state. */
final class GridTestSupport {

    private GridTestSupport() {
    }

    static int[] findGlyph(Grid grid, int codepoint) {
        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                if (grid.get(x, y).codepoint() == codepoint) {
                    return new int[]{x, y};
                }
            }
        }
        return null;
    }

    static boolean containsText(Grid grid, String text) {
        for (int y = 0; y < grid.height(); y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < grid.width(); x++) {
                line.appendCodePoint(grid.get(x, y).codepoint());
            }
            if (line.toString().contains(text)) {
                return true;
            }
        }
        return false;
    }
}
