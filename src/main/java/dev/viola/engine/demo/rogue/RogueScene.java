package dev.viola.engine.demo.rogue;

import dev.viola.engine.core.Cell;
import dev.viola.engine.core.Color;
import dev.viola.engine.core.camera.Camera;
import dev.viola.engine.core.camera.Interpolation;
import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.demo.rogue.entity.Item;
import dev.viola.engine.demo.rogue.entity.Monster;
import dev.viola.engine.demo.rogue.entity.Player;
import dev.viola.engine.event.EventBus;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import dev.viola.engine.game.Saveable;
import dev.viola.engine.input.InputState;
import dev.viola.engine.scene.Scene;
import dev.viola.engine.world.Fov;
import dev.viola.engine.world.tile.TileMap;
import dev.viola.engine.world.tile.TileType;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInput;
import java.io.DataInputStream;
import java.io.DataOutput;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Real-time Rogue: rooms and corridors, field of view with a remembered map,
 * monsters that chase, items, stairs, and combat.
 *
 * <p>Simulation runs on fixed ticks (the launcher uses {@code FixedStepTicker}
 * at 60 ticks per second); rendering happens every frame and interpolates the
 * player position with {@link dev.viola.engine.game.GameContext#renderAlpha()}.
 * Movement is held-key driven: a direction key moves the player once per
 * {@link #MOVE_INTERVAL}. Monsters act on their own timer through
 * {@link Monster#onTick(dev.viola.engine.event.TickEvent)}.
 *
 * <p>Rendering has three states per cell: visible (lit), explored but out of
 * sight (dim grey memory), and unknown (black). The player is drawn through the
 * float-glyph layer so smoothing can slide it between cells.
 */
public final class RogueScene extends Scene implements Saveable {

    private static final int MAP_W = 64;
    private static final int MAP_H = 40;
    private static final int FOV_RADIUS = 10;
    private static final double LIGHT_FALLOFF = 0.3;

    /** Seconds per player step while a direction is held. */
    private static final double MOVE_INTERVAL = 0.12;
    private static final double MOVE_DURATION = MOVE_INTERVAL;
    private static final Interpolation MOVE_EASING = Interpolation.EASE_IN_OUT;

    /** Camera catch-up rate for the smoothed follow; larger is snappier. */
    private static final double CAMERA_RESPONSIVENESS = 14.0;

    /** Seconds between monster actions. */
    private static final double MONSTER_INTERVAL = 0.5;

    /** Save file lives next to the working directory. */
    private static final Path SAVE_FILE = Path.of("rogue-save.dat");
    private static final int SAVE_VERSION = 1;

    private static final Color MEMORY_WALL = new Color(45, 45, 55);
    private static final Color MEMORY_ITEM = new Color(90, 80, 40);

    private TileMap map;
    private float[] light;
    private boolean[] explored;
    private Player player;
    private int floor = 1;
    private long seed = 42;

    private final List<Monster> monsters = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();
    private final Map<Monster, EventBus.Subscription> monsterTicks = new LinkedHashMap<>();
    private final Deque<String> log = new ArrayDeque<>();
    private final Camera camera = new Camera(1, 1, 1, 1);
    private final Random random = new Random();

    private boolean smoothMove;
    private double moveCooldown;
    private int prevPlayerX;
    private int prevPlayerY;
    private double moveT = 1.0;
    private double cameraPrevX;
    private double cameraPrevY;

    public RogueScene() {
        this(true);
    }

    public RogueScene(boolean smoothMovement) {
        this.smoothMove = smoothMovement;
        newLevel();
    }

    private void newLevel() {
        map = DungeonGenerator.generate(MAP_W, MAP_H, seed + floor);
        int[] spawn = DungeonGenerator.findSpawn(map);
        player = new Player(spawn[0], spawn[1]);
        prevPlayerX = player.x();
        prevPlayerY = player.y();
        moveT = 1.0;
        moveCooldown = 0;
        explored = new boolean[MAP_W * MAP_H];
        monsters.clear();
        items.clear();

        for (int i = 0; i < 5 + floor; i++) {
            int[] p = randomFloorCell();
            char g = i % 3 == 0 ? 'r' : i % 3 == 1 ? 'd' : 'g';
            monsters.add(new Monster(g, "monster", 2 + floor, p[0], p[1], MONSTER_INTERVAL));
        }
        for (int i = 0; i < 4; i++) {
            int[] p = randomFloorCell();
            items.add(new Item(i % 2 == 0 ? Item.Kind.GOLD : Item.Kind.POTION, p[0], p[1]));
        }

        updateFov();
        log.addFirst("Floor " + floor);
        syncCamera();
        if (ctx != null) {
            camera.centerOn(player.x(), player.y());
        }
        subscribeTicks();
    }

    private int[] randomFloorCell() {
        for (int attempt = 0; attempt < 200; attempt++) {
            int x = 1 + random.nextInt(MAP_W - 2);
            int y = 1 + random.nextInt(MAP_H - 2);
            if (!map.isBlocking(x, y) && !(x == player.x() && y == player.y())) {
                return new int[]{x, y};
            }
        }
        return new int[]{player.x(), player.y()};
    }

    private void updateFov() {
        int width = map.width();
        light = Fov.computeLight(MAP_W, MAP_H,
                index -> map.at(index % width, index / width).opaque(),
                player.x(), player.y(), FOV_RADIUS, LIGHT_FALLOFF);
        for (int i = 0; i < light.length; i++) {
            if (light[i] > 0f) {
                explored[i] = true;
            }
        }
    }

    private void syncCamera() {
        if (ctx == null) {
            return;
        }
        camera.setViewport(Math.max(1, ctx.screenWidth()), Math.max(1, ctx.screenHeight()));
        camera.setWorldSize(MAP_W, MAP_H);
    }

    @Override
    public void onEnter() {
        syncCamera();
        camera.centerOn(player.x(), player.y());
        subscribeTicks();
    }

    // ---- simulation (one fixed tick) ----

    @Override
    public void update(double dt) {
        if (ctx == null) {
            return;
        }
        syncCamera();
        cameraPrevX = camera.viewXf();
        cameraPrevY = camera.viewYf();
        pollMovement(dt);
        advanceMoveAnimation(dt);
        monsterTurns();
        updateCamera(dt);
    }

    /** Held-key movement, throttled to one step per {@link #MOVE_INTERVAL}. */
    private void pollMovement(double dt) {
        moveCooldown = Math.max(0, moveCooldown - dt);
        if (moveCooldown > 0) {
            return;
        }
        InputState input = ctx.inputState();
        int dx = 0;
        int dy = 0;
        if (input.isDown(KeyType.UP) || input.isCharDown('w')) {
            dy = -1;
        } else if (input.isDown(KeyType.DOWN) || input.isCharDown('s')) {
            dy = 1;
        } else if (input.isDown(KeyType.LEFT) || input.isCharDown('a')) {
            dx = -1;
        } else if (input.isDown(KeyType.RIGHT) || input.isCharDown('d')) {
            dx = 1;
        }
        if (dx == 0 && dy == 0) {
            return;
        }
        if (tryMove(dx, dy)) {
            moveCooldown = MOVE_INTERVAL;
        }
    }

    private void advanceMoveAnimation(double dt) {
        if (moveT < 1.0) {
            moveT = Math.min(1.0, moveT + dt / MOVE_DURATION);
        }
    }

    /** Subscribes every monster to TickEvent for the current floor. */
    private void subscribeTicks() {
        for (EventBus.Subscription sub : monsterTicks.values()) {
            sub.close();
        }
        monsterTicks.clear();
        if (ctx == null) {
            return;
        }
        for (Monster monster : monsters) {
            monsterTicks.put(monster, monster.attachTicks(ctx.bus()));
        }
    }

    private void removeMonster(Monster monster) {
        EventBus.Subscription sub = monsterTicks.remove(monster);
        if (sub != null) {
            sub.close();
        }
        monsters.remove(monster);
    }

    // ---- save / load ----

    @Override
    public void save(DataOutput out) throws IOException {
        out.writeInt(SAVE_VERSION);
        out.writeLong(seed);
        out.writeInt(floor);
        out.writeInt(player.hp());
        out.writeInt(player.x());
        out.writeInt(player.y());

        int words = (explored.length + 31) / 32;
        out.writeInt(words);
        for (int w = 0; w < words; w++) {
            int bits = 0;
            for (int bit = 0; bit < 32; bit++) {
                int index = w * 32 + bit;
                if (index < explored.length && explored[index]) {
                    bits |= 1 << bit;
                }
            }
            out.writeInt(bits);
        }

        out.writeInt(monsters.size());
        for (Monster monster : monsters) {
            out.writeChar(monster.glyph());
            out.writeUTF(monster.name());
            out.writeInt(monster.hp());
            out.writeInt(monster.x());
            out.writeInt(monster.y());
        }

        out.writeInt(items.size());
        for (Item item : items) {
            out.writeByte(item.kind().ordinal());
            out.writeInt(item.x());
            out.writeInt(item.y());
        }
    }

    @Override
    public void load(DataInput in) throws IOException {
        int version = in.readInt();
        if (version != SAVE_VERSION) {
            throw new IOException("unsupported save version " + version);
        }
        seed = in.readLong();
        floor = in.readInt();
        newLevel();

        player.setHp(in.readInt());
        player.setPosition(in.readInt(), in.readInt());

        int words = in.readInt();
        for (int w = 0; w < words; w++) {
            int bits = in.readInt();
            for (int bit = 0; bit < 32; bit++) {
                int index = w * 32 + bit;
                if (index < explored.length) {
                    explored[index] = (bits & (1 << bit)) != 0;
                }
            }
        }

        monsters.clear();
        int monsterCount = in.readInt();
        for (int i = 0; i < monsterCount; i++) {
            char glyph = in.readChar();
            String name = in.readUTF();
            int hp = in.readInt();
            int x = in.readInt();
            int y = in.readInt();
            monsters.add(new Monster(glyph, name, hp, x, y, MONSTER_INTERVAL));
        }

        items.clear();
        int itemCount = in.readInt();
        for (int i = 0; i < itemCount; i++) {
            Item.Kind kind = Item.Kind.values()[in.readByte()];
            int x = in.readInt();
            int y = in.readInt();
            items.add(new Item(kind, x, y));
        }

        prevPlayerX = player.x();
        prevPlayerY = player.y();
        moveT = 1.0;
        moveCooldown = 0;
        subscribeTicks();
        updateFov();
        log.addFirst("Loaded floor " + floor);
    }

    public void saveToFile() {
        try (DataOutputStream out = new DataOutputStream(
                new BufferedOutputStream(Files.newOutputStream(SAVE_FILE)))) {
            save(out);
            log.addFirst("Saved floor " + floor);
        } catch (IOException e) {
            log.addFirst("Save failed: " + e.getMessage());
        }
    }

    public void loadFromFile() {
        if (!Files.exists(SAVE_FILE)) {
            log.addFirst("No save file");
            return;
        }
        try (DataInputStream in = new DataInputStream(
                new BufferedInputStream(Files.newInputStream(SAVE_FILE)))) {
            load(in);
        } catch (IOException e) {
            log.addFirst("Load failed: " + e.getMessage());
        }
    }

    private boolean isVisibleCell(int x, int y) {
        return x >= 0 && y >= 0 && x < MAP_W && y < MAP_H && light[y * MAP_W + x] > 0f;
    }

    private Monster monsterAt(int x, int y) {
        for (Monster monster : monsters) {
            if (monster.x() == x && monster.y() == y) {
                return monster;
            }
        }
        return null;
    }

    private boolean tryMove(int dx, int dy) {
        int nx = player.x() + dx;
        int ny = player.y() + dy;

        Monster monster = monsterAt(nx, ny);
        if (monster != null) {
            boolean dead = monster.damage(1);
            log.addFirst("Hit " + monster.name() + " (" + Math.max(0, monster.hp()) + " hp)");
            if (dead) {
                removeMonster(monster);
                log.addFirst("Killed " + monster.name());
            }
            return true;
        }

        if (map.isBlocking(nx, ny)) {
            return false;
        }

        prevPlayerX = player.x();
        prevPlayerY = player.y();
        player.setPosition(nx, ny);

        if (smoothMove) {
            moveT = 0.0;
        } else {
            moveT = 1.0;
            camera.centerOn(nx, ny);
        }

        items.removeIf(item -> {
            if (item.x() == nx && item.y() == ny) {
                if (item.kind() == Item.Kind.GOLD) {
                    log.addFirst("Picked up gold");
                } else {
                    player.heal(5);
                    log.addFirst("Drank potion (+5 hp)");
                }
                return true;
            }
            return false;
        });

        if (map.at(nx, ny) == DungeonGenerator.STAIRS) {
            floor++;
            newLevel();
            return true;
        }

        updateFov();
        return true;
    }

    private void monsterTurns() {
        for (Monster monster : monsters) {
            if (!monster.readyToAct()) {
                continue;
            }
            int dist = Math.abs(monster.x() - player.x()) + Math.abs(monster.y() - player.y());
            monster.acted();
            if (!isVisibleCell(monster.x(), monster.y()) && dist > 8) {
                continue;
            }
            int dx = Integer.compare(player.x(), monster.x());
            int dy = Integer.compare(player.y(), monster.y());
            int nx = monster.x() + (random.nextBoolean() ? dx : 0);
            int ny = monster.y() + (random.nextBoolean() ? dy : 0);
            if (nx == monster.x() && ny == monster.y()) {
                continue;
            }
            if (nx == player.x() && ny == player.y()) {
                player.damage(1);
                log.addFirst("Monster hits you (" + player.hp() + " hp)");
                if (player.isDead()) {
                    log.addFirst("You died. Restarting.");
                    floor = 1;
                    player.reset();
                    newLevel();
                    return;
                }
            } else if (!map.isBlocking(nx, ny) && monsterAt(nx, ny) == null) {
                monster.setPosition(nx, ny);
            }
        }
    }

    private void updateCamera(double dt) {
        if (!smoothMove) {
            return;
        }
        double eased = MOVE_EASING.apply(moveT);
        double rx = prevPlayerX + (player.x() - prevPlayerX) * eased;
        double ry = prevPlayerY + (player.y() - prevPlayerY) * eased;
        camera.followSmooth(rx, ry, 6, 4, CAMERA_RESPONSIVENESS, dt);
    }

    // ---- rendering ----

    @Override
    public void render(Grid grid, double dt) {
        double alpha = ctx == null ? 1.0 : ctx.renderAlpha();
        double step = ctx == null ? 0.0 : ctx.tickStep();
        // Interpolate the camera between ticks only in smooth mode. Without
        // smoothing the camera snaps in centerOn, and interpolating after that
        // snap slides the view backwards for part of a tick — visible jitter.
        double camAlpha = smoothMove ? alpha : 1.0;
        double camX = cameraPrevX + (camera.viewXf() - cameraPrevX) * camAlpha;
        double camY = cameraPrevY + (camera.viewYf() - cameraPrevY) * camAlpha;

        grid.clear(Color.BLACK, Color.BLACK);

        for (int y = 0; y < MAP_H; y++) {
            for (int x = 0; x < MAP_W; x++) {
                int sx = (int) Math.round(x - camX);
                int sy = (int) Math.round(y - camY);
                if (sx < 0 || sy < 0 || sx >= grid.width() || sy >= grid.height()) {
                    continue;
                }
                int index = y * MAP_W + x;
                TileType tile = map.at(x, y);

                if (light[index] > 0f) {
                    float intensity = Math.max(0.3f, light[index]);
                    grid.put(sx, sy, new Cell(tile.glyph(), tile.fg().scale(intensity), Color.BLACK));
                } else if (explored[index]) {
                    if (tile.opaque()) {
                        grid.put(sx, sy, new Cell('#', MEMORY_WALL, Color.BLACK));
                    } else if (tile == DungeonGenerator.STAIRS) {
                        grid.put(sx, sy, new Cell('>', MEMORY_ITEM, Color.BLACK));
                    }
                }
            }
        }

        for (Item item : items) {
            if (isVisibleCell(item.x(), item.y())) {
                grid.put((int) Math.round(item.x() - camX),
                        (int) Math.round(item.y() - camY),
                        new Cell(item.glyph(), item.color(), Color.BLACK));
            }
        }
        for (Monster monster : monsters) {
            if (isVisibleCell(monster.x(), monster.y())) {
                grid.put((int) Math.round(monster.x() - camX),
                        (int) Math.round(monster.y() - camY),
                        new Cell(monster.glyph(), monster.color(), Color.BLACK));
            }
        }

        // Player on the float-glyph layer. Between ticks, renderAlpha extends the
        // animation so a 280 Hz display still sees continuous sub-cell motion.
        double liveT = 1.0;
        if (smoothMove) {
            liveT = Math.min(1.0, moveT + alpha * step / MOVE_DURATION);
            liveT = MOVE_EASING.apply(liveT);
        }
        double renderX = prevPlayerX + (player.x() - prevPlayerX) * liveT;
        double renderY = prevPlayerY + (player.y() - prevPlayerY) * liveT;
        double sx = renderX - camX;
        double sy = renderY - camY;

        // Clear the cells the player glyph covers so the floor under it is hidden.
        int cx0 = (int) Math.floor(sx);
        int cx1 = (int) Math.floor(sx + 0.999);
        int cy0 = (int) Math.floor(sy);
        int cy1 = (int) Math.floor(sy + 0.999);
        for (int gx = cx0; gx <= cx1; gx++) {
            for (int gy = cy0; gy <= cy1; gy++) {
                grid.put(gx, gy, Cell.blank(Color.BLACK, Color.BLACK));
            }
        }
        grid.addFloatGlyph(sx, sy, new Cell('@', Color.WHITE, Color.BLACK));
    }

    @Override
    public void renderUi(Grid ui, double dt) {
        String status = String.format(" ROGUE  HP %d/%d  Floor %d  Monsters %d  smooth=%s(F4)  %s",
                player.hp(), player.maxHp(), floor, monsters.size(),
                smoothMove ? "on" : "off",
                log.isEmpty() ? "" : log.peekFirst());
        ui.drawText(0, ui.height() - 1, status, Color.GRAY, Color.BLACK);
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        switch (event.type) {
            case ESCAPE -> {
                ctx.quit();
                return true;
            }
            case F4 -> {
                smoothMove = !smoothMove;
                moveT = 1.0;
                if (!smoothMove) {
                    camera.centerOn(player.x(), player.y());
                }
                return true;
            }
            case F5 -> {
                saveToFile();
                return true;
            }
            case F9 -> {
                loadFromFile();
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    // ---- package-private accessors for tests ----

    Player player() {
        return player;
    }

    List<Monster> monsters() {
        return monsters;
    }

    int floor() {
        return floor;
    }
}
