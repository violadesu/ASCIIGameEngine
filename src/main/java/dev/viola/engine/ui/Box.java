package dev.viola.engine.ui;

import dev.viola.engine.core.BoxStyle;
import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;

/**
 * A styled rectangle used by UI scenes: background fill, border, and an optional
 * centered title. Position and size are whatever {@link Rect} you give it.
 */
public final class Box {

    private Theme theme = Theme.DEFAULT;
    private Rect rect;
    private BoxStyle style = BoxStyle.DOUBLE;
    private String title;

    public Box(Rect rect) {
        this.rect = rect;
    }

    public Box theme(Theme theme) {
        this.theme = theme;
        return this;
    }

    public Box rect(Rect rect) {
        this.rect = rect;
        return this;
    }

    public Box style(BoxStyle style) {
        this.style = style;
        return this;
    }

    public Box title(String title) {
        this.title = title;
        return this;
    }

    public Rect rect() {
        return rect;
    }

    public Theme theme() {
        return theme;
    }

    public void draw(Grid grid) {
        grid.fillRect(rect, Cell.blank(theme.text(), theme.background()));
        grid.drawBox(rect, style, theme.border(), theme.background());
        if (title != null && !title.isEmpty()) {
            grid.drawTextCentered(rect, rect.y(), " " + title + " ",
                    theme.highlight(), theme.background());
        }
    }
}
