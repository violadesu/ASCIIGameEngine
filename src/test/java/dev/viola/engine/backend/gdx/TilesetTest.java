package dev.viola.engine.backend.gdx;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TilesetTest {

    @Test
    void asciiMapsToItself() {
        assertEquals('A', Tileset.indexOf('A'));
        assertEquals('0', Tileset.indexOf('0'));
        assertEquals(' ', Tileset.indexOf(' '));
    }

    @Test
    void boxDrawingMapsToCp437() {
        assertEquals(196, Tileset.indexOf(0x2500), "─ horizontal");
        assertEquals(179, Tileset.indexOf(0x2502), "│ vertical");
        assertEquals(218, Tileset.indexOf(0x250C), "┌ top-left");
        assertEquals(217, Tileset.indexOf(0x2518), "┘ bottom-right");
        assertEquals(205, Tileset.indexOf(0x2550), "═ double horizontal");
        assertEquals(186, Tileset.indexOf(0x2551), "║ double vertical");
    }

    @Test
    void unknownCodepointFallsBackToQuestionMark() {
        assertEquals('?', Tileset.indexOf(0x1F600), "emoji has no CP437 glyph");
    }
}
