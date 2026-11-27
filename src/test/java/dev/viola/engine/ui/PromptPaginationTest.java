package dev.viola.engine.ui;
import dev.viola.engine.ui.widget.layout.*;
import dev.viola.engine.ui.widget.*;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PromptPaginationTest {

    @Test
    void pagesLongContent() {
        List<String> lines = new ArrayList<>();
        for (int i = 1; i <= 40; i++) {
            lines.add("line " + i);
        }

        Grid grid = new Grid(80, 20);
        Prompt prompt = new Prompt("Title", lines, List.of("OK"));

        prompt.renderUi(grid, 0.016);
        assertTrue(containsText(grid, "line 12"), "first page should end at line 12");
        assertFalse(containsText(grid, "line 13"), "second page content must not leak");
        assertTrue(containsText(grid, "1/"), "page indicator should render");

        prompt.handleKey(KeyEvent.of(KeyType.PAGE_DOWN));
        grid.clear();
        prompt.renderUi(grid, 0.016);
        assertTrue(containsText(grid, "line 13"), "second page starts at line 13");
        assertFalse(containsText(grid, "line 12"), "first page content is gone");
        assertTrue(containsText(grid, "2/"));
    }

    @Test
    void pageUpReturnsToFirstPage() {
        List<String> lines = new ArrayList<>();
        for (int i = 1; i <= 40; i++) {
            lines.add("line " + i);
        }

        Grid grid = new Grid(80, 20);
        Prompt prompt = new Prompt("Title", lines, List.of("OK"));
        prompt.renderUi(grid, 0.016);

        prompt.handleKey(KeyEvent.of(KeyType.PAGE_DOWN));
        prompt.handleKey(KeyEvent.of(KeyType.PAGE_UP));
        grid.clear();
        prompt.renderUi(grid, 0.016);

        assertTrue(containsText(grid, "line 1"));
        assertTrue(containsText(grid, "1/"));
    }

    private static boolean containsText(Grid grid, String text) {
        for (int y = 0; y < grid.height(); y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < grid.width(); x++) {
                line.appendCodePoint(grid.get(x, y).codepoint());
            }
            if (line.toString().contains(text)) {
                return true;
            }
        }
        return false;
    }
}
