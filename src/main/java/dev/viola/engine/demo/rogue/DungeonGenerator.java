package dev.viola.engine.demo.rogue;

import dev.viola.engine.core.Color;
import dev.viola.engine.world.tile.TileMap;
import dev.viola.engine.world.tile.TileType;

import java.util.Random;

/** Random rooms connected by corridors — the classic Rogue layout. */
public final class DungeonGenerator {

    /** Wall glyph; the remembered (out of sight) version is drawn dim grey. */
    public static final TileType WALL =
            new TileType('#', new Color(170, 170, 190), Color.BLACK, true, true);
    /** Floor has a visible glyph so light lands on the room, not just the walls. */
    public static final TileType FLOOR =
            new TileType('.', new Color(80, 80, 95), Color.BLACK, false, false);
    public static final TileType STAIRS =
            new TileType('>', new Color(230, 200, 80), Color.BLACK, false, false);

    private DungeonGenerator() {
    }

    public static TileMap generate(int width, int height, long seed) {
        TileMap map = new TileMap(width, height, WALL);
        Random random = new Random(seed);

        int rooms = 8 + random.nextInt(5);
        int lastX = -1;
        int lastY = -1;

        for (int i = 0; i < rooms; i++) {
            int rw = 4 + random.nextInt(7);
            int rh = 3 + random.nextInt(5);
            int rx = 1 + random.nextInt(Math.max(1, width - rw - 2));
            int ry = 1 + random.nextInt(Math.max(1, height - rh - 2));

            for (int y = ry; y < ry + rh; y++) {
                for (int x = rx; x < rx + rw; x++) {
                    map.set(x, y, FLOOR);
                }
            }

            int cx = rx + rw / 2;
            int cy = ry + rh / 2;
            if (lastX >= 0) {
                carveCorridor(map, lastX, lastY, cx, cy);
            }
            lastX = cx;
            lastY = cy;
        }

        if (lastX >= 0) {
            map.set(lastX, lastY, STAIRS);
        }
        return map;
    }

    private static void carveCorridor(TileMap map, int x0, int y0, int x1, int y1) {
        int x = x0;
        int y = y0;
        while (x != x1) {
            map.set(x, y, FLOOR);
            x += Integer.compare(x1, x);
        }
        while (y != y1) {
            map.set(x, y, FLOOR);
            y += Integer.compare(y1, y);
        }
        map.set(x1, y1, FLOOR);
    }

    /** Finds a walkable spawn near the first room centre. */
    public static int[] findSpawn(TileMap map) {
        for (int y = 1; y < map.height() - 1; y++) {
            for (int x = 1; x < map.width() - 1; x++) {
                if (!map.isBlocking(x, y) && map.at(x, y) != STAIRS) {
                    return new int[]{x, y};
                }
            }
        }
        return new int[]{1, 1};
    }
}
