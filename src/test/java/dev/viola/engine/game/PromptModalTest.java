package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.demo.DemoScene;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import static dev.viola.engine.game.GridTestSupport.containsText;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A modal prompt must capture input and freeze the world beneath it. */
class PromptModalTest {

    @Test
    void promptIsModalAndSwallowsMovement() {
        DemoScene scene = new DemoScene();
        Game game = new Game(60, 30, 80, 30);
        game.start(scene);
        game.tick(0.016);

        int px = scene.playerX();
        int py = scene.playerY();
        assertFalse(containsText(game.uiGrid(), "About"));

        game.keyDown(KeyEvent.of(KeyType.ENTER));
        game.tick(0.016);
        assertTrue(containsText(game.uiGrid(), "About"), "prompt should be visible");

        game.keyDown(KeyEvent.of(KeyType.RIGHT));
        game.tick(0.016);

        game.keyDown(KeyEvent.of(KeyType.ESCAPE));
        game.tick(0.016);
        assertFalse(containsText(game.uiGrid(), "About"), "prompt should be closed");

        assertEquals(px, scene.playerX(),
                "movement during a modal prompt must not affect the player");
        assertEquals(py, scene.playerY());
    }

    @Test
    void escapeWithNoPromptQuitsTheGame() {
        Game game = new Game(60, 30, 80, 30);
        game.start(new DemoScene());
        game.tick(0.016);
        assertTrue(game.isRunning());

        game.keyDown(KeyEvent.of(KeyType.ESCAPE));
        assertFalse(game.isRunning());
    }
}
