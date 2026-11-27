package dev.viola.engine.world;
import dev.viola.engine.world.tile.*;

import java.util.function.IntPredicate;

/**
 * Field of view by recursive shadowcasting over eight octants.
 *
 * <p>Unlike ray casting, this does not scan discrete angles: each octant is
 * processed row by row with slope intervals, so light never slips through a
 * diagonal gap between two walls. Walls themselves are visible; everything
 * behind them is not.
 *
 * <p>{@link #computeLight} additionally returns a per-cell intensity that falls
 * off with distance. {@code falloff} in 0..1 controls how fast: 0 means flat
 * lighting, 1 fades linearly to zero at the edge of the radius.
 */
public final class Fov {

    /** Octant transforms: (dx, dy) → (X, Y) offsets from the origin. */
    private static final int[][] OCTANTS = {
            {1, 0, 0, 1}, {0, 1, 1, 0}, {0, -1, 1, 0}, {-1, 0, 0, 1},
            {-1, 0, 0, -1}, {0, -1, -1, 0}, {0, 1, -1, 0}, {1, 0, 0, -1}
    };

    private Fov() {
    }

    public static boolean[] compute(TileMap map, int ox, int oy, int radius) {
        int width = map.width();
        return compute(width, map.height(),
                index -> map.at(index % width, index / width).opaque(), ox, oy, radius);
    }

    public static boolean[] compute(int width, int height, IntPredicate opaque,
                                    int ox, int oy, int radius) {
        float[] light = computeLight(width, height, opaque, ox, oy, radius, 0.0);
        boolean[] visible = new boolean[light.length];
        for (int i = 0; i < light.length; i++) {
            visible[i] = light[i] > 0f;
        }
        return visible;
    }

    public static float[] computeLight(int width, int height, IntPredicate opaque,
                                       int ox, int oy, int radius, double falloff) {
        float[] light = new float[width * height];
        if (ox < 0 || oy < 0 || ox >= width || oy >= height) {
            return light;
        }

        boolean[] seen = new boolean[width * height];
        seen[oy * width + ox] = true;
        for (int oct = 0; oct < 8; oct++) {
            cast(1, 1.0, 0.0, radius, oct, ox, oy, width, height, opaque, seen);
        }

        double fade = Math.max(0, Math.min(1, falloff));
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int index = y * width + x;
                if (!seen[index]) {
                    continue;
                }
                double dx = x - ox;
                double dy = y - oy;
                double distance = Math.sqrt(dx * dx + dy * dy) / Math.max(1, radius);
                light[index] = (float) Math.max(0.0, 1.0 - fade * Math.min(1.0, distance));
            }
        }
        return light;
    }

    private static void cast(int row, double start, double end, int radius, int oct,
                             int ox, int oy, int width, int height,
                             IntPredicate opaque, boolean[] seen) {
        if (start < end) {
            return;
        }
        double newStart = 0.0;
        for (int i = row; i <= radius; i++) {
            int dx = -i - 1;
            int dy = -i;
            boolean blocked = false;

            while (dx <= 0) {
                dx += 1;
                int x = ox + dx * OCTANTS[oct][0] + dy * OCTANTS[oct][1];
                int y = oy + dx * OCTANTS[oct][2] + dy * OCTANTS[oct][3];

                double leftSlope = (dx - 0.5) / (dy + 0.5);
                double rightSlope = (dx + 0.5) / (dy - 0.5);

                if (start < rightSlope) {
                    continue;
                }
                if (end > leftSlope) {
                    break;
                }

                boolean inBounds = x >= 0 && y >= 0 && x < width && y < height;
                if (inBounds && dx * dx + dy * dy <= radius * radius) {
                    seen[y * width + x] = true;
                }
                boolean solid = !inBounds || opaque.test(y * width + x);

                if (blocked) {
                    if (solid) {
                        newStart = rightSlope;
                        continue;
                    }
                    blocked = false;
                    start = newStart;
                } else if (solid && i < radius) {
                    blocked = true;
                    cast(i + 1, start, leftSlope, radius, oct, ox, oy, width, height, opaque, seen);
                    newStart = rightSlope;
                }
            }
            if (blocked) {
                break;
            }
        }
    }
}
