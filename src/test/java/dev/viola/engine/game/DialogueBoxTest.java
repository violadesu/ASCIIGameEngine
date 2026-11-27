package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.demo.DemoScene;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import dev.viola.engine.ui.DialogueBox;
import org.junit.jupiter.api.Test;

import java.util.List;

import static dev.viola.engine.game.GridTestSupport.containsText;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Undertale-style dialogue bar, including its pagination. */
class DialogueBoxTest {

    @Test
    void tOpensDialogueAndPagesThroughToClose() {
        DemoScene scene = new DemoScene();
        Game game = startGame(scene);
        assertFalse(containsText(game.uiGrid(), "Narrator"));

        game.keyDown(KeyEvent.ch('t', false, false, false));
        game.tick(0.016);
        assertTrue(containsText(game.uiGrid(), "Narrator"), "speaker should render");
        assertTrue(containsText(game.uiGrid(), "edge of the world"), "page one body text");
        assertTrue(containsText(game.uiGrid(), "1/2"), "page indicator");

        game.keyDown(KeyEvent.of(KeyType.ENTER));
        game.tick(0.016);
        assertTrue(containsText(game.uiGrid(), "last page closes"), "page two body text");
        assertTrue(containsText(game.uiGrid(), "2/2"));

        game.keyDown(KeyEvent.of(KeyType.ENTER));
        game.tick(0.016);
        assertFalse(containsText(game.uiGrid(), "Narrator"), "last page dismisses the bar");
    }

    @Test
    void spaceAdvancesThenCloses() {
        DemoScene scene = new DemoScene();
        Game game = startGame(scene);

        game.keyDown(KeyEvent.ch('t', false, false, false));
        game.tick(0.016);
        game.keyDown(KeyEvent.ch(' ', false, false, false));
        game.tick(0.016);
        assertTrue(containsText(game.uiGrid(), "2/2"));

        game.keyDown(KeyEvent.ch(' ', false, false, false));
        game.tick(0.016);
        assertFalse(containsText(game.uiGrid(), "Narrator"));
    }

    @Test
    void pageUpGoesBack() {
        DemoScene scene = new DemoScene();
        Game game = startGame(scene);

        game.keyDown(KeyEvent.ch('t', false, false, false));
        game.tick(0.016);
        game.keyDown(KeyEvent.of(KeyType.RIGHT));
        game.tick(0.016);
        assertTrue(containsText(game.uiGrid(), "2/2"));

        game.keyDown(KeyEvent.of(KeyType.LEFT));
        game.tick(0.016);
        assertTrue(containsText(game.uiGrid(), "1/2"));
    }

    @Test
    void dialogueBoxBackgroundIsBlack() {
        Grid grid = new Grid(80, 30);
        DialogueBox box = new DialogueBox("Speaker", List.of("text"));
        box.render(grid, 0.016);

        // Inside the bar, away from text: background must be pure black.
        assertEquals(dev.viola.engine.core.Color.BLACK, grid.get(60, 22).bg());
    }

    @Test
    void dialogueBoxPaintsOnlyInsideItsRect() {
        Grid grid = new Grid(80, 30);
        DialogueBox box = new DialogueBox("Speaker", List.of("one line", "two lines"));
        box.render(grid, 0.016);

        // BOTTOM preset for 30 rows: y = 30 - 1 - 8 = 21, so rows 0..20 stay blank.
        for (int y = 0; y < 21; y++) {
            for (int x = 0; x < 80; x++) {
                assertEquals(' ', grid.get(x, y).codepoint(),
                        "unexpected paint at (" + x + "," + y + ")");
            }
        }
    }

    @Test
    void movementIsSuppressedWhileDialogueIsOpen() {
        DemoScene scene = new DemoScene();
        Game game = startGame(scene);
        int px = scene.playerX();
        int py = scene.playerY();

        game.keyDown(KeyEvent.ch('t', false, false, false));
        game.tick(0.016);

        // Right advances a page instead of moving the player.
        game.keyDown(KeyEvent.of(KeyType.RIGHT));
        game.tick(0.016);

        game.keyDown(KeyEvent.of(KeyType.ESCAPE));
        game.tick(0.016);

        assertEquals(px, scene.playerX(), "movement keys must not reach the game while talking");
        assertEquals(py, scene.playerY());
    }

    private static Game startGame(DemoScene scene) {
        Game game = new Game(60, 30, 80, 30);
        game.start(scene);
        game.tick(0.016);
        return game;
    }
}
