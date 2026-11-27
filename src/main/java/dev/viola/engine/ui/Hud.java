package dev.viola.engine.ui;
import dev.viola.engine.ui.widget.layout.Column;
import dev.viola.engine.ui.widget.layout.FocusManager;

import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;
import dev.viola.engine.event.KeyEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Right-anchored HUD panel that hosts a widget tree. It owns the background,
 * the title, layout, and focus; callers add widgets via {@link #content()}.
 *
 * <p>Focus model: Tab (handled by the scene) toggles focus into/out of the HUD;
 * while focused, Up/Down move between widgets and Enter activates them.
 */
public final class Hud {

    private static final Logger log = LogManager.getLogger(Hud.class);

    private final int width;
    private final String title;
    private final Column content = new Column();
    private final FocusManager focus = new FocusManager();
    private Theme theme = Theme.DEFAULT;
    private int lastChildrenHash;

    public Hud(int width, String title) {
        this.width = Math.max(4, width);
        this.title = title;
    }

    public Hud theme(Theme theme) {
        this.theme = theme;
        return this;
    }

    /** The widget tree. Add labels, buttons, lists, dividers. */
    public Column content() {
        return content;
    }

    public int width() {
        return width;
    }

    private int offsetX(Grid grid) {
        return Math.max(0, grid.width() - width);
    }

    public void draw(Grid grid) {
        int x = offsetX(grid);
        Rect area = new Rect(x, 0, Math.min(width, grid.width() - x), grid.height());
        grid.fillRect(area, Cell.blank(theme.text(), theme.background()));

        if (title != null && !title.isEmpty()) {
            // Focus is visible at a glance: the title switches to the highlight color.
            grid.drawText(x + 1, 0, title,
                    focus.hasFocus() ? theme.highlight() : theme.accent(), theme.background());
        }

        Rect contentArea = new Rect(x + 1, 2,
                Math.max(1, width - 2), Math.max(1, grid.height() - 3));
        content.layout(contentArea);

        // Rebuild focus only when the widget tree actually changed.
        int hash = content.children().hashCode();
        if (hash != lastChildrenHash) {
            lastChildrenHash = hash;
            focus.rebuild(content);
        }
        content.render(grid, theme);
    }

    public boolean hasFocus() {
        return focus.hasFocus();
    }

    public void toggleFocus() {
        if (focus.hasFocus()) {
            focus.blur();
            log.debug("HUD focus off");
        } else {
            focus.activate();
            log.debug("HUD focus on");
        }
    }

    /** Routes a key to the focused widget; returns false when the HUD is not focused. */
    public boolean handleKey(KeyEvent event) {
        return focus.handleKey(event);
    }
}
