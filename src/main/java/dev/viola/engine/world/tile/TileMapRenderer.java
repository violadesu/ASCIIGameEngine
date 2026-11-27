package dev.viola.engine.world.tile;
import dev.viola.engine.core.*;
import dev.viola.engine.core.grid.*;
import dev.viola.engine.core.camera.*;

import dev.viola.engine.core.camera.Camera;
import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;

/** Draws the visible part of a {@link TileMap} into a game grid. */
public final class TileMapRenderer {

    private TileMapRenderer() {
    }

    public static void render(Grid grid, TileMap map, Camera camera) {
        Rect view = camera.visibleWorldRect();
        for (int wy = view.y(); wy < view.bottom(); wy++) {
            for (int wx = view.x(); wx < view.right(); wx++) {
                TileType tile = map.at(wx, wy);
                grid.put(camera.screenX(wx), camera.screenY(wy),
                        new Cell(tile.glyph(), tile.fg(), tile.bg()));
            }
        }
    }
}
