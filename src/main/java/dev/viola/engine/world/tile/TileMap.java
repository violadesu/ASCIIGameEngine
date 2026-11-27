package dev.viola.engine.world.tile;
import dev.viola.engine.core.*;
import dev.viola.engine.core.grid.*;
import dev.viola.engine.core.camera.*;

import dev.viola.engine.core.Rect;

import java.util.ArrayList;
import java.util.List;

/**
 * A terrain grid. Cells hold shared {@link TileType} references.
 *
 * <p>Text format (used by {@link #fromText}):
 * <pre>
 * ; comment lines start with ';' (so '#' can be used as a wall glyph)
 * size 8 4
 * ########
 * #......#
 * #..~~~.#
 * ########
 * </pre>
 * The {@code size} line is optional. Characters map through a {@link TileSet};
 * unknown ones become its fallback.
 */
public final class TileMap {

    private final int width;
    private final int height;
    private final TileType[] tiles;
    private final TileType voidTile;

    public TileMap(int width, int height, TileType fill) {
        this.width = Math.max(1, width);
        this.height = Math.max(1, height);
        this.voidTile = fill;
        this.tiles = new TileType[this.width * this.height];
        java.util.Arrays.fill(tiles, fill);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    public Rect bounds() {
        return new Rect(0, 0, width, height);
    }

    public TileType at(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return voidTile;
        }
        return tiles[y * width + x];
    }

    public void set(int x, int y, TileType type) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }
        tiles[y * width + x] = type;
    }

    /** Out-of-bounds counts as blocking, so the world edge stops movement. */
    public boolean isBlocking(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return true;
        }
        return tiles[y * width + x].blocking();
    }

    public boolean isOpaque(int x, int y) {
        return at(x, y).opaque();
    }

    /** Serializes back to the text format, using the symbol table for glyphs. */
    public String toText(TileSet tileSet) {
        StringBuilder sb = new StringBuilder(width * height + height + 32);
        sb.append("; ascii-engine map\n");
        sb.append("size ").append(width).append(' ').append(height).append('\n');
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                sb.append(tileSet.symbolOf(tiles[y * width + x]));
            }
            sb.append('\n');
        }
        return sb.toString();
    }

    public static TileMap fromText(String text, TileSet tileSet) {
        return fromText(text, (symbol, x, y) -> tileSet.resolve(symbol));
    }

    public static TileMap fromText(String text, TileResolver resolver) {
        List<String> data = new ArrayList<>();
        int declaredWidth = -1;
        int declaredHeight = -1;

        for (String raw : text.lines().toList()) {
            String line = raw.stripTrailing();
            if (line.isEmpty() || line.startsWith(";")) {
                continue;
            }
            if (line.startsWith("size ")) {
                String[] parts = line.split("\\s+");
                if (parts.length >= 3) {
                    declaredWidth = Integer.parseInt(parts[1]);
                    declaredHeight = Integer.parseInt(parts[2]);
                }
                continue;
            }
            data.add(line);
        }

        int height = declaredHeight > 0 ? declaredHeight : data.size();
        int width = declaredWidth;
        if (width <= 0) {
            for (String line : data) {
                width = Math.max(width, line.length());
            }
        }
        width = Math.max(1, width);
        height = Math.max(1, height);

        TileType fill = resolver.resolve(' ', 0, 0);
        TileMap map = new TileMap(width, height, fill);
        for (int y = 0; y < Math.min(height, data.size()); y++) {
            String line = data.get(y);
            for (int x = 0; x < Math.min(width, line.length()); x++) {
                map.set(x, y, resolver.resolve(line.charAt(x), x, y));
            }
        }
        return map;
    }
}
