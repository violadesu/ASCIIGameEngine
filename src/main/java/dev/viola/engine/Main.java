package dev.viola.engine;

import dev.viola.engine.backend.gdx.GdxLauncher;
import dev.viola.engine.backend.terminal.TerminalBackend;
import dev.viola.engine.demo.DemoScene;
import dev.viola.engine.game.Game;
import dev.viola.engine.scene.Scene;
import dev.viola.engine.terminal.Terminal;
import dev.viola.engine.terminal.Terminals;

/**
 * Entry point.
 *
 * <ul>
 *   <li>(no args) — libGDX game window</li>
 *   <li>{@code --terminal} — character terminal</li>
 *   <li>{@code --screenshot} — render a few frames, save screenshot.png, exit</li>
 * </ul>
 *
 * <p>The map editor is a separate Swing application under {@code map-editor/}.
 */
public final class Main {

    private static final int HUD_COLS = 20;

    /** Real-time simulation rate; render frames follow vsync instead. */
    private static final int TICKS_PER_SECOND = 60;

    private Main() {
    }

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0] : "";
        if ("--terminal".equals(mode)) {
            runTerminal();
            return;
        }

        Config config = Config.load();
        boolean screenshot = java.util.Arrays.asList(args).contains("--screenshot");

        if (java.util.Arrays.asList(args).contains("--rogue")) {
            // Real-time Rogue: fixed simulation ticks, held-key movement.
            GdxLauncher.launch(new dev.viola.engine.demo.rogue.RogueScene(true), config,
                    new dev.viola.engine.game.ticker.FixedStepTicker(1.0 / TICKS_PER_SECOND), screenshot);
            return;
        }

        if (java.util.Arrays.asList(args).contains("--rt")) {
            // Real-time demo: fixed timestep + held-key movement.
            GdxLauncher.launch(new dev.viola.engine.demo.RealTimeDemoScene(), config,
                    new dev.viola.engine.game.ticker.FixedStepTicker(1.0 / TICKS_PER_SECOND), screenshot);
            return;
        }

        Scene scene = new DemoScene(screenshot ? DemoScene.StartUi.PROMPT : DemoScene.StartUi.NONE);
        GdxLauncher.launch(scene, config, screenshot);
    }

    private static void runTerminal() {
        Terminal terminal = Terminals.create();
        try (Terminal t = terminal) {
            int gameCols = Math.max(20, terminal.width() - HUD_COLS);
            Game game = new Game(gameCols, terminal.height(), terminal.width(), terminal.height());
            new TerminalBackend(terminal, game).run(new DemoScene());
        }
    }
}
