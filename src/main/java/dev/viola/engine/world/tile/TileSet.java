package dev.viola.engine.world.tile;
import dev.viola.engine.core.*;
import dev.viola.engine.core.grid.*;
import dev.viola.engine.core.camera.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps characters used in text map files to {@link TileType}s. Unknown
 * characters resolve to a fallback tile so a typo never breaks loading.
 */
public final class TileSet {

    private final Map<Character, TileType> bySymbol = new HashMap<>();
    private final TileType fallback;

    public TileSet(TileType fallback) {
        this.fallback = fallback;
    }

    public TileSet register(char symbol, TileType type) {
        bySymbol.put(symbol, type);
        return this;
    }

    public TileType resolve(char symbol) {
        return bySymbol.getOrDefault(symbol, fallback);
    }

    public TileType fallback() {
        return fallback;
    }

    /** The symbol registered for a type, or {@code '?'} if it was never registered. */
    public char symbolOf(TileType type) {
        for (Map.Entry<Character, TileType> entry : bySymbol.entrySet()) {
            if (entry.getValue().equals(type)) {
                return entry.getKey();
            }
        }
        return '?';
    }
}
