package dev.viola.engine.core;
import dev.viola.engine.core.grid.*;
import dev.viola.engine.core.camera.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CameraTest {

    @Test
    void centersOnTarget() {
        Camera camera = new Camera(80, 30, 200, 100);
        camera.centerOn(100, 50);
        assertEquals(60, camera.viewX());
        assertEquals(35, camera.viewY());
    }

    @Test
    void clampsAtWorldEdges() {
        Camera camera = new Camera(80, 30, 200, 100);

        camera.centerOn(0, 0);
        assertEquals(0, camera.viewX());
        assertEquals(0, camera.viewY());

        camera.centerOn(199, 99);
        assertEquals(120, camera.viewX());
        assertEquals(70, camera.viewY());
    }

    @Test
    void convertsBetweenCoordinateSpaces() {
        Camera camera = new Camera(80, 30, 200, 100);
        camera.moveTo(50, 20);

        assertEquals(10, camera.screenX(60));
        assertEquals(5, camera.screenY(25));
        assertEquals(60, camera.worldX(10));
        assertEquals(25, camera.worldY(5));
    }

    @Test
    void visibilityMatchesViewport() {
        Camera camera = new Camera(80, 30, 200, 100);
        camera.moveTo(50, 20);

        assertTrue(camera.isVisible(50, 20));
        assertTrue(camera.isVisible(129, 49));
        assertFalse(camera.isVisible(49, 20));
        assertFalse(camera.isVisible(130, 20));
        assertFalse(camera.isVisible(50, 50));
    }

    @Test
    void smallWorldIsCentered() {
        Camera camera = new Camera(80, 30, 40, 20);
        camera.centerOn(20, 10);

        assertEquals(-20, camera.viewX());
        assertEquals(-5, camera.viewY());
        assertEquals(20, camera.screenX(0));
        assertEquals(5, camera.screenY(0));
    }

    @Test
    void resizeReclampsOnNextCenter() {
        Camera camera = new Camera(80, 30, 200, 100);
        camera.centerOn(199, 99);
        assertEquals(120, camera.viewX());

        // A smaller viewport does not move the camera by itself...
        camera.setViewport(40, 20);
        assertEquals(120, camera.viewX());

        // ...but the new maximum is enforced on the next move.
        camera.centerOn(199, 99);
        assertEquals(160, camera.viewX());
        assertEquals(80, camera.viewY());
    }
}
