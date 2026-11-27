package dev.viola.engine.terminal;

import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Feeds raw bytes through the real reader/parser threads and waits for the
 * resulting KeyEvent. Escape sequences are delimited by a short timeout, so the
 * await helper allows up to one second.
 */
class InputParserTest {

    @Test
    void parsesArrowUpSequence() throws Exception {
        KeyEvent e = parse(new byte[]{0x1B, '[', 'A'});
        assertNotNull(e);
        assertEquals(KeyType.UP, e.type);
    }

    @Test
    void parsesArrowLeftSequence() throws Exception {
        KeyEvent e = parse(new byte[]{0x1B, '[', 'D'});
        assertNotNull(e);
        assertEquals(KeyType.LEFT, e.type);
    }

    @Test
    void parsesPrintableCharacter() throws Exception {
        KeyEvent e = parse(new byte[]{'a'});
        assertNotNull(e);
        assertEquals(KeyType.CHAR, e.type);
        assertEquals('a', e.codepoint);
    }

    @Test
    void parsesEnter() throws Exception {
        KeyEvent e = parse(new byte[]{13});
        assertNotNull(e);
        assertEquals(KeyType.ENTER, e.type);
    }

    @Test
    void parsesLoneEscape() throws Exception {
        KeyEvent e = parse(new byte[]{0x1B});
        assertNotNull(e);
        assertEquals(KeyType.ESCAPE, e.type);
    }

    @Test
    void parsesControlCharacterAsCtrlLetter() throws Exception {
        KeyEvent e = parse(new byte[]{0x03});
        assertNotNull(e);
        assertEquals(KeyType.CHAR, e.type);
        assertEquals('c', e.codepoint);
        assertTrue(e.ctrl);
    }

    private static KeyEvent parse(byte[] bytes) throws Exception {
        InputParser parser = new InputParser(new ByteArrayInputStream(bytes));
        parser.start();
        try {
            return await(parser, 1000);
        } finally {
            parser.stop();
        }
    }

    private static KeyEvent await(InputParser parser, long timeoutMs) throws InterruptedException {
        long deadline = System.nanoTime() + timeoutMs * 1_000_000L;
        while (System.nanoTime() < deadline) {
            KeyEvent e = parser.poll();
            if (e != null) {
                return e;
            }
            Thread.sleep(5);
        }
        return null;
    }
}
