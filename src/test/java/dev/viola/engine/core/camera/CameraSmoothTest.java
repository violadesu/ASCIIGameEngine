package dev.viola.engine.core.camera;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CameraSmoothTest {

    @Test
    void smoothFollowEasesInsteadOfSnapping() {
        Camera camera = new Camera(10, 10, 100, 100);
        camera.moveTo(0, 0);

        camera.followSmooth(50, 50, 2, 2, 10, 0.016);

        assertTrue(camera.viewXf() > 0, "starts moving");
        assertTrue(camera.viewXf() < 43, "does not snap to the target");
    }

    @Test
    void smoothFollowConvergesOverTime() {
        Camera camera = new Camera(10, 10, 100, 100);
        camera.moveTo(0, 0);

        for (int i = 0; i < 120; i++) {
            camera.followSmooth(50, 50, 2, 2, 10, 0.016);
        }

        // Dead-zone right edge = 10 - 2 - 1 = 7; target view = 50 - 10 + 2 + 1 = 43.
        assertEquals(43.0, camera.viewXf(), 0.5);
    }

    @Test
    void targetInsideDeadZoneDoesNotMoveCamera() {
        Camera camera = new Camera(10, 10, 100, 100);
        camera.moveTo(20, 20);

        camera.followSmooth(25, 25, 2, 2, 10, 0.016);

        assertEquals(20.0, camera.viewXf(), 1e-9);
        assertEquals(20.0, camera.viewYf(), 1e-9);
    }

    @Test
    void smoothFollowClampsToWorldBounds() {
        Camera camera = new Camera(10, 10, 30, 30);
        camera.moveTo(0, 0);

        for (int i = 0; i < 200; i++) {
            camera.followSmooth(29, 29, 0, 0, 20, 0.016);
        }

        assertEquals(20.0, camera.viewXf(), 1e-6, "max origin is world - view");
    }
}
