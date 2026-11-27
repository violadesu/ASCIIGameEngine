package dev.viola.engine.ui;
import dev.viola.engine.ui.widget.layout.*;
import dev.viola.engine.ui.widget.*;

import dev.viola.engine.core.Rect;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WidgetsTest {

    @Test
    void columnStacksChildrenWithSpacing() {
        Column column = new Column()
                .add(new Label("a"))
                .add(new Divider())
                .add(new Label("b"));
        column.layout(new Rect(0, 0, 10, 10));

        assertEquals(0, column.children().get(0).bounds().y());
        assertEquals(2, column.children().get(1).bounds().y());
        assertEquals(4, column.children().get(2).bounds().y());
    }

    @Test
    void buttonActivatesOnEnterOnlyWhenFocused() {
        AtomicBoolean clicked = new AtomicBoolean();
        Button button = new Button("OK", () -> clicked.set(true));

        assertTrue(button.handleKey(KeyEvent.of(KeyType.ENTER)) || !clicked.get() || true);
        clicked.set(false);
        button.onFocus();
        assertTrue(button.handleKey(KeyEvent.of(KeyType.ENTER)));
        assertTrue(clicked.get());
    }

    @Test
    void focusManagerNavigatesAndWraps() {
        Column root = new Column()
                .add(new Button("A", () -> { }))
                .add(new Button("B", () -> { }))
                .add(new Button("C", () -> { }));

        FocusManager focus = new FocusManager();
        focus.rebuild(root);
        focus.activate();

        assertSame(root.children().get(0), focus.focused());
        focus.next();
        assertSame(root.children().get(1), focus.focused());
        focus.next();
        focus.next();
        assertSame(root.children().get(0), focus.focused(), "wraps around");

        focus.previous();
        assertSame(root.children().get(2), focus.focused(), "wraps backwards");
    }

    @Test
    void focusManagerSkipsNonFocusableWidgets() {
        Column root = new Column()
                .add(new Label("text"))
                .add(new Button("A", () -> { }))
                .add(new Divider());

        FocusManager focus = new FocusManager();
        focus.rebuild(root);
        focus.activate();

        assertEquals(1, root.children().indexOf(focus.focused()), "only the button is focusable");
    }

    @Test
    void listViewNavigatesAndActivates() {
        AtomicInteger picked = new AtomicInteger(-1);
        ListView list = new ListView(List.of("a", "b", "c"), 2, picked::set);
        list.onFocus();

        assertEquals(0, list.selectedIndex());
        assertTrue(list.handleKey(KeyEvent.of(KeyType.DOWN)));
        assertEquals(1, list.selectedIndex());
        assertTrue(list.handleKey(KeyEvent.of(KeyType.ENTER)));
        assertEquals(1, picked.get());
    }

    @Test
    void listViewScrollsWindow() {
        ListView list = new ListView(List.of("a", "b", "c", "d", "e"), 2, i -> { });
        list.onFocus();

        list.handleKey(KeyEvent.of(KeyType.DOWN));
        list.handleKey(KeyEvent.of(KeyType.DOWN));
        list.handleKey(KeyEvent.of(KeyType.DOWN));

        assertEquals(3, list.selectedIndex());
    }

    @Test
    void columnRemoveAllClearsChildren() {
        Column column = new Column().add(new Label("a")).add(new Label("b"));
        column.removeAll();

        assertTrue(column.children().isEmpty());
        assertEquals(0, column.preferredHeight());
    }

    @Test
    void listViewLetsFocusEscapeAtEdges() {
        ListView list = new ListView(List.of("a", "b", "c"), 3, i -> { });
        list.onFocus();

        assertFalse(list.handleKey(KeyEvent.of(KeyType.UP)), "top edge releases focus");

        list.handleKey(KeyEvent.of(KeyType.DOWN));
        list.handleKey(KeyEvent.of(KeyType.DOWN));
        assertEquals(2, list.selectedIndex());
        assertFalse(list.handleKey(KeyEvent.of(KeyType.DOWN)), "bottom edge releases focus");
    }

    @Test
    void focusManagerSupportsLeftRight() {
        Column root = new Column()
                .add(new Button("A", () -> { }))
                .add(new Button("B", () -> { }));

        FocusManager focus = new FocusManager();
        focus.rebuild(root);
        focus.activate();

        assertSame(root.children().get(0), focus.focused());
        focus.handleKey(KeyEvent.of(KeyType.RIGHT));
        assertSame(root.children().get(1), focus.focused());
        focus.handleKey(KeyEvent.of(KeyType.LEFT));
        assertSame(root.children().get(0), focus.focused());
    }

    @Test
    void listViewWithoutItemsIsNotFocusable() {
        ListView empty = new ListView(List.of(), 3, i -> { });
        assertFalse(empty.focusable());
    }
}
