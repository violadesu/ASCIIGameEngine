package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.demo.DemoScene;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** HUD widgets and event-driven notifications. */
class SceneEventsTest {

    @Test
    void selectingListOptionEmitsNotification() {
        Game game = new Game(60, 30, 80, 30);
        game.start(new DemoScene());
        game.tick(0.016);

        // Tab focuses the HUD (first widget = Prompt button).
        game.keyDown(KeyEvent.of(KeyType.TAB));
        game.tick(0.016);
        // Down moves focus to the list view.
        game.keyDown(KeyEvent.of(KeyType.DOWN));
        game.tick(0.016);
        // Enter activates the first option.
        game.keyDown(KeyEvent.of(KeyType.ENTER));
        game.tick(0.016);

        assertTrue(containsText(game.uiGrid(), "testoption1"),
                "list selection publishes a notification");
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
