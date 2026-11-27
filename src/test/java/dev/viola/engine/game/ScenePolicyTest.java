package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.scene.Scene;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Scene update policies and pause/resume around the stack. */
class ScenePolicyTest {

    private static final class CountingScene extends Scene {
        private final UpdatePolicy policy;
        int updates;
        boolean paused;
        boolean resumed;

        CountingScene(UpdatePolicy policy) {
            this.policy = policy;
        }

        @Override
        public UpdatePolicy updatePolicy() {
            return policy;
        }

        @Override
        public void pause() {
            paused = true;
        }

        @Override
        public void resume() {
            resumed = true;
        }

        @Override
        public void update(double dt) {
            updates++;
        }

        @Override
        public void render(Grid grid, double dt) {
        }
    }

    @Test
    void alwaysSceneKeepsUpdatingUnderAModal() {
        Game game = new Game(10, 10);
        CountingScene background = new CountingScene(Scene.UpdatePolicy.ALWAYS);
        CountingScene modal = new CountingScene(Scene.UpdatePolicy.WHEN_ON_TOP);

        game.start(background);
        game.context().scenes().push(modal);
        game.tick(0.016);

        assertEquals(1, background.updates, "ALWAYS keeps running");
        assertEquals(1, modal.updates);
        assertTrue(background.paused, "push pauses the scene below");
    }

    @Test
    void onTopSceneStopsWhileCovered() {
        Game game = new Game(10, 10);
        CountingScene background = new CountingScene(Scene.UpdatePolicy.WHEN_ON_TOP);
        CountingScene modal = new CountingScene(Scene.UpdatePolicy.WHEN_ON_TOP);

        game.start(background);
        game.context().scenes().push(modal);
        game.tick(0.016);

        assertEquals(0, background.updates, "covered scene must not update");
        assertEquals(1, modal.updates);
    }

    @Test
    void neverSceneDoesNotUpdate() {
        Game game = new Game(10, 10);
        CountingScene turnBased = new CountingScene(Scene.UpdatePolicy.NEVER);

        game.start(turnBased);
        game.tick(0.016);

        assertEquals(0, turnBased.updates);
    }

    @Test
    void poppingResumesTheSceneBelow() {
        Game game = new Game(10, 10);
        CountingScene background = new CountingScene(Scene.UpdatePolicy.WHEN_ON_TOP);
        CountingScene modal = new CountingScene(Scene.UpdatePolicy.WHEN_ON_TOP);

        game.start(background);
        game.context().scenes().push(modal);
        game.context().scenes().pop();

        assertTrue(background.resumed);
        assertFalse(modal.resumed, "the popped scene is not resumed");
    }
}
