package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.demo.DemoScene;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Movement is verified against the world position. The camera follows the
 * player, so the screen position stays near center and is not a reliable
 * indicator of movement.
 */
class PlayerMovementTest {

    private static final int WORLD_WIDTH = 160;
    private static final int WORLD_HEIGHT = 80;

    @Test
    void playerStartsAtWorldCenter() {
        DemoScene scene = new DemoScene();
        assertEquals(scene.mapWidth() / 2, scene.playerX());
        assertEquals(scene.mapHeight() / 2, scene.playerY());
    }

    @Test
    void arrowKeysMovePlayerOneCellPerPress() {
        DemoScene scene = new DemoScene();
        Game game = newGame(scene);
        int x = scene.playerX();
        int y = scene.playerY();

        press(game, KeyType.RIGHT);
        assertEquals(x + 1, scene.playerX());
        press(game, KeyType.LEFT);
        assertEquals(x, scene.playerX());

        press(game, KeyType.UP);
        assertEquals(y - 1, scene.playerY());
        press(game, KeyType.DOWN);
        assertEquals(y, scene.playerY());
    }

    @Test
    void playerStopsAtWorldLeftEdge() {
        DemoScene scene = new DemoScene();
        Game game = newGame(scene);
        for (int i = 0; i < 300; i++) {
            press(game, KeyType.LEFT);
        }
        assertTrue(scene.playerX() >= 0, "stays inside the map");
    }

    @Test
    void playerStopsAtWorldRightEdge() {
        DemoScene scene = new DemoScene();
        Game game = newGame(scene);
        for (int i = 0; i < 300; i++) {
            press(game, KeyType.RIGHT);
        }
        assertTrue(scene.playerX() <= scene.mapWidth() - 1, "stays inside the map");
    }

    @Test
    void playerStopsAtWorldTopEdge() {
        DemoScene scene = new DemoScene();
        Game game = newGame(scene);
        for (int i = 0; i < 300; i++) {
            press(game, KeyType.UP);
        }
        assertTrue(scene.playerY() >= 0, "stays inside the map");
    }

    @Test
    void unmappedKeyDoesNotMovePlayer() {
        DemoScene scene = new DemoScene();
        Game game = newGame(scene);
        int x = scene.playerX();
        int y = scene.playerY();

        game.keyDown(KeyEvent.ch('z', false, false, false));
        game.tick(0.016);

        assertEquals(x, scene.playerX());
        assertEquals(y, scene.playerY());
    }

    private static Game newGame(DemoScene scene) {
        Game game = new Game(60, 30, 80, 30);
        game.start(scene);
        game.tick(0.016);
        return game;
    }

    private static void press(Game game, KeyType direction) {
        game.keyDown(KeyEvent.of(direction));
        game.tick(0.016);
    }
}
