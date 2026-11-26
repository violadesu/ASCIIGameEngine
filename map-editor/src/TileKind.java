import java.awt.Color;

/** Terrain presets, matching the engine's tile symbols. */
public enum TileKind {
    FLOOR('.', "Floor", new Color(110, 110, 110)),
    ROAD('=', "Road", new Color(170, 150, 100)),
    GRASS('"', "Grass", new Color(80, 170, 80)),
    WALL('#', "Wall", new Color(200, 200, 200)),
    WATER('~', "Water", new Color(90, 140, 230));

    public final char symbol;
    public final String label;
    public final Color color;

    TileKind(char symbol, String label, Color color) {
        this.symbol = symbol;
        this.label = label;
        this.color = color;
    }

    public static TileKind bySymbol(char c) {
        for (TileKind kind : values()) {
            if (kind.symbol == c) {
                return kind;
            }
        }
        return FLOOR;
    }
}
