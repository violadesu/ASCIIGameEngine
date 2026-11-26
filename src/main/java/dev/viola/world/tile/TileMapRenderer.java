package dev.viola.world.tile;
import dev.viola.core.*;
import dev.viola.core.grid.*;
import dev.viola.core.camera.*;

import dev.viola.core.camera.Camera;
import dev.viola.core.Cell;
import dev.viola.core.grid.Grid;
import dev.viola.core.Rect;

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
