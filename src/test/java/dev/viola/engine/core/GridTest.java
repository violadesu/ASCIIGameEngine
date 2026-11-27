package dev.viola.engine.core;
import dev.viola.engine.core.grid.*;
import dev.viola.engine.core.camera.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GridTest {

    @Test
    void drawTextWritesGlyphsAtPosition() {
        Grid grid = new Grid(10, 3);
        grid.drawText(2, 1, "AB", Color.WHITE, Color.BLACK);
        assertEquals('A', grid.get(2, 1).codepoint());
        assertEquals('B', grid.get(3, 1).codepoint());
    }

    @Test
    void drawBoxDrawsCornersAndEdges() {
        Grid grid = new Grid(10, 5);
        grid.drawBox(new Rect(0, 0, 10, 5), BoxStyle.SINGLE, Color.WHITE, Color.BLACK);
        assertEquals('┌', grid.get(0, 0).codepoint());
        assertEquals('┐', grid.get(9, 0).codepoint());
        assertEquals('└', grid.get(0, 4).codepoint());
        assertEquals('┘', grid.get(9, 4).codepoint());
        assertEquals('─', grid.get(1, 0).codepoint());
        assertEquals('│', grid.get(0, 1).codepoint());
    }

    @Test
    void wideGlyphOccupiesTwoCells() {
        Grid grid = new Grid(10, 1);
        grid.drawText(0, 0, "中", Color.WHITE, Color.BLACK);
        assertEquals('中', grid.get(0, 0).codepoint());
        assertTrue(grid.get(1, 0).isWideTail());
    }

    @Test
    void wideGlyphIsClippedAtRightEdge() {
        Grid grid = new Grid(3, 1);
        grid.drawText(2, 0, "中", Color.WHITE, Color.BLACK);
        assertEquals(' ', grid.get(2, 0).codepoint());
    }

    @Test
    void textPastRightEdgeIsDropped() {
        Grid grid = new Grid(3, 1);
        grid.drawText(1, 0, "ABCD", Color.WHITE, Color.BLACK);
        assertEquals('A', grid.get(1, 0).codepoint());
        assertEquals('B', grid.get(2, 0).codepoint());
    }

    @Test
    void fillRectClipsToBounds() {
        Grid grid = new Grid(5, 5);
        grid.fillRect(new Rect(-2, -2, 10, 10), new Cell('#', Color.WHITE, Color.BLACK));
        assertEquals('#', grid.get(0, 0).codepoint());
        assertEquals('#', grid.get(4, 4).codepoint());
    }

    @Test
    void getOutsideBoundsReturnsBlank() {
        Grid grid = new Grid(5, 5);
        assertEquals(' ', grid.get(-1, 0).codepoint());
        assertEquals(' ', grid.get(5, 0).codepoint());
        assertEquals(' ', grid.get(0, 5).codepoint());
    }

    @Test
    void clearToAlsoDropsFloatGlyphs() {
        Grid grid = new Grid(5, 5);
        grid.addFloatGlyph(1.5, 2.5, new Cell('@', Color.WHITE, Color.BLACK));

        grid.clearTo(Cell.EMPTY);

        assertTrue(grid.floatGlyphs().isEmpty(),
                "UI layer is cleared every frame; glyphs must not accumulate");
    }
}
