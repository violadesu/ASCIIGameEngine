package dev.viola.engine.backend.terminal;

import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.game.Game;
import dev.viola.engine.render.AnsiGridRenderer;
import dev.viola.engine.scene.Scene;
import dev.viola.engine.terminal.InputParser;
import dev.viola.engine.terminal.Terminal;

/**
 * Character-terminal backend. Terminal cells are uniform and there is no zoom,
 * so the game grid and the transparent UI layer are composited into one screen
 * buffer before diffing.
 */
public final class TerminalBackend {

    private static final int TARGET_FPS = 60;
    private static final long RESIZE_POLL_NS = 200_000_000L;
    private static final int HUD_COLS = 20;

    private final Terminal terminal;
    private final InputParser input;
    private final AnsiGridRenderer renderer;
    private final Game game;

    private Grid screen;
    private long lastResizePoll;

    public TerminalBackend(Terminal terminal, Game game) {
        this.terminal = terminal;
        this.game = game;
        this.input = new InputParser(terminal.input());
        this.renderer = new AnsiGridRenderer(terminal);
    }

    public void run(Scene initial) {
        terminal.enterAlternateScreen();
        terminal.hideCursor();
        terminal.clear();
        terminal.refreshSize();
        layout();
        game.start(initial);
        input.start();

        long last = System.nanoTime();
        try {
            while (game.isRunning()) {
                long frameStart = System.nanoTime();
                double dt = Math.min((frameStart - last) / 1e9, 0.1);
                last = frameStart;

                pollResize(frameStart);

                KeyEvent key;
                while ((key = input.poll()) != null) {
                    game.keyDown(key);
                }

                game.tick(dt);
                compose();
                renderer.present(screen);

                long sleep = 1_000_000_000L / TARGET_FPS - (System.nanoTime() - frameStart);
                if (sleep > 1_000_000L) {
                    Thread.sleep(sleep / 1_000_000L, (int) (sleep % 1_000_000L));
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            input.stop();
            game.shutdown();
            terminal.showCursor();
            terminal.leaveAlternateScreen();
            terminal.write("\u001b[0m");
            terminal.flush();
        }
    }

    private void layout() {
        int w = terminal.width();
        int h = terminal.height();
        int gameCols = Math.max(20, w - HUD_COLS);
        game.resize(gameCols, h, w, h);
        screen = new Grid(w, h);
    }

    private void compose() {
        screen.clear();

        Grid gameGrid = game.grid();
        for (int y = 0; y < gameGrid.height(); y++) {
            for (int x = 0; x < gameGrid.width(); x++) {
                screen.put(x, y, gameGrid.get(x, y));
            }
        }

        Grid ui = game.uiGrid();
        if (ui != null) {
            for (int y = 0; y < ui.height(); y++) {
                for (int x = 0; x < ui.width(); x++) {
                    Cell cell = ui.get(x, y);
                    if (!cell.isEmpty()) {
                        screen.put(x, y, cell);
                    }
                }
            }
        }
    }

    private void pollResize(long now) {
        if (now - lastResizePoll < RESIZE_POLL_NS) {
            return;
        }
        lastResizePoll = now;
        terminal.refreshSize();
        int w = terminal.width();
        int h = terminal.height();
        if (w != screen.width() || h != screen.height()) {
            layout();
        }
    }
}
