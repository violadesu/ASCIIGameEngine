package dev.viola.engine.core.grid;
import dev.viola.engine.core.*;

/**
 * A glyph drawn at a fractional grid position, for sub-cell motion. Coordinates
 * are in grid units relative to the grid's top-left corner; the backend renders
 * it at the corresponding fractional pixel offset.
 */
public record FloatGlyph(double x, double y, Cell cell) {
}
