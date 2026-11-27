package dev.viola.engine.game;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.scene.Scene;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTicksPerSecondTest {

    @Test
    void fixedRateRunsOneUpdatePerStepRegardlessOfFrameRate() {
        Game game = new Game(10, 10);
        int[] updates = {0};
        Scene scene = new Scene() {
            @Override
            public void update(double dt) {
                updates[0]++;
            }

            @Override
            public void render(Grid grid, double dt) {
            }
        };
        game.setTicksPerSecond(60);
        game.start(scene);

        game.tick(0.01); // 1/100s: below one 1/60 step
        assertEquals(0, updates[0]);

        game.tick(0.01); // accumulator 0.02 -> exactly one step
        assertEquals(1, updates[0]);
    }

    @Test
    void renderAlphaAndTickStepExposeProgressBetweenTicks() {
        Game game = new Game(10, 10);
        Scene scene = new Scene() {
            @Override
            public void render(Grid grid, double dt) {
            }
        };
        game.setTicksPerSecond(60);
        game.start(scene);

        game.tick(0.01);

        assertEquals(0.6, game.context().renderAlpha(), 1e-6);
        assertEquals(1.0 / 60.0, game.context().tickStep(), 1e-9);

        game.tick(0.004);
        assertTrue(game.context().renderAlpha() > 0.8);
    }
}
