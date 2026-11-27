package dev.viola.engine.demo;

import dev.viola.engine.core.Color;
import dev.viola.engine.world.tile.TileMap;
import dev.viola.engine.world.tile.TileSet;
import dev.viola.engine.world.tile.TileType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.file.Files;
import java.nio.file.Path;

/** Terrain definitions and the shared map loader for the demo scenes. */
public final class DemoTiles {

    private static final Logger log = LogManager.getLogger(DemoTiles.class);

    public static final TileType FLOOR =
            new TileType(' ', Color.DARK_GRAY, Color.BLACK, false, false);
    public static final TileType WALL =
            new TileType('#', Color.GRAY, Color.BLACK, true, true);
    public static final TileType WATER =
            new TileType('~', Color.BLUE, Color.BLACK, true, false);
    public static final TileType ROAD =
            new TileType('=', new Color(150, 130, 90), Color.BLACK, false, false);
    public static final TileType GRASS =
            new TileType('"', new Color(70, 160, 70), Color.BLACK, false, false);

    public static final TileSet SET = new TileSet(WALL)
            .register('.', FLOOR)
            .register('#', WALL)
            .register('~', WATER)
            .register('=', ROAD)
            .register('"', GRASS)
            // Space is what blank/out-of-bounds cells resolve through; without
            // this it falls back to the wall and paints '#' outside the map.
            .register(' ', FLOOR);

    private static final Path MAP_PATH = Path.of("map-editor", "test_map");

    private DemoTiles() {
    }

    /**
     * Loads {@code map-editor/test_map}. If it is missing or broken, falls back
     * to an empty floor map — never random terrain, so what you edited is what
     * you see.
     */
    public static TileMap loadDefaultMap() {
        if (Files.exists(MAP_PATH)) {
            try {
                TileMap map = TileMap.fromText(Files.readString(MAP_PATH), SET);
                log.info("Loaded map {} ({}x{})", MAP_PATH, map.width(), map.height());
                return map;
            } catch (Exception e) {
                log.error("Failed to load {}, using empty floor map", MAP_PATH, e);
            }
        } else {
            log.warn("No map at {}; using an empty floor map", MAP_PATH.toAbsolutePath());
        }
        return new TileMap(64, 40, FLOOR);
    }
}
