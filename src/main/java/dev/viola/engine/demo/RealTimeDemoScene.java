package dev.viola.engine.demo;

import dev.viola.engine.core.camera.Camera;
import dev.viola.engine.core.Cell;
import dev.viola.engine.core.Color;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import dev.viola.engine.input.InputState;
import dev.viola.engine.scene.Scene;
import dev.viola.engine.world.tile.TileMap;
import dev.viola.engine.world.tile.TileMapRenderer;

/**
 * Real-time demonstration: holding a direction key moves continuously (level
 * input, not edge input), with axis-separated terrain collision. Built to show
 * the engine is not tied to turn-based movement.
 */
public final class RealTimeDemoScene extends Scene {

    private static final float SPEED = 8f;

    private static final org.apache.logging.log4j.Logger log =
            org.apache.logging.log4j.LogManager.getLogger(RealTimeDemoScene.class);

    private final TileMap map = DemoTiles.loadDefaultMap();
    private final Camera camera = new Camera(1, 1, 1, 1);
    private float playerX = map.width() / 2f;
    private float playerY = map.height() / 2f;
    private double elapsed;
    private long lastInputLog;

    {
        // Clear a 5x5 spawn area so the player never starts inside water or wall.
        for (int dy = -2; dy <= 2; dy++) {
            for (int dx = -2; dx <= 2; dx++) {
                map.set((int) playerX + dx, (int) playerY + dy, DemoTiles.FLOOR);
            }
        }
    }

    public float playerX() {
        return playerX;
    }

    public float playerY() {
        return playerY;
    }

    @Override
    public void onEnter() {
        syncCamera();
        // Start centered; the dead-zone follow takes over afterwards.
        camera.centerOn((int) playerX, (int) playerY);
    }

    @Override
    public void update(double dt) {
        elapsed += dt;
        InputState input = ctx.inputState();

        boolean up = input.isDown(KeyType.UP) || input.isCharDown('w');
        boolean down = input.isDown(KeyType.DOWN) || input.isCharDown('s');
        boolean left = input.isDown(KeyType.LEFT) || input.isCharDown('a');
        boolean right = input.isDown(KeyType.RIGHT) || input.isCharDown('d');

        float dx = (right ? 1 : 0) - (left ? 1 : 0);
        float dy = (down ? 1 : 0) - (up ? 1 : 0);

        if (System.nanoTime() - lastInputLog > 1_000_000_000L) {
            lastInputLog = System.nanoTime();
            log.info("input up={} down={} left={} right={} w={} a={} s={} d={} -> dx={} dy={} pos={},{}",
                    input.isDown(KeyType.UP), input.isDown(KeyType.DOWN),
                    input.isDown(KeyType.LEFT), input.isDown(KeyType.RIGHT),
                    input.isCharDown('w'), input.isCharDown('a'),
                    input.isCharDown('s'), input.isCharDown('d'),
                    dx, dy, playerX, playerY);
        }

        if (dx != 0 || dy != 0) {
            float length = (float) Math.sqrt(dx * dx + dy * dy);
            dx /= length;
            dy /= length;
            float step = SPEED * (float) dt;
            moveX(dx * step);
            moveY(dy * step);
        }
        syncCamera();
    }

    /** Moves along X if the target cell is not blocking. */
    private void moveX(float amount) {
        if (amount == 0) {
            return;
        }
        float next = playerX + amount;
        int probeX = (int) (amount > 0 ? next + 1 : next);
        int cellY = (int) playerY;
        if (probeX >= 0 && probeX < map.width() && !map.isBlocking(probeX, cellY)) {
            playerX = Math.max(0, Math.min(map.width() - 1, next));
        }
    }

    private void moveY(float amount) {
        if (amount == 0) {
            return;
        }
        float next = playerY + amount;
        int probeY = (int) (amount > 0 ? next + 1 : next);
        int cellX = (int) playerX;
        if (probeY >= 0 && probeY < map.height() && !map.isBlocking(cellX, probeY)) {
            playerY = Math.max(0, Math.min(map.height() - 1, next));
        }
    }

    private boolean centered = true;

    private void syncCamera() {
        camera.setViewport(Math.max(1, ctx.screenWidth()), Math.max(1, ctx.screenHeight()));
        camera.setWorldSize(map.width(), map.height());
        if (centered) {
            camera.centerOn((int) playerX, (int) playerY);
        } else {
            camera.follow((int) playerX, (int) playerY, 8, 5);
        }
    }

    @Override
    public void render(Grid grid, double dt) {
        grid.clear(Color.GRAY, Color.BLACK);
        TileMapRenderer.render(grid, map, camera);
        // Convert world position to screen before drawing, same as the map.
        grid.put(camera.screenX((int) playerX), camera.screenY((int) playerY),
                new Cell('@', Color.WHITE, Color.BLACK));
    }

    @Override
    public void renderUi(Grid ui, double dt) {
        // Live key state on screen: if pressing a key does not change this line,
        // the input never reached the game.
        InputState input = ctx.inputState();
        String keys = String.format("%s%s%s%s %s%s%s%s",
                input.isDown(KeyType.UP) ? "U" : "-",
                input.isDown(KeyType.DOWN) ? "D" : "-",
                input.isDown(KeyType.LEFT) ? "L" : "-",
                input.isDown(KeyType.RIGHT) ? "R" : "-",
                input.isCharDown('w') ? "W" : "-",
                input.isCharDown('a') ? "A" : "-",
                input.isCharDown('s') ? "S" : "-",
                input.isCharDown('d') ? "D" : "-");

        String status = String.format(" REALTIME pos %.1f,%.1f t=%.1fs keys=%s cam=%s F3 Esc",
                playerX, playerY, elapsed, keys, centered ? "center" : "follow");
        ui.drawText(0, ui.height() - 1, status, Color.GRAY, Color.BLACK);
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        if (event.is(KeyType.ESCAPE)) {
            ctx.quit();
            return true;
        }
        if (event.is(KeyType.F3)) {
            centered = !centered;
            log.info("Camera mode: {}", centered ? "centered" : "dead-zone follow");
            return true;
        }
        return false;
    }
}
