package dev.viola.engine.demo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import dev.viola.engine.world.Entity;
import dev.viola.engine.demo.entity.Item;
import dev.viola.engine.demo.entity.Monster;
import dev.viola.engine.demo.entity.Player;
import dev.viola.engine.demo.entity.Wall;
import dev.viola.engine.ui.widget.Button;
import dev.viola.engine.ui.widget.Divider;
import dev.viola.engine.ui.widget.Label;
import dev.viola.engine.ui.widget.ListView;
import dev.viola.engine.ui.widget.layout.Row;

import dev.viola.engine.core.camera.Camera;
import dev.viola.engine.core.Cell;
import dev.viola.engine.core.Color;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import dev.viola.engine.event.NotifyEvent;
import dev.viola.engine.input.InputMap;
import dev.viola.engine.scene.Scene;
import dev.viola.engine.ui.DebugOverlay;
import dev.viola.engine.ui.DialogueBox;
import dev.viola.engine.ui.Hud;
import dev.viola.engine.ui.Prompt;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Playable demonstration: object-oriented entities, a following camera, a HUD
 * with an interactive widget tree, and paged UI on the fixed-scale UI layer.
 */
public final class DemoScene extends Scene {

    private static final Logger log = LogManager.getLogger(DemoScene.class);

    public enum StartUi { NONE, PROMPT, DIALOGUE }

    private static final int DEFAULT_WIDTH = 160;
    private static final int DEFAULT_HEIGHT = 80;
    private static final int HUD_WIDTH = 20;

    private final List<Entity> entities = new ArrayList<>();
    private final dev.viola.engine.world.tile.TileMap map;
    private final Player player;
    private final Camera camera = new Camera(1, 1, 1, 1);
    private final Hud hud = new Hud(HUD_WIDTH, "STATUS");
    private final DebugOverlay debug = new DebugOverlay();
    private final StartUi startUi;
    private final Deque<String> notifications = new ArrayDeque<>();
    private double moveCooldown;

    private final InputMap input = new InputMap()
            .bind("up", KeyType.UP)
            .bind("down", KeyType.DOWN)
            .bind("left", KeyType.LEFT)
            .bind("right", KeyType.RIGHT)
            .bind("prompt", KeyType.ENTER)
            .bind("quit", KeyType.ESCAPE)
            .bindChar("dialogue", 't');

    public DemoScene() {
        this(StartUi.NONE);
    }

    public DemoScene(boolean openPromptOnStart) {
        this(openPromptOnStart ? StartUi.PROMPT : StartUi.NONE);
    }

    public DemoScene(StartUi startUi) {
        this.startUi = startUi;

        map = DemoTiles.loadDefaultMap();
        int w = map.width();
        int h = map.height();

        player = new Player(w / 2, h / 2);
        entities.add(player);
        // Clear a 3x3 spawn area so the player never starts inside water or wall.
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                map.set(player.x() + dx, player.y() + dy, DemoTiles.FLOOR);
            }
        }

        buildHud();
    }

    private void buildHud() {
        Row actions = new Row()
                .add(new Button("Prompt", this::showPrompt));

        ListView optionView = new ListView(
                () -> List.of("testoption1", "testoption2", "testoption3"),
                5,
                this::onOptionSelected);

        hud.content()
                .add(new Label(() -> String.format("pos %d,%d", player.x(), player.y())))
                .add(new Label(() -> String.format("cam %d,%d", camera.viewX(), camera.viewY())))
                .add(new Divider())
                .add(actions)
                .add(new Divider())
                .add(optionView)
                .add(new Divider())
                .add(new Label(this::latestNotification));
    }

    private static String nameOf(Entity entity) {
        return String.format("%-6s %d,%d",
                entity.getClass().getSimpleName(), entity.x(), entity.y());
    }

    private void onOptionSelected(int index) {
        log.info("Selected option {}", index);
        ctx.bus().emit(new NotifyEvent("testoption" + (index + 1)));
    }

    private String latestNotification() {
        return notifications.isEmpty() ? "" : notifications.peekFirst();
    }

    public int mapWidth() {
        return map.width();
    }

    public int mapHeight() {
        return map.height();
    }

    public int playerX() {
        return player.x();
    }

    public int playerY() {
        return player.y();
    }

    @Override
    public void onEnter() {
        ctx.bus().on(NotifyEvent.class, event -> {
            notifications.addFirst(event.message());
            while (notifications.size() > 3) {
                notifications.removeLast();
            }
        });

        syncCamera();
        // Start centered; the dead-zone follow takes over afterwards.
        camera.centerOn(player.x(), player.y());
        if (startUi == StartUi.PROMPT) {
            showPrompt();
        } else if (startUi == StartUi.DIALOGUE) {
            showDialogue();
        }
    }

    private Rect uiGameArea() {
        return new Rect(0, 0,
                Math.max(10, ctx.uiWidth() - HUD_WIDTH),
                Math.max(10, ctx.uiHeight()));
    }

    private void syncCamera() {
        camera.setViewport(Math.max(1, ctx.screenWidth()), Math.max(1, ctx.screenHeight()));
        camera.setWorldSize(map.width(), map.height());
        camera.follow(player.x(), player.y(), 8, 5);
    }

    private void showPrompt() {
        log.debug("Opening prompt");
        Prompt prompt = Prompt.in(
                uiGameArea(),
                "About",
                List.of(
                        "Reusable ASCII game engine core.",
                        "The HUD is an interactive widget tree:",
                        "labels, buttons, lists, rows, dividers.",
                        "",
                        "Choose CallEvent to close this prompt",
                        "and publish an event to the HUD.",
                        "",
                        "Arrows move. Enter opens this. T talks. Esc quits."
                ),
                List.of("OK", "CallEvent"));
        prompt.onSelect(index -> {
            if (index == 1) {
                ctx.bus().emit(new NotifyEvent("CallEvent fired from prompt"));
            }
        });
        ctx.scenes().push(prompt);
    }

    private void showDialogue() {
        log.debug("Opening dialogue");
        ctx.scenes().push(DialogueBox.in(
                uiGameArea(),
                "Narrator",
                List.of(
                        "You stand at the edge of the world.",
                        "The engine hums beneath your feet.",
                        "Somewhere east, a grey wall rises.",
                        "To the north, a single red thing waits.",
                        "The camera follows you as you walk.",
                        "Press Enter or Space to turn the page.",
                        "The last page closes the dialogue.",
                        "You feel watched. Probably nothing."
                )));
    }

    private static final double HELD_MOVE_INTERVAL = 0.12;

    @Override
    public void update(double dt) {
        moveCooldown -= dt;

        // Held-key movement: repeat at a fixed interval while a direction is down.
        // Skipped while the HUD owns the keyboard.
        if (moveCooldown <= 0 && !hud.hasFocus()) {
            dev.viola.engine.input.InputState state = ctx.inputState();
            int dx = (state.isDown(KeyType.RIGHT) || state.isCharDown('d') ? 1 : 0)
                    - (state.isDown(KeyType.LEFT) || state.isCharDown('a') ? 1 : 0);
            int dy = (state.isDown(KeyType.DOWN) || state.isCharDown('s') ? 1 : 0)
                    - (state.isDown(KeyType.UP) || state.isCharDown('w') ? 1 : 0);
            if (dx != 0 || dy != 0) {
                if (player.tryMove(dx, dy, map, entities)) {
                    moveCooldown = HELD_MOVE_INTERVAL;
                }
            }
        }

        // Sync AFTER movement so the camera always matches the current position.
        syncCamera();
    }

    @Override
    public void render(Grid grid, double dt) {
        grid.clear(Color.GRAY, Color.BLACK);
        dev.viola.engine.world.tile.TileMapRenderer.render(grid, map, camera);

        for (Entity entity : entities) {
            if (!camera.isVisible(entity.x(), entity.y())) {
                continue;
            }
            grid.put(camera.screenX(entity.x()), camera.screenY(entity.y()),
                    new Cell(entity.glyph(), entity.color(), Color.BLACK));
        }
    }

    @Override
    public void renderUi(Grid ui, double dt) {
        hud.draw(ui);
        debug.draw(ui, List.of(
                hud.hasFocus() ? "HUD FOCUS  Tab/Esc to leave" : "Tab: HUD focus",
                "entities " + entities.size()));
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        if (event.is(KeyType.TAB)) {
            hud.toggleFocus();
            return true;
        }
        if (hud.hasFocus()) {
            if (event.is(KeyType.ESCAPE)) {
                hud.toggleFocus();
                return true;
            }
            return hud.handleKey(event);
        }

        String action = input.actionFor(event);
        if (action == null) {
            return false;
        }
        switch (action) {
            case "up", "down", "left", "right" -> {
                int dx = action.equals("right") ? 1 : action.equals("left") ? -1 : 0;
                int dy = action.equals("down") ? 1 : action.equals("up") ? -1 : 0;
                player.tryMove(dx, dy, map, entities);
                moveCooldown = HELD_MOVE_INTERVAL;
            }
            case "prompt" -> showPrompt();
            case "dialogue" -> showDialogue();
            case "quit" -> ctx.quit();
            default -> {
                return false;
            }
        }
        return true;
    }
}
