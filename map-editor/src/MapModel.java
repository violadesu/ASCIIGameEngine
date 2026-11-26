import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Map data plus the text format shared with the engine:
 * <pre>
 * ; ascii-engine map
 * size 8 4
 * ########
 * #......#
 * #..~~~.#
 * ########
 * </pre>
 */
public final class MapModel {

    private int width;
    private int height;
    private TileKind[][] tiles;

    public MapModel(int width, int height) {
        resize(width, height);
    }

    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** Resizes, preserving existing cells where they still fit. */
    public void resize(int width, int height) {
        int w = Math.max(1, width);
        int h = Math.max(1, height);
        TileKind[][] next = new TileKind[h][w];
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                next[y][x] = tiles != null && y < tiles.length && x < tiles[y].length
                        ? tiles[y][x] : TileKind.FLOOR;
            }
        }
        this.width = w;
        this.height = h;
        this.tiles = next;
    }

    public TileKind get(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return TileKind.FLOOR;
        }
        return tiles[y][x];
    }

    public void set(int x, int y, TileKind kind) {
        if (x < 0 || y < 0 || x >= width || y >= height) {
            return;
        }
        tiles[y][x] = kind;
    }

    public void save(Path path) throws IOException {
        StringBuilder sb = new StringBuilder(width * height + height + 32);
        sb.append("; ascii-engine map\n");
        sb.append("size ").append(width).append(' ').append(height).append('\n');
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                sb.append(tiles[y][x].symbol);
            }
            sb.append('\n');
        }
        Files.writeString(path, sb.toString());
    }

    public static MapModel load(Path path) throws IOException {
        int declaredWidth = -1;
        int declaredHeight = -1;
        List<String> data = new ArrayList<>();

        for (String raw : Files.readAllLines(path)) {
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

        MapModel model = new MapModel(Math.max(1, width), Math.max(1, height));
        for (int y = 0; y < Math.min(model.height(), data.size()); y++) {
            String line = data.get(y);
            for (int x = 0; x < Math.min(model.width(), line.length()); x++) {
                model.set(x, y, TileKind.bySymbol(line.charAt(x)));
            }
        }
        return model;
    }
}
