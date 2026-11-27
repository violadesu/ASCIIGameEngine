package dev.viola.engine.ui;
import dev.viola.engine.ui.widget.layout.*;
import dev.viola.engine.ui.widget.*;

import dev.viola.engine.core.Color;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The HUD fills the rightmost columns and hosts an interactive widget tree. */
class HudTest {

    @Test
    void fillsRightmostColumns() {
        Grid ui = new Grid(80, 30);
        Hud hud = new Hud(20, "STATUS");
        hud.draw(ui);

        assertEquals(Color.BLACK, ui.get(70, 10).bg());
        assertEquals('S', ui.get(61, 0).codepoint());
    }

    @Test
    void rendersWidgetTree() {
        Grid ui = new Grid(80, 30);
        Hud hud = new Hud(20, "STATUS");
        hud.content().add(new Label("HELLO"));
        hud.draw(ui);

        assertEquals('H', ui.get(61, 2).codepoint(), "content starts below the title");
    }

    @Test
    void tabTogglesFocusAndEnterActivates() {
        Grid ui = new Grid(80, 30);
        Hud hud = new Hud(20, "STATUS");
        AtomicBoolean clicked = new AtomicBoolean();
        hud.content().add(new Button("Go", () -> clicked.set(true)));
        hud.draw(ui);

        assertFalse(hud.hasFocus());
        hud.toggleFocus();
        assertTrue(hud.hasFocus());

        assertTrue(hud.handleKey(KeyEvent.of(KeyType.ENTER)));
        assertTrue(clicked.get(), "focused button activates on Enter");

        hud.toggleFocus();
        assertFalse(hud.hasFocus());
        assertFalse(hud.handleKey(KeyEvent.of(KeyType.ENTER)));
    }

    @Test
    void focusNavigatesBetweenButtons() {
        Grid ui = new Grid(80, 30);
        Hud hud = new Hud(20, "STATUS");
        AtomicBoolean a = new AtomicBoolean();
        AtomicBoolean b = new AtomicBoolean();
        hud.content().add(new Button("A", () -> a.set(true)));
        hud.content().add(new Button("B", () -> b.set(true)));
        hud.draw(ui);

        hud.toggleFocus();
        hud.handleKey(KeyEvent.of(KeyType.ENTER));
        assertTrue(a.get(), "first button is focused initially");
        assertFalse(b.get());

        hud.handleKey(KeyEvent.of(KeyType.DOWN));
        hud.handleKey(KeyEvent.of(KeyType.ENTER));
        assertTrue(b.get(), "Down moves focus to the second button");
    }
}
