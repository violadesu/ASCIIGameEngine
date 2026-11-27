package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.demo.RealTimeDemoScene;
import dev.viola.engine.event.KeyType;
import dev.viola.engine.input.InputState;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies the real-time movement logic in isolation: with a synthetic input
 * that reports Right held, a fixed-step ticker must move the player
 * continuously. This separates "input not arriving" from "logic broken".
 */
class RealTimeMovementTest {

    private static final class RightHeld implements InputState {
        @Override
        public boolean isDown(KeyType key) {
            return key == KeyType.RIGHT;
        }

        @Override
        public boolean isCharDown(int codepoint) {
            return false;
        }

        @Override
        public boolean ctrl() {
            return false;
        }

        @Override
        public boolean shift() {
            return false;
        }

        @Override
        public boolean alt() {
            return false;
        }
    }

    @Test
    void heldKeyMovesPlayerContinuously() {
        Game game = new Game(60, 30, 80, 30);
        RealTimeDemoScene scene = new RealTimeDemoScene();
        game.context().setInputState(new RightHeld());
        game.setTicker(new FixedStepTicker(1.0 / 60.0));
        game.start(scene);

        float startX = scene.playerX();

        for (int i = 0; i < 30; i++) {
            game.tick(1.0 / 60.0);
        }

        float moved = scene.playerX() - startX;
        assertTrue(moved >= 1.0f,
                "held Right for half a second should move at least one cell, moved " + moved);
    }

    @Test
    void statusLineIsWrittenToUiLayer() {
        Game game = new Game(60, 30, 80, 30);
        RealTimeDemoScene scene = new RealTimeDemoScene();
        game.context().setInputState(new RightHeld());
        game.start(scene);
        game.tick(0.016);

        StringBuilder bottomRow = new StringBuilder();
        int y = game.uiGrid().height() - 1;
        for (int x = 0; x < game.uiGrid().width(); x++) {
            bottomRow.appendCodePoint(game.uiGrid().get(x, y).codepoint());
        }
        assertTrue(bottomRow.toString().contains("keys="),
                "status line should be on the last UI row, got: " + bottomRow);
    }

    @Test
    void noInputDoesNotMove() {
        Game game = new Game(60, 30, 80, 30);
        RealTimeDemoScene scene = new RealTimeDemoScene();
        game.setTicker(new FixedStepTicker(1.0 / 60.0));
        game.start(scene);

        float startX = scene.playerX();
        for (int i = 0; i < 30; i++) {
            game.tick(1.0 / 60.0);
        }

        assertTrue(Math.abs(scene.playerX() - startX) < 0.001f, "no input means no movement");
    }
}
