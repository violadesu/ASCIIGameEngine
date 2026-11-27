package dev.viola.engine.ui.widget;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;
import dev.viola.engine.event.KeyEvent;

/** Base class for UI widgets placed by a layout container. */
public abstract class Widget {

    protected Rect bounds = new Rect(0, 0, 0, 0);

    public Rect bounds() {
        return bounds;
    }

    public void setBounds(Rect bounds) {
        this.bounds = bounds;
    }

    /** Positions this widget; containers override to also assign child bounds. */
    public void layout(Rect area) {
        this.bounds = area;
    }

    /** Rows this widget needs when stacked in a column. */
    public abstract int preferredHeight();

    /** Columns this widget needs in a row; 0 means "take an equal share". */
    public int preferredWidth() {
        return 0;
    }

    public abstract void render(Grid ui, Theme theme);

    public boolean focusable() {
        return false;
    }

    public void onFocus() {
    }

    public void onBlur() {
    }

    /** Handles a key only when this widget has focus. */
    public boolean handleKey(KeyEvent event) {
        return false;
    }
}
