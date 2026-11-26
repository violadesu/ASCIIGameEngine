package dev.viola.world.tile;
import dev.viola.core.*;
import dev.viola.core.grid.*;
import dev.viola.core.camera.*;

import dev.viola.core.Color;

/**
 * One terrain kind. Instances are shared by every map cell of that kind, so a
 * map stores references rather than per-cell copies.
 *
 * @param blocking blocks movement
 * @param opaque   blocks line of sight (reserved for FOV)
 */
public record TileType(int glyph, Color fg, Color bg, boolean blocking, boolean opaque) {
}
