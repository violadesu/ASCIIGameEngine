package dev.viola.engine.ui.widget;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A focusable list with a highlighted selection, keyboard navigation, and a
 * scrolling window. The selected row is filled with the highlight color; Enter
 * activates it through the callback (typically publishing an event).
 *
 * <p>The item source may be a {@link Supplier}, so the list reflects live data.
 */
public final class ListView extends Widget {

    private final Supplier<List<String>> source;
    private final int maxRows;
    private final Consumer<Integer> onActivate;

    private int selected;
    private int scrollTop;
    private boolean focused;

    public ListView(List<String> items, int maxRows, Consumer<Integer> onActivate) {
        this(() -> items, maxRows, onActivate);
    }

    public ListView(Supplier<List<String>> items, int maxRows, Consumer<Integer> onActivate) {
        this.source = items;
        this.maxRows = Math.max(1, maxRows);
        this.onActivate = onActivate;
    }

    public int selectedIndex() {
        return selected;
    }

    private List<String> items() {
        return source.get();
    }

    @Override
    public int preferredHeight() {
        return Math.min(items().size(), maxRows);
    }

    @Override
    public boolean focusable() {
        return !items().isEmpty();
    }

    @Override
    public void onFocus() {
        focused = true;
    }

    @Override
    public void onBlur() {
        focused = false;
    }

    @Override
    public void render(Grid ui, Theme theme) {
        List<String> items = items();
        if (items.isEmpty()) {
            return;
        }
        if (selected >= items.size()) {
            selected = items.size() - 1;
        }
        int rows = Math.min(items.size(), maxRows);
        for (int i = 0; i < rows; i++) {
            int index = scrollTop + i;
            if (index >= items.size()) {
                break;
            }
            boolean active = focused && index == selected;
            if (active) {
                for (int x = 0; x < bounds.w(); x++) {
                    ui.put(bounds.x() + x, bounds.y() + i,
                            new Cell(' ', theme.background(), theme.highlight()));
                }
            }
            String text = (active ? "> " : "  ") + items.get(index);
            ui.drawText(bounds.x(), bounds.y() + i, text,
                    active ? theme.background() : theme.text(),
                    active ? theme.highlight() : theme.background());
        }
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        List<String> items = items();
        if (items.isEmpty()) {
            return false;
        }
        if (event.is(KeyType.UP)) {
            if (selected == 0) {
                // At the top edge: let focus escape to the previous widget.
                return false;
            }
            selected--;
            ensureVisible();
            return true;
        }
        if (event.is(KeyType.DOWN)) {
            if (selected >= items.size() - 1) {
                // At the bottom edge: let focus escape to the next widget.
                return false;
            }
            selected++;
            ensureVisible();
            return true;
        }
        if (event.is(KeyType.ENTER)) {
            if (onActivate != null) {
                onActivate.accept(selected);
            }
            return true;
        }
        return false;
    }

    private void ensureVisible() {
        int rows = Math.min(items().size(), maxRows);
        if (selected < scrollTop) {
            scrollTop = selected;
        } else if (selected >= scrollTop + rows) {
            scrollTop = selected - rows + 1;
        }
    }
}
