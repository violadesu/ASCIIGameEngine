package dev.viola.engine.ui.widget.layout;
import dev.viola.engine.ui.widget.*;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;

import java.util.ArrayList;
import java.util.List;

/**
 * Lays children out horizontally. Children with a positive
 * {@link Widget#preferredWidth()} keep that width; flexible children (0) split
 * the remaining space equally.
 */
public final class Row extends Widget {

    private final List<Widget> children = new ArrayList<>();
    private int spacing = 1;

    public Row add(Widget widget) {
        children.add(widget);
        return this;
    }

    public Row spacing(int rows) {
        this.spacing = Math.max(0, rows);
        return this;
    }

    public List<Widget> children() {
        return children;
    }

    @Override
    public int preferredHeight() {
        int h = 1;
        for (Widget child : children) {
            h = Math.max(h, child.preferredHeight());
        }
        return h;
    }

    @Override
    public int preferredWidth() {
        int w = 0;
        for (Widget child : children) {
            int cw = child.preferredWidth();
            if (cw <= 0) {
                return 0;
            }
            w += cw;
        }
        return w + spacing * Math.max(0, children.size() - 1);
    }

    public void layout(Rect area) {
        this.bounds = area;
        int fixed = spacing * Math.max(0, children.size() - 1);
        int flexible = 0;
        for (Widget child : children) {
            int cw = child.preferredWidth();
            if (cw > 0) {
                fixed += cw;
            } else {
                flexible++;
            }
        }
        int flexibleWidth = flexible > 0 ? Math.max(1, (area.w() - fixed) / flexible) : 0;

        int x = area.x();
        for (Widget child : children) {
            int cw = child.preferredWidth();
            int w = cw > 0 ? cw : flexibleWidth;
            child.layout(new Rect(x, area.y(), w, child.preferredHeight()));
            x += w + spacing;
        }
    }

    @Override
    public void render(Grid ui, Theme theme) {
        for (Widget child : children) {
            child.render(ui, theme);
        }
    }
}
