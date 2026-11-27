package dev.viola.engine.backend.gdx;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Graphics;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.PixmapIO;
import com.badlogic.gdx.utils.ScreenUtils;
import dev.viola.engine.game.Game;
import dev.viola.engine.scene.Scene;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

/**
 * libGDX application driving the game core. Layout math lives in {@link Layout};
 * this class only wires input, zoom, fullscreen, and the frame loop.
 */
public final class GdxBackend extends ApplicationAdapter {

    private static final Logger log = LogManager.getLogger(GdxBackend.class);

    static final int MIN_ZOOM = 1;
    static final int MAX_ZOOM = 3;

    private static final int UI_SCALE = 2;

    private final Scene initial;
    private final int hudCols;
    private final int borderPx;
    private final boolean screenshotMode;

    private Game game;
    private GdxGridRenderer renderer;
    private int zoom;
    private boolean pendingRebuild;
    private boolean pendingFullscreen;
    private boolean fullscreen;
    private int savedX = 100;
    private int savedY = 100;
    private int savedW = 1536;
    private int savedH = 864;
    private int frame;
    private final dev.viola.engine.game.ticker.Ticker ticker;

    public GdxBackend(Scene initial, int zoom, int hudCols, int borderPx,
                      dev.viola.engine.game.ticker.Ticker ticker, boolean screenshotMode) {
        this.ticker = ticker == null ? new dev.viola.engine.game.ticker.VariableTicker() : ticker;
        this.initial = initial;
        this.zoom = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom));
        this.hudCols = Math.max(8, hudCols);
        this.borderPx = Math.max(0, borderPx);
        this.screenshotMode = screenshotMode;
    }

    @Override
    public void create() {
        buildLayout();
        GdxInput gdxInput = new GdxInput(game, this::requestZoom, this::requestFullscreen);
        Gdx.input.setInputProcessor(gdxInput);
        game.context().setInputState(gdxInput);
    }

    @Override
    public void render() {
        if (pendingFullscreen) {
            pendingFullscreen = false;
            applyFullscreenToggle();
        }
        if (pendingRebuild) {
            pendingRebuild = false;
            buildLayout();
        }

        game.tick(Gdx.graphics.getDeltaTime());
        // present() clears and skips entirely when the frame is unchanged.
        renderer.present(game.grid(), game.uiGrid());

        frame++;
        if (screenshotMode) {
            if (frame == 5) {
                Gdx.graphics.setWindowedMode(1600, 900);
            }
            if (frame >= 12) {
                saveScreenshot(Gdx.files.absolute("screenshot.png"));
                Gdx.app.exit();
            }
        }
        if (!game.isRunning()) {
            Gdx.app.exit();
        }
    }

    @Override
    public void resize(int width, int height) {
        if (game == null) {
            return;
        }
        if (renderer != null && width == renderer.layout().windowWidth()
                && height == renderer.layout().windowHeight()) {
            renderer.resize(width, height);
        } else {
            pendingRebuild = true;
        }
    }

    @Override
    public void dispose() {
        if (game != null) {
            game.shutdown();
        }
        if (renderer != null) {
            renderer.dispose();
        }
    }

    private void requestZoom(int delta) {
        int next = Math.max(MIN_ZOOM, Math.min(MAX_ZOOM, zoom + delta));
        if (next != zoom) {
            zoom = next;
            log.info("Zoom changed to {}x", zoom);
            pendingRebuild = true;
        }
    }

    private void requestFullscreen() {
        pendingFullscreen = true;
    }

    private void applyFullscreenToggle() {
        long handle = ((Lwjgl3Graphics) Gdx.graphics).getWindow().getWindowHandle();
        if (fullscreen) {
            fullscreen = false;
            GLFW.glfwSetWindowMonitor(handle, 0L, savedX, savedY, savedW, savedH,
                    GLFW.GLFW_DONT_CARE);
            return;
        }
        fullscreen = true;
        int[] x = new int[1];
        int[] y = new int[1];
        GLFW.glfwGetWindowPos(handle, x, y);
        savedX = x[0];
        savedY = y[0];
        savedW = Math.max(320, Gdx.graphics.getWidth());
        savedH = Math.max(240, Gdx.graphics.getHeight());

        long monitor = GLFW.glfwGetPrimaryMonitor();
        GLFWVidMode mode = GLFW.glfwGetVideoMode(monitor);
        if (mode != null) {
            GLFW.glfwSetWindowMonitor(handle, monitor, 0, 0,
                    mode.width(), mode.height(), mode.refreshRate());
        }
    }

    private void buildLayout() {
        int w = Math.max(64, Gdx.graphics.getWidth());
        int h = Math.max(64, Gdx.graphics.getHeight());
        Layout layout = Layout.compute(w, h, zoom, UI_SCALE, hudCols, borderPx);

        if (game == null) {
            game = new Game(layout.gameCols(), layout.gameRows(), layout.uiCols(), layout.uiRows());
            game.setTicker(ticker);
            game.start(initial);
        } else {
            game.resize(layout.gameCols(), layout.gameRows(), layout.uiCols(), layout.uiRows());
        }

        if (renderer != null) {
            renderer.dispose();
        }
        renderer = new GdxGridRenderer(layout);
        renderer.resize(w, h);
    }

    private static void saveScreenshot(FileHandle file) {
        int w = Gdx.graphics.getWidth();
        int h = Gdx.graphics.getHeight();
        Pixmap raw = ScreenUtils.getFrameBufferPixmap(0, 0, w, h);
        Pixmap flipped = new Pixmap(w, h, Pixmap.Format.RGBA8888);
        flipped.setBlending(Pixmap.Blending.None);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                flipped.drawPixel(x, h - 1 - y, raw.getPixel(x, y));
            }
        }
        PixmapIO.writePNG(file, flipped);
        raw.dispose();
        flipped.dispose();
    }
}
