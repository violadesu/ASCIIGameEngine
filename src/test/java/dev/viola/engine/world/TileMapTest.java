package dev.viola.engine.world;
import dev.viola.engine.world.tile.*;

import dev.viola.engine.core.Color;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TileMapTest {

    private static final TileType FLOOR =
            new TileType('.', Color.WHITE, Color.BLACK, false, false);
    private static final TileType WALL =
            new TileType('#', Color.GRAY, Color.BLACK, true, true);

    private static final TileSet SET = new TileSet(WALL)
            .register('.', FLOOR)
            .register('#', WALL);

    @Test
    void setAndGet() {
        TileMap map = new TileMap(4, 3, FLOOR);
        map.set(1, 1, WALL);

        assertEquals(WALL, map.at(1, 1));
        assertEquals(FLOOR, map.at(0, 0));
    }

    @Test
    void outOfBoundsReturnsFill() {
        TileMap map = new TileMap(4, 3, WALL);

        assertEquals(WALL, map.at(-1, 0));
        assertEquals(WALL, map.at(0, -1));
        assertEquals(WALL, map.at(4, 0));
        assertEquals(WALL, map.at(0, 3));
    }

    @Test
    void blockingFollowsTileType() {
        TileMap map = new TileMap(4, 3, FLOOR);
        map.set(2, 2, WALL);

        assertFalse(map.isBlocking(0, 0));
        assertTrue(map.isBlocking(2, 2));
        assertTrue(map.isBlocking(-1, 0), "outside is blocking");
    }

    @Test
    void fromTextParsesCommentsAndSize() {
        String text = """
                ; a comment
                ; another
                size 5 3
                #####
                #...#
                #####
                """;

        TileMap map = TileMap.fromText(text, SET);

        assertEquals(5, map.width());
        assertEquals(3, map.height());
        assertEquals(WALL, map.at(0, 0));
        assertEquals(FLOOR, map.at(2, 1));
    }

    @Test
    void fromTextInfersSizeWhenMissing() {
        TileMap map = TileMap.fromText("###\n#.#\n###", SET);

        assertEquals(3, map.width());
        assertEquals(3, map.height());
        assertEquals(FLOOR, map.at(1, 1));
    }

    @Test
    void toTextRoundTrips() {
        String text = "size 3 2\n###\n#.#";
        TileMap map = TileMap.fromText(text, SET);

        TileMap again = TileMap.fromText(map.toText(SET), SET);

        assertEquals(map.width(), again.width());
        assertEquals(map.height(), again.height());
        assertEquals(WALL, again.at(0, 0));
        assertEquals(FLOOR, again.at(1, 1));
    }

    @Test
    void unknownSymbolFallsBack() {
        TileMap map = TileMap.fromText("?..", SET);
        assertEquals(WALL, map.at(0, 0), "unknown char uses fallback");
        assertEquals(FLOOR, map.at(1, 0));
    }
}
