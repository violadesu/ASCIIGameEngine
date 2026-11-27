package dev.viola.engine.world;
import dev.viola.engine.world.tile.*;

import dev.viola.engine.core.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FovTest {

    private static final TileType FLOOR =
            new TileType('.', Color.WHITE, Color.BLACK, false, false);
    private static final TileType WALL =
            new TileType('#', Color.GRAY, Color.BLACK, true, true);

    @Test
    void originIsAlwaysVisible() {
        TileMap map = new TileMap(10, 10, FLOOR);
        boolean[] visible = Fov.compute(map, 5, 5, 8);
        assertTrue(visible[5 * 10 + 5]);
    }

    @Test
    void openSpaceIsVisibleUpToRadius() {
        TileMap map = new TileMap(20, 20, FLOOR);
        boolean[] visible = Fov.compute(map, 10, 10, 5);

        assertTrue(visible[10 * 20 + 15], "within radius");
        assertFalse(visible[10 * 20 + 17], "beyond radius");
    }

    @Test
    void wallBlocksSightBehindIt() {
        TileMap map = new TileMap(20, 20, FLOOR);
        map.set(12, 10, WALL);

        boolean[] visible = Fov.compute(map, 10, 10, 8);

        assertTrue(visible[10 * 20 + 11], "cell before the wall");
        assertTrue(visible[10 * 20 + 12], "the wall itself is visible");
        assertFalse(visible[10 * 20 + 14], "cell behind the wall");
    }

    @Test
    void outOfBoundsOriginReturnsAllFalse() {
        TileMap map = new TileMap(10, 10, FLOOR);
        boolean[] visible = Fov.compute(map, -1, 5, 8);
        for (boolean v : visible) {
            assertFalse(v);
        }
    }

    @Test
    void worksWithoutATileMap() {
        int width = 10;
        int height = 10;
        boolean[] visible = Fov.compute(width, height, index -> false, 2, 2, 3);
        assertTrue(visible[2 * width + 2]);
        assertFalse(visible[2 * width + 9]);
    }
}
