package dev.viola.engine.ui.widget.layout;
import dev.viola.engine.ui.widget.*;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;

import java.util.ArrayList;
import java.util.List;

/**
 * Tracks focus among the focusable widgets of a tree. Up/Down move focus;
 * other keys go to the focused widget.
 */
public final class FocusManager {

    private final List<Widget> focusables = new ArrayList<>();
    private int index = -1;
    private boolean active;

    public void rebuild(Widget root) {
        focusables.clear();
        collect(root);
        if (index >= focusables.size()) {
            index = focusables.size() - 1;
        }
    }

    private void collect(Widget widget) {
        if (widget.focusable()) {
            focusables.add(widget);
        }
        if (widget instanceof Column column) {
            for (Widget child : column.children()) {
                collect(child);
            }
        } else if (widget instanceof Row row) {
            for (Widget child : row.children()) {
                collect(child);
            }
        } else if (widget instanceof ScrollPanel panel) {
            collect(panel.content());
        }
    }

    public boolean hasFocus() {
        return active;
    }

    public Widget focused() {
        return index >= 0 && index < focusables.size() ? focusables.get(index) : null;
    }

    public void activate() {
        if (focusables.isEmpty()) {
            return;
        }
        active = true;
        setIndex(index < 0 ? 0 : index);
    }

    public void blur() {
        active = false;
        if (index >= 0 && index < focusables.size()) {
            focusables.get(index).onBlur();
        }
    }

    public void next() {
        if (focusables.isEmpty()) {
            return;
        }
        setIndex((index + 1) % focusables.size());
    }

    public void previous() {
        if (focusables.isEmpty()) {
            return;
        }
        setIndex((index - 1 + focusables.size()) % focusables.size());
    }

    public boolean handleKey(KeyEvent event) {
        if (!active) {
            return false;
        }
        // Let the focused widget handle the key first: a ListView consumes
        // Up/Down for its own cursor, while a Button leaves them to us.
        Widget widget = focused();
        if (widget != null && widget.handleKey(event)) {
            return true;
        }
        if (event.is(KeyType.TAB) || event.is(KeyType.DOWN) || event.is(KeyType.RIGHT)) {
            next();
            return true;
        }
        if (event.is(KeyType.UP) || event.is(KeyType.LEFT)) {
            previous();
            return true;
        }
        return false;
    }

    private void setIndex(int newIndex) {
        if (index >= 0 && index < focusables.size()) {
            focusables.get(index).onBlur();
        }
        index = newIndex;
        if (index >= 0 && index < focusables.size()) {
            focusables.get(index).onFocus();
        }
    }
}
