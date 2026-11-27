package dev.viola.engine.demo;
import dev.viola.engine.demo.rogue.*;
import dev.viola.engine.world.Entity;
import dev.viola.engine.demo.ecs.*;
import dev.viola.engine.demo.entity.*;

import dev.viola.engine.core.Color;
import dev.viola.engine.core.Rect;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Object-oriented movement and collision via Entity.blocking(). */
class OopCollisionTest {

    private static final dev.viola.engine.world.tile.TileType FLOOR = new dev.viola.engine.world.tile.TileType(0x2e, dev.viola.engine.core.Color.WHITE, dev.viola.engine.core.Color.BLACK, false, false);
    private static final dev.viola.engine.world.tile.TileMap MAP = new dev.viola.engine.world.tile.TileMap(20, 20, FLOOR);

    @Test
    void playerMovesIntoFreeCell() {
        List<Entity> entities = new ArrayList<>();
        Player player = new Player(5, 5);
        entities.add(player);

        assertTrue(player.tryMove(1, 0, MAP, entities));
        assertEquals(6, player.x());
        assertEquals(5, player.y());
    }

    @Test
    void monsterBlocksMovement() {
        List<Entity> entities = new ArrayList<>();
        Player player = new Player(5, 5);
        entities.add(player);
        entities.add(new Monster('d', Color.GREEN, 6, 5));

        assertFalse(player.tryMove(1, 0, MAP, entities));
        assertEquals(5, player.x());
    }

    @Test
    void itemDoesNotBlock() {
        List<Entity> entities = new ArrayList<>();
        Player player = new Player(5, 5);
        entities.add(player);
        entities.add(new Item('$', Color.YELLOW, 6, 5));

        assertTrue(player.tryMove(1, 0, MAP, entities));
        assertEquals(6, player.x());
    }

    @Test
    void wallBlocksFromEverySide() {
        int[][] cases = {
                {4, 5, 1, 0},   // west of wall, moving east
                {6, 5, -1, 0},  // east of wall, moving west
                {5, 4, 0, 1},   // north of wall, moving south
                {5, 6, 0, -1},  // south of wall, moving north
        };
        for (int[] c : cases) {
            List<Entity> entities = new ArrayList<>();
            Player player = new Player(c[0], c[1]);
            entities.add(player);
            entities.add(new Wall(5, 5));

            assertFalse(player.tryMove(c[2], c[3], MAP, entities),
                    "wall must block from (" + c[0] + "," + c[1] + ")");
            assertEquals(c[0], player.x());
            assertEquals(c[1], player.y());
        }
    }

    @Test
    void playerCannotLeaveTheMap() {
        List<Entity> entities = new ArrayList<>();
        Player player = new Player(0, 0);
        entities.add(player);

        assertFalse(player.tryMove(-1, 0, MAP, entities), "no movement past the left edge");
        assertEquals(0, player.x());

        player.setPosition(19, 0);
        assertFalse(player.tryMove(1, 0, MAP, entities), "no movement past the right edge");
        assertEquals(19, player.x());
    }

    @Test
    void playerDoesNotBlockItself() {
        List<Entity> entities = new ArrayList<>();
        Player player = new Player(5, 5);
        entities.add(player);

        assertTrue(player.tryMove(1, 0, MAP, entities));
        assertTrue(player.tryMove(-1, 0, MAP, entities));
        assertEquals(5, player.x());
    }
}
