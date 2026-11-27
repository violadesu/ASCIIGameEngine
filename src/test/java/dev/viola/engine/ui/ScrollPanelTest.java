package dev.viola.engine.ui;
import dev.viola.engine.ui.widget.layout.*;
import dev.viola.engine.ui.widget.*;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScrollPanelTest {

    private static Column fiveRows() {
        return new Column().spacing(0)
                .add(new Label("A"))
                .add(new Label("B"))
                .add(new Label("C"))
                .add(new Label("D"))
                .add(new Label("E"));
    }

    @Test
    void clipsContentToViewport() {
        Grid grid = new Grid(10, 5);
        ScrollPanel panel = new ScrollPanel(fiveRows(), 2);
        panel.layout(new Rect(0, 0, 10, 2));

        panel.render(grid, Theme.DEFAULT);

        assertTrue(contains(grid, 'A'));
        assertTrue(contains(grid, 'B'));
        assertFalse(contains(grid, 'C'), "third row is outside the viewport");
    }

    @Test
    void scrollingRevealsLaterRows() {
        Grid grid = new Grid(10, 5);
        ScrollPanel panel = new ScrollPanel(fiveRows(), 2);
        panel.layout(new Rect(0, 0, 10, 2));

        panel.scrollBy(2);
        panel.render(grid, Theme.DEFAULT);

        assertFalse(contains(grid, 'A'), "first row scrolled away");
        assertTrue(contains(grid, 'C'));
        assertTrue(contains(grid, 'D'));
    }

    @Test
    void scrollClampsToBounds() {
        ScrollPanel panel = new ScrollPanel(fiveRows(), 2);
        panel.layout(new Rect(0, 0, 10, 2));

        panel.scrollBy(-5);
        assertEquals(0, panel.scrollTop());

        panel.scrollBy(100);
        assertEquals(3, panel.scrollTop(), "5 rows - 2 visible");
    }

    @Test
    void isFocusableAndScrollsWithArrowKeys() {
        ScrollPanel panel = new ScrollPanel(fiveRows(), 2);
        panel.layout(new Rect(0, 0, 10, 2));

        assertTrue(panel.focusable());
        panel.onFocus();
        assertTrue(panel.handleKey(KeyEvent.of(KeyType.DOWN)));
        assertTrue(panel.handleKey(KeyEvent.of(KeyType.DOWN)));
        assertEquals(2, panel.scrollTop());

        assertTrue(panel.handleKey(KeyEvent.of(KeyType.UP)));
        assertEquals(1, panel.scrollTop());
    }

    @Test
    void enterTogglesExpandedHeight() {
        ScrollPanel panel = new ScrollPanel(fiveRows(), 2);
        int collapsed = panel.preferredHeight();
        assertEquals(2, collapsed);

        assertTrue(panel.handleKey(KeyEvent.of(KeyType.ENTER)));
        assertTrue(panel.isExpanded());
        assertEquals(5, panel.preferredHeight(), "all five rows fit when expanded");

        panel.handleKey(KeyEvent.of(KeyType.ENTER));
        assertFalse(panel.isExpanded());
        assertEquals(2, panel.preferredHeight());
    }

    @Test
    void emptyContentIsNotFocusable() {
        ScrollPanel panel = new ScrollPanel(new Column(), 3);
        assertFalse(panel.focusable());
    }

    @Test
    void clipIsRestored() {
        Grid grid = new Grid(10, 5);
        ScrollPanel panel = new ScrollPanel(fiveRows(), 2);
        panel.layout(new Rect(0, 0, 10, 2));

        panel.render(grid, Theme.DEFAULT);

        assertEquals(null, grid.clip(), "clip must not leak outside the panel");
    }

    private static boolean contains(Grid grid, int codepoint) {
        for (int y = 0; y < grid.height(); y++) {
            for (int x = 0; x < grid.width(); x++) {
                if (grid.get(x, y).codepoint() == codepoint) {
                    return true;
                }
            }
        }
        return false;
    }
}
