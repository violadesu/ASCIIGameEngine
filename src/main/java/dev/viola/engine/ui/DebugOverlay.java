package dev.viola.engine.ui;

import dev.viola.engine.core.grid.Grid;

import java.util.List;

/** Small developer overlay: writes diagnostic lines in the bottom-left corner. */
public final class DebugOverlay {

    private final Theme theme;

    public DebugOverlay() {
        this(Theme.DEFAULT);
    }

    public DebugOverlay(Theme theme) {
        this.theme = theme;
    }

    public void draw(Grid ui, List<String> lines) {
        int y = Math.max(0, ui.height() - lines.size());
        for (String line : lines) {
            if (y >= ui.height()) {
                break;
            }
            ui.drawText(0, y++, line, theme.dim(), theme.background());
        }
    }
}
