package dev.viola.engine.world.tile;
import dev.viola.engine.core.*;
import dev.viola.engine.core.grid.*;
import dev.viola.engine.core.camera.*;

/**
 * Chooses a tile for a map character at a position.
 *
 * <p>Extension point: the default implementation is
 * {@code (symbol, x, y) -> tileSet.resolve(symbol)}. A future implementation can
 * pick among variants (two wall types drawn with the same character) using the
 * position or surrounding tiles.
 */
@FunctionalInterface
public interface TileResolver {

    TileType resolve(char symbol, int x, int y);
}
