package dev.viola.engine.terminal;

import java.io.InputStream;

/**
 * Output surface plus size source for the engine. Implementations are free to
 * target a real console, a pipe, or a fake in-memory terminal for tests.
 */
public interface Terminal extends AutoCloseable {

    int width();

    int height();

    /** Re-query the terminal for its current size. */
    void refreshSize();

    void write(String s);

    void flush();

    void clear();

    void enterAlternateScreen();

    void leaveAlternateScreen();

    void hideCursor();

    void showCursor();

    InputStream input();

    @Override
    void close();
}
