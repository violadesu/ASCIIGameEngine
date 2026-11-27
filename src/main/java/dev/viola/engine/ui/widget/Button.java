package dev.viola.engine.ui.widget;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;

/** A focusable row activated with Enter or Space. */
public final class Button extends Widget {

    private final String label;
    private final Runnable action;
    private boolean focused;

    public Button(String label, Runnable action) {
        this.label = label;
        this.action = action;
    }

    @Override
    public int preferredHeight() {
        return 1;
    }

    @Override
    public int preferredWidth() {
        return label.length() + 2;
    }

    @Override
    public boolean focusable() {
        return true;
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
        String text = (focused ? "> " : "  ") + label;
        ui.drawText(bounds.x(), bounds.y(), text,
                focused ? theme.highlight() : theme.text(), theme.background());
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        if (event.is(KeyType.ENTER) || event.isChar(' ')) {
            action.run();
            return true;
        }
        return false;
    }
}
