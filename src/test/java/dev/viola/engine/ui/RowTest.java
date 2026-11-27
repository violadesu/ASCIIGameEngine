package dev.viola.engine.ui;
import dev.viola.engine.ui.widget.layout.*;
import dev.viola.engine.ui.widget.*;

import dev.viola.engine.core.Rect;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RowTest {

    @Test
    void laysOutFixedAndFlexibleChildren() {
        Row row = new Row()
                .add(new Button("OK", () -> { }))
                .add(new Label("X"));

        row.layout(new Rect(0, 0, 20, 1));

        assertEquals(0, row.children().get(0).bounds().x());
        assertEquals(4, row.children().get(0).bounds().w(), "label + prefix");

        assertEquals(5, row.children().get(1).bounds().x(), "after button plus spacing");
        assertEquals(15, row.children().get(1).bounds().w(), "remaining space");
    }

    @Test
    void preferredWidthIsSumWhenAllFixed() {
        Row row = new Row()
                .add(new Button("AB", () -> { }))
                .add(new Button("CD", () -> { }));

        assertEquals(4 + 1 + 4, row.preferredWidth());
    }

    @Test
    void flexibleChildMakesRowFlexible() {
        Row row = new Row()
                .add(new Button("AB", () -> { }))
                .add(new Label("x"));

        assertEquals(0, row.preferredWidth(), "contains a flexible child");
    }

    @Test
    void heightIsTallestChild() {
        Row row = new Row()
                .add(new Label("a"))
                .add(new ListView(java.util.List.of("1", "2", "3"), 3, i -> { }));

        assertEquals(3, row.preferredHeight());
    }
}
