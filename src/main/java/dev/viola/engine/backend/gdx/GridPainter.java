package dev.viola.engine.backend.gdx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.TextWidth;

/**
 * Paints one grid of cells. Transparent cells are skipped.
 *
 * <p>Backgrounds are drawn in horizontal runs: consecutive cells sharing a
 * background color become a single quad instead of one per cell. On a mostly
 * uniform screen this cuts the number of background draw calls by an order of
 * magnitude.
 */
final class GridPainter {

    private GridPainter() {
    }

    static void paint(SpriteBatch batch, Texture white, Tileset tileset,
                      Grid grid, int offsetX, int topY, int cellW, int cellH,
                      boolean skipBlackBackground) {
        for (int y = 0; y < grid.height(); y++) {
            int py = topY - (y + 1) * cellH;
            drawBackgroundRuns(batch, white, grid, y, offsetX, py, cellW, cellH, skipBlackBackground);
            drawGlyphs(batch, tileset, grid, y, offsetX, py, cellW, cellH);
        }
        drawFloatGlyphs(batch, tileset, grid, offsetX, topY, cellW, cellH);
    }

    /** Glyphs at fractional grid positions, drawn at sub-cell pixel offsets. */
    private static void drawFloatGlyphs(SpriteBatch batch, Tileset tileset, Grid grid,
                                        int offsetX, int topY, int cellW, int cellH) {
        for (dev.viola.engine.core.grid.FloatGlyph glyph : grid.floatGlyphs()) {
            Cell cell = glyph.cell();
            if (cell.isEmpty() || cell.codepoint() == ' ') {
                continue;
            }
            float px = offsetX + (float) (glyph.x() * cellW);
            float py = topY - (float) ((glyph.y() + 1) * cellH);
            TextureRegion region = tileset.regionFor(cell.codepoint());
            batch.setColor(cell.fg().r() / 255f, cell.fg().g() / 255f, cell.fg().b() / 255f, 1f);
            batch.draw(region, px, py, cellW, cellH);
        }
    }

    private static void drawBackgroundRuns(SpriteBatch batch, Texture white, Grid grid, int y,
                                           int offsetX, int py, int cellW, int cellH,
                                           boolean skipBlackBackground) {
        int runStart = -1;
        com.badlogic.gdx.graphics.Color runColor = null;

        for (int x = 0; x <= grid.width(); x++) {
            com.badlogic.gdx.graphics.Color bg = null;
            if (x < grid.width()) {
                Cell cell = grid.get(x, y);
                if (!cell.isEmpty()) {
                    boolean drawable = !skipBlackBackground || !isBlack(cell.bg());
                    if (drawable) {
                        bg = toGdx(cell.bg());
                    }
                }
            }

            boolean breaks = bg == null || (runColor != null && !bg.equals(runColor));
            if (breaks) {
                if (runStart >= 0) {
                    batch.setColor(runColor);
                    batch.draw(white, offsetX + runStart * cellW, py, (x - runStart) * cellW, cellH);
                    runStart = -1;
                    runColor = null;
                }
            }
            if (bg != null && runStart < 0) {
                runStart = x;
                runColor = bg;
            }
        }
    }

    private static void drawGlyphs(SpriteBatch batch, Tileset tileset, Grid grid, int y,
                                   int offsetX, int py, int cellW, int cellH) {
        for (int x = 0; x < grid.width(); x++) {
            Cell cell = grid.get(x, y);
            if (cell.isEmpty() || cell.isWideTail() || cell.codepoint() == ' ') {
                continue;
            }
            int w = TextWidth.of(cell.codepoint()) * cellW;
            TextureRegion region = tileset.regionFor(cell.codepoint());
            batch.setColor(cell.fg().r() / 255f, cell.fg().g() / 255f, cell.fg().b() / 255f, 1f);
            batch.draw(region, offsetX + x * cellW, py, w, cellH);
        }
    }

    private static com.badlogic.gdx.graphics.Color toGdx(dev.viola.engine.core.Color c) {
        return new com.badlogic.gdx.graphics.Color(c.r() / 255f, c.g() / 255f, c.b() / 255f, 1f);
    }

    private static boolean isBlack(dev.viola.engine.core.Color c) {
        return c.r() == 0 && c.g() == 0 && c.b() == 0;
    }
}
