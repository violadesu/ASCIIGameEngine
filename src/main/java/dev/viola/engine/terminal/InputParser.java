package dev.viola.engine.terminal;

import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Turns a raw terminal byte stream into {@link KeyEvent}s.
 *
 * <p>A dedicated reader thread owns {@code InputStream.read()} and pushes bytes
 * onto a queue; a parser thread decodes them. Escape sequences are delimited by
 * a short timeout on the queue rather than {@code InputStream.available()}, which
 * is unreliable on Windows console handles.
 */
public final class InputParser {

    private static final int ESC_TIMEOUT_MS = 15;

    private final BlockingQueue<Integer> bytes = new LinkedBlockingQueue<>();
    private final BlockingQueue<KeyEvent> events = new LinkedBlockingQueue<>();
    private final Thread reader;
    private final Thread parser;
    private volatile boolean running = true;

    public InputParser(InputStream in) {
        this.reader = new Thread(() -> readLoop(in), "ascii-input-reader");
        this.reader.setDaemon(true);
        this.parser = new Thread(this::parseLoop, "ascii-input-parser");
        this.parser.setDaemon(true);
    }

    public void start() {
        reader.start();
        parser.start();
    }

    public void stop() {
        running = false;
        reader.interrupt();
        parser.interrupt();
    }

    /** Non-blocking; returns null when no key is pending. */
    public KeyEvent poll() {
        return events.poll();
    }

    private void readLoop(InputStream in) {
        try {
            int b;
            while (running && (b = in.read()) != -1) {
                bytes.offer(b);
            }
        } catch (IOException ignored) {
            // Stream closed; parser will drain and exit.
        }
    }

    private void parseLoop() {
        try {
            while (running) {
                Integer b = bytes.poll(100, TimeUnit.MILLISECONDS);
                if (b == null) {
                    continue;
                }
                if (b == 0x1B) {
                    handleEscape();
                } else if (b >= 0x80) {
                    handleUtf8(b);
                } else {
                    handleAscii(b);
                }
            }
        } catch (InterruptedException ignored) {
            // Shutting down.
        }
    }

    private void handleEscape() throws InterruptedException {
        Integer next = bytes.poll(ESC_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        if (next == null) {
            emit(KeyEvent.of(KeyType.ESCAPE));
            return;
        }
        int b = next;
        if (b == '[') {
            parseCsi();
        } else if (b == 'O') {
            parseSs3();
        } else if (b == 0x1B) {
            emit(KeyEvent.of(KeyType.ESCAPE));
        } else if (b < 0x80) {
            emitAlt(b);
        }
    }

    private void parseCsi() throws InterruptedException {
        StringBuilder params = new StringBuilder();
        while (true) {
            Integer nb = bytes.poll(ESC_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            if (nb == null) {
                return;
            }
            int b = nb;
            if (b >= 0x40 && b <= 0x7E) {
                dispatchCsi(params.toString(), (char) b);
                return;
            }
            params.append((char) b);
        }
    }

    private void dispatchCsi(String params, char fin) {
        switch (fin) {
            case 'A' -> emit(KeyEvent.of(KeyType.UP));
            case 'B' -> emit(KeyEvent.of(KeyType.DOWN));
            case 'C' -> emit(KeyEvent.of(KeyType.RIGHT));
            case 'D' -> emit(KeyEvent.of(KeyType.LEFT));
            case 'H' -> emit(KeyEvent.of(KeyType.HOME));
            case 'F' -> emit(KeyEvent.of(KeyType.END));
            case 'Z' -> emit(KeyEvent.of(KeyType.TAB, false, false, true));
            case '~' -> dispatchTilde(params);
            default -> {
                // Unknown CSI sequence; drop it.
            }
        }
    }

    private void dispatchTilde(String params) {
        int n = parseLeadingInt(params);
        KeyType type = switch (n) {
            case 1, 7 -> KeyType.HOME;
            case 2 -> KeyType.INSERT;
            case 3 -> KeyType.DELETE;
            case 4, 8 -> KeyType.END;
            case 5 -> KeyType.PAGE_UP;
            case 6 -> KeyType.PAGE_DOWN;
            case 11 -> KeyType.F1;
            case 12 -> KeyType.F2;
            case 13 -> KeyType.F3;
            case 14 -> KeyType.F4;
            case 15 -> KeyType.F5;
            case 17 -> KeyType.F6;
            case 18 -> KeyType.F7;
            case 19 -> KeyType.F8;
            case 20 -> KeyType.F9;
            case 21 -> KeyType.F10;
            case 23 -> KeyType.F11;
            case 24 -> KeyType.F12;
            default -> null;
        };
        if (type != null) {
            emit(KeyEvent.of(type));
        }
    }

    private void parseSs3() throws InterruptedException {
        Integer nb = bytes.poll(ESC_TIMEOUT_MS, TimeUnit.MILLISECONDS);
        if (nb == null) {
            return;
        }
        KeyType type = switch ((char) (int) nb) {
            case 'A' -> KeyType.UP;
            case 'B' -> KeyType.DOWN;
            case 'C' -> KeyType.RIGHT;
            case 'D' -> KeyType.LEFT;
            case 'H' -> KeyType.HOME;
            case 'F' -> KeyType.END;
            case 'P' -> KeyType.F1;
            case 'Q' -> KeyType.F2;
            case 'R' -> KeyType.F3;
            case 'S' -> KeyType.F4;
            default -> null;
        };
        if (type != null) {
            emit(KeyEvent.of(type));
        }
    }

    private void handleAscii(int b) {
        switch (b) {
            case 0 -> emit(KeyEvent.ch(' ', true, false, false));
            case 8, 127 -> emit(KeyEvent.of(KeyType.BACKSPACE));
            case 9 -> emit(KeyEvent.of(KeyType.TAB));
            case 10, 13 -> emit(KeyEvent.of(KeyType.ENTER));
            default -> {
                if (b < 27) {
                    emit(KeyEvent.ch('a' + b - 1, true, false, false));
                } else if (b < 32) {
                    emit(KeyEvent.ch('\\' + (b - 28), true, false, false));
                } else {
                    emit(KeyEvent.ch(b, false, false, false));
                }
            }
        }
    }

    private void emitAlt(int b) {
        if (b == 127) {
            emit(KeyEvent.of(KeyType.BACKSPACE, false, true, false));
        } else if (b < 32) {
            emit(KeyEvent.ch('a' + b - 1, true, true, false));
        } else {
            emit(KeyEvent.ch(b, false, true, false));
        }
    }

    private void handleUtf8(int first) throws InterruptedException {
        int len = first >= 0xF0 ? 4 : first >= 0xE0 ? 3 : first >= 0xC0 ? 2 : 1;
        if (len == 1) {
            return;
        }
        int cp = first & (0xFF >> (len + 1));
        for (int i = 1; i < len; i++) {
            Integer nb = bytes.poll(ESC_TIMEOUT_MS, TimeUnit.MILLISECONDS);
            if (nb == null) {
                return;
            }
            cp = (cp << 6) | (nb & 0x3F);
        }
        emit(KeyEvent.ch(cp, false, false, false));
    }

    private static int parseLeadingInt(String s) {
        int v = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c < '0' || c > '9') {
                break;
            }
            v = v * 10 + (c - '0');
        }
        return v;
    }

    private void emit(KeyEvent e) {
        events.offer(e);
    }
}
