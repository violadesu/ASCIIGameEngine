package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.demo.DemoScene;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** Choosing the CallEvent option closes the prompt and publishes an event. */
class PromptEventTest {

    @Test
    void callEventOptionPublishesNotification() {
        Game game = new Game(60, 30, 80, 30);
        game.start(new DemoScene());
        game.tick(0.016);

        game.keyDown(KeyEvent.of(KeyType.ENTER));   // open prompt
        game.tick(0.016);
        game.keyDown(KeyEvent.of(KeyType.DOWN));    // select CallEvent
        game.tick(0.016);
        game.keyDown(KeyEvent.of(KeyType.ENTER));   // activate + close
        game.tick(0.016);

        assertTrue(containsText(game.uiGrid(), "CallEvent fired"));
    }

    @Test
    void okOptionPublishesNothing() {
        Game game = new Game(60, 30, 80, 30);
        game.start(new DemoScene());
        game.tick(0.016);

        game.keyDown(KeyEvent.of(KeyType.ENTER));   // open prompt
        game.tick(0.016);
        game.keyDown(KeyEvent.of(KeyType.ENTER));   // OK is already selected
        game.tick(0.016);

        assertTrue(!containsText(game.uiGrid(), "CallEvent fired"));
    }

    private static boolean containsText(Grid grid, String text) {
        for (int y = 0; y < grid.height(); y++) {
            StringBuilder line = new StringBuilder();
            for (int x = 0; x < grid.width(); x++) {
                line.appendCodePoint(grid.get(x, y).codepoint());
            }
            if (line.toString().contains(text)) {
                return true;
            }
        }
        return false;
    }
}
