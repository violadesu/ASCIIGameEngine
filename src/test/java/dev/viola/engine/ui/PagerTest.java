package dev.viola.engine.ui;
import dev.viola.engine.ui.widget.layout.*;
import dev.viola.engine.ui.widget.*;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PagerTest {

    @Test
    void splitsLinesIntoPages() {
        Pager pager = new Pager(List.of("a", "b", "c", "d", "e"), 2);

        assertEquals(3, pager.count());
        assertEquals(List.of("a", "b"), pager.current());
        assertEquals(1, pager.displayIndex());

        assertTrue(pager.next());
        assertEquals(List.of("c", "d"), pager.current());
        assertTrue(pager.next());
        assertEquals(List.of("e"), pager.current());
        assertTrue(pager.isLast());
        assertFalse(pager.hasNext());
        assertFalse(pager.next());
    }

    @Test
    void emptyListIsOneEmptyPage() {
        Pager pager = new Pager(List.of(), 5);
        assertEquals(1, pager.count());
        assertTrue(pager.current().isEmpty());
        assertTrue(pager.isFirst());
        assertTrue(pager.isLast());
    }

    @Test
    void previousStopsAtFirstPage() {
        Pager pager = new Pager(List.of("a", "b", "c"), 1);
        assertFalse(pager.previous());
        assertTrue(pager.next());
        assertTrue(pager.previous());
        assertTrue(pager.isFirst());
    }

    @Test
    void pageSizeIsAtLeastOne() {
        Pager pager = new Pager(List.of("a", "b"), 0);
        assertEquals(2, pager.count());
    }
}
