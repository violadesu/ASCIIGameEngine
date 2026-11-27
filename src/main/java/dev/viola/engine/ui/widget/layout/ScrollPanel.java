package dev.viola.engine.ui.widget.layout;
import dev.viola.engine.ui.widget.*;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;

/**
 * An interactive scrolling panel for read-only long content. It is focusable:
 * while focused, Up/Down move the scroll position, PageUp/PageDown jump, and
 * Enter expands or collapses the panel.
 *
 * <p>Division of responsibility: use {@code ScrollPanel} for read-only text
 * (logs, descriptions); use {@link ListView} for selectable lists that report
 * activation back to the game.
 */
public final class ScrollPanel extends Widget {

    private static final int EXPANDED_HEIGHT = 12;

    private final Column content;
    private final int collapsedHeight;
    private boolean expanded;
    private int scrollTop;

    public ScrollPanel(Column content, int collapsedHeight) {
        this.content = content;
        this.collapsedHeight = Math.max(1, collapsedHeight);
    }

    public Column content() {
        return content;
    }

    public int scrollTop() {
        return scrollTop;
    }

    public boolean isExpanded() {
        return expanded;
    }

    @Override
    public int preferredHeight() {
        if (!expanded) {
            return collapsedHeight;
        }
        return Math.min(content.preferredHeight(), EXPANDED_HEIGHT);
    }

    @Override
    public boolean focusable() {
        return !content.children().isEmpty();
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        if (event.is(KeyType.UP)) {
            scrollBy(-1);
            return true;
        }
        if (event.is(KeyType.DOWN)) {
            scrollBy(1);
            return true;
        }
        if (event.is(KeyType.PAGE_UP)) {
            scrollBy(-Math.max(1, bounds.h() - 1));
            return true;
        }
        if (event.is(KeyType.PAGE_DOWN)) {
            scrollBy(Math.max(1, bounds.h() - 1));
            return true;
        }
        if (event.is(KeyType.ENTER)) {
            expanded = !expanded;
            return true;
        }
        return false;
    }

    @Override
    public void layout(Rect area) {
        this.bounds = area;
    }

    @Override
    public void render(Grid ui, Theme theme) {
        int contentHeight = content.preferredHeight();
        int maxScroll = Math.max(0, contentHeight - bounds.h());
        if (scrollTop > maxScroll) {
            scrollTop = maxScroll;
        }

        Rect view = new Rect(bounds.x(), bounds.y(),
                Math.max(1, bounds.w() - (contentHeight > bounds.h() ? 1 : 0)), bounds.h());
        content.layout(new Rect(view.x(), view.y() - scrollTop, view.w(), contentHeight));

        Rect previousClip = ui.clip();
        ui.setClip(view);
        content.render(ui, theme);
        ui.setClip(previousClip);
    }

    public void scrollBy(int delta) {
        int maxScroll = Math.max(0, content.preferredHeight() - bounds.h());
        scrollTop = Math.max(0, Math.min(maxScroll, scrollTop + delta));
    }

    public void scrollToTop() {
        scrollTop = 0;
    }
}
