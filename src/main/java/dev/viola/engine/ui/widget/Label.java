package dev.viola.engine.ui.widget;
import dev.viola.engine.ui.Theme;

import dev.viola.engine.core.Color;
import dev.viola.engine.core.grid.Grid;

import java.util.function.Supplier;

/** A single line of text, optionally bound to a dynamic value. */
public final class Label extends Widget {

    private final Supplier<String> text;
    private final Color color;

    public Label(String text) {
        this(() -> text, null);
    }

    public Label(Supplier<String> text) {
        this(text, null);
    }

    public Label(Supplier<String> text, Color color) {
        this.text = text;
        this.color = color;
    }

    @Override
    public int preferredHeight() {
        return 1;
    }

    @Override
    public void render(Grid ui, Theme theme) {
        String value = text.get();
        if (value == null || value.isEmpty()) {
            return;
        }
        ui.drawText(bounds.x(), bounds.y(), value,
                color != null ? color : theme.text(), theme.background());
    }
}
