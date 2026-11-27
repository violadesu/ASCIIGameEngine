package dev.viola.engine.ui.widget.layout;
import dev.viola.engine.ui.widget.*;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;

import java.util.ArrayList;
import java.util.List;

/** Stacks children vertically and assigns their bounds. */
public final class Column extends Widget {

    private final List<Widget> children = new ArrayList<>();
    private int spacing = 1;

    public Column add(Widget widget) {
        children.add(widget);
        return this;
    }

    public Column spacing(int rows) {
        this.spacing = Math.max(0, rows);
        return this;
    }

    public List<Widget> children() {
        return children;
    }

    /** Removes every child, e.g. before rebuilding a dynamic list. */
    public void removeAll() {
        children.clear();
    }

    @Override
    public int preferredHeight() {
        if (children.isEmpty()) {
            return 0;
        }
        int h = 0;
        for (Widget child : children) {
            h += child.preferredHeight() + spacing;
        }
        return h - spacing;
    }

    /** Assigns bounds to children and lets nested containers lay out their own. */
    public void layout(Rect area) {
        this.bounds = area;
        int y = area.y();
        for (Widget child : children) {
            int h = child.preferredHeight();
            child.layout(new Rect(area.x(), y, area.w(), h));
            y += h + spacing;
        }
    }

    @Override
    public void render(Grid ui, Theme theme) {
        for (Widget child : children) {
            child.render(ui, theme);
        }
    }
}
