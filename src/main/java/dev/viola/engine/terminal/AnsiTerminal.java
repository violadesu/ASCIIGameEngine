package dev.viola.engine.terminal;

import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Terminal backed by raw file descriptors and ANSI escape sequences. Using
 * {@link FileDescriptor} directly bypasses {@code System.out}'s platform charset,
 * so UTF-8 bytes reach the console unchanged and styled cells render correctly
 * even for CJK glyphs.
 */
public final class AnsiTerminal implements Terminal {

    private static final String ALT_SCREEN_ON = "\u001b[?1049h";
    private static final String ALT_SCREEN_OFF = "\u001b[?1049l";
    private static final String CURSOR_HIDE = "\u001b[?25l";
    private static final String CURSOR_SHOW = "\u001b[?25h";
    private static final String CLEAR = "\u001b[2J\u001b[H";
    private static final String RESET = "\u001b[0m";

    private final OutputStream out;
    private final InputStream in;
    private int width = 80;
    private int height = 24;
    private boolean closed;

    public AnsiTerminal() {
        this.out = new FileOutputStream(FileDescriptor.out);
        this.in = new FileInputStream(FileDescriptor.in);
        refreshSize();
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    @Override
    public void refreshSize() {
        int[] size = Win32.getWindowSize();
        if (size != null) {
            width = size[0];
            height = size[1];
        }
    }

    @Override
    public void write(String s) {
        try {
            out.write(s.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void flush() {
        try {
            out.flush();
        } catch (IOException ignored) {
            // A broken pipe means the terminal is gone; nothing to flush.
        }
    }

    @Override
    public void clear() {
        write(CLEAR);
    }

    @Override
    public void enterAlternateScreen() {
        write(ALT_SCREEN_ON);
    }

    @Override
    public void leaveAlternateScreen() {
        write(ALT_SCREEN_OFF);
    }

    @Override
    public void hideCursor() {
        write(CURSOR_HIDE);
    }

    @Override
    public void showCursor() {
        write(CURSOR_SHOW);
    }

    @Override
    public InputStream input() {
        return in;
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }
        closed = true;
        showCursor();
        write(RESET);
        leaveAlternateScreen();
        flush();
        Win32.restoreAll();
    }
}
