package dev.viola.engine.backend.gdx;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import dev.viola.engine.Config;
import dev.viola.engine.game.ticker.Ticker;
import dev.viola.engine.game.ticker.VariableTicker;
import dev.viola.engine.scene.Scene;

/** Boots a libGDX window. */
public final class GdxLauncher {

    private GdxLauncher() {
    }

    public static void launch(Scene initial, Config config, boolean screenshotMode) {
        launch(initial, config, new VariableTicker(), screenshotMode);
    }

    public static void launch(Scene initial, Config config, Ticker ticker, boolean screenshotMode) {
        Lwjgl3ApplicationConfiguration lwjgl = new Lwjgl3ApplicationConfiguration();
        lwjgl.setTitle("ASCII Engine");
        lwjgl.setWindowedMode(config.windowWidth(), config.windowHeight());
        lwjgl.setResizable(true);
        // Vsync paces the frame loop to the display refresh rate (e.g. 280 Hz);
        // no fixed FPS cap. Simulation time is driven by the ticker instead.
        lwjgl.setForegroundFPS(0);
        lwjgl.useVsync(true);
        new Lwjgl3Application(new GdxBackend(initial, config.defaultZoom(), config.hudColumns(),
                config.borderPixels(), ticker, screenshotMode), lwjgl);
    }
}
