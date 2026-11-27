package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import dev.viola.engine.core.Cell;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.EventBus;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.ResizeEvent;
import dev.viola.engine.event.TickEvent;
import dev.viola.engine.scene.Scene;
import dev.viola.engine.scene.SceneStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Backend-agnostic game core with two layers:
 * <ul>
 *   <li>{@link #grid()} — the game viewport, rendered at a variable zoom;</li>
 *   <li>{@link #uiGrid()} — the UI layer at fixed scale and window size.</li>
 * </ul>
 * The UI grid is transparent by default, so overlays do not hide the game.
 */
public final class Game {

    private static final Logger log = LogManager.getLogger(Game.class);

    private final EventBus bus = new EventBus();
    private final SceneStack scenes;
    private final GameContext ctx;

    private Grid grid;
    private Grid uiGrid;
    private Ticker ticker = new VariableTicker();
    private long tickIndex;
    private boolean started;
    private volatile boolean running = true;

    public Game(int cols, int rows) {
        this(cols, rows, 0, 0);
    }

    public Game(int gameCols, int gameRows, int uiCols, int uiRows) {
        this.grid = new Grid(gameCols, gameRows);
        this.uiGrid = uiCols > 0 && uiRows > 0 ? new Grid(uiCols, uiRows) : null;
        this.ctx = new GameContext(bus);
        this.scenes = new SceneStack(ctx);
        this.ctx.setScenes(scenes);
        this.ctx.setQuitHandler(() -> running = false);
        this.ctx.setScreenSize(gameCols, gameRows);
        this.ctx.setUiSize(uiCols, uiRows);
    }

    public void start(Scene initial) {
        if (started) {
            throw new IllegalStateException("game already started");
        }
        started = true;
        scenes.push(initial);
        log.info("Game started: scene={}, game={}x{}, ui={}x{}",
                initial.getClass().getSimpleName(),
                grid.width(), grid.height(),
                ctx.uiWidth(), ctx.uiHeight());
    }

    public void keyDown(KeyEvent event) {
        scenes.handleKey(event);
    }

    /** Chooses how simulation steps are driven; defaults to one update per frame. */
    public void setTicker(Ticker ticker) {
        this.ticker = ticker == null ? new VariableTicker() : ticker;
    }

    /**
     * Convenience for real-time games: runs simulation at a fixed
     * {@code ticksPerSecond}, decoupled from the render frame rate (which vsync
     * lets run at the display refresh rate, e.g. 280 Hz).
     */
    public void setTicksPerSecond(int ticksPerSecond) {
        this.ticker = new FixedStepTicker(1.0 / Math.max(1, ticksPerSecond));
    }

    public void tick(double frameDelta) {
        ticker.tick(frameDelta, step -> {
            bus.emit(new TickEvent(step, ++tickIndex));
            scenes.update(step);
        });

        if (ticker instanceof FixedStepTicker fixed) {
            ctx.setFrameTiming(fixed.alpha(), fixed.step());
        } else {
            ctx.setFrameTiming(1.0, frameDelta);
        }

        double dt = frameDelta;
        grid.clear();
        scenes.render(grid, dt);

        if (uiGrid != null) {
            uiGrid.clearTo(Cell.EMPTY);
            scenes.renderUi(uiGrid, dt);
        }
    }

    public void resize(int gameCols, int gameRows, int uiCols, int uiRows) {
        this.grid = new Grid(gameCols, gameRows);
        this.uiGrid = uiCols > 0 && uiRows > 0 ? new Grid(uiCols, uiRows) : null;
        ctx.setScreenSize(gameCols, gameRows);
        ctx.setUiSize(uiCols, uiRows);
        log.info("Game resized: game={}x{}, ui={}x{}", gameCols, gameRows, uiCols, uiRows);
        bus.emit(new ResizeEvent(gameCols, gameRows));
    }

    public Grid grid() {
        return grid;
    }

    /** UI layer grid, or null when not configured. */
    public Grid uiGrid() {
        return uiGrid;
    }

    public GameContext context() {
        return ctx;
    }

    public EventBus bus() {
        return bus;
    }

    public boolean isRunning() {
        return running;
    }

    public void stop() {
        running = false;
    }

    public void shutdown() {
        scenes.clear();
    }
}
