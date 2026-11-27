package dev.viola.engine.backend.gdx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class LayoutTest {

    @Test
    void computesGridsForDefaultWindow() {
        Layout layout = Layout.compute(1536, 864, 2, 2, 20, 0);

        assertEquals(76, layout.gameCols(), "(1536 - 320) / 16");
        assertEquals(27, layout.gameRows(), "864 / 32");
        assertEquals(96, layout.uiCols(), "1536 / 16");
        assertEquals(27, layout.uiRows(), "864 / 32");
        assertEquals(320, layout.hudPixelWidth());
        assertEquals(1216, layout.hudOffsetX());
    }

    @Test
    void zoomChangesGameGridButNotUiGrid() {
        Layout one = Layout.compute(1536, 864, 1, 2, 20, 0);
        Layout three = Layout.compute(1536, 864, 3, 2, 20, 0);

        assertEquals(one.uiCols(), three.uiCols(), "UI columns must not depend on zoom");
        assertEquals(one.uiRows(), three.uiRows(), "UI rows must not depend on zoom");
        assertNotEquals(one.gameCols(), three.gameCols(), "game columns must change with zoom");
    }

    @Test
    void hudIsAnchoredToTheRightEdge() {
        for (int zoom = 1; zoom <= 3; zoom++) {
            Layout layout = Layout.compute(1536, 864, zoom, 2, 20, 0);
            assertEquals(1216, layout.hudOffsetX(),
                    "HUD offset stays fixed across zoom levels");
        }
    }

    @Test
    void gameAreaLeavesRoomForHud() {
        Layout layout = Layout.compute(1536, 864, 2, 2, 20, 0);
        assertEquals(76, layout.gameAreaUiCols(), "96 UI cols - 20 HUD cols");
    }
}
