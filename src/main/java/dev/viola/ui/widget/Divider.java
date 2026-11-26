package dev.viola.ui.widget;
import dev.viola.ui.Theme;

import dev.viola.core.Cell;
import dev.viola.core.grid.Grid;

/** A horizontal rule. */
public final class Divider extends Widget {

    @Override
    public int preferredHeight() {
        return 1;
    }

    @Override
    public void render(Grid ui, Theme theme) {
        for (int x = 0; x < bounds.w(); x++) {
            ui.put(bounds.x() + x, bounds.y(), new Cell('─', theme.dim(), theme.background()));
        }
    }
}
