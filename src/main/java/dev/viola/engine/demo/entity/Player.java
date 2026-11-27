package dev.viola.engine.demo.entity;

import dev.viola.engine.world.Entity;

import dev.viola.engine.core.Color;
import dev.viola.engine.world.tile.TileMap;

import java.util.List;

/** The player-controlled entity, blocked by terrain and other blocking entities. */
public final class Player extends Entity {

    public Player(int x, int y) {
        super(x, y);
    }

    @Override
    public int glyph() {
        return '@';
    }

    @Override
    public Color color() {
        return Color.WHITE;
    }

    /**
     * Attempts a one-cell move. Returns true only if the position actually
     * changed; blocked by terrain, other blocking entities, or the map edge.
     */
    public boolean tryMove(int dx, int dy, TileMap map, List<Entity> entities) {
        int nx = Math.max(0, Math.min(map.width() - 1, x + dx));
        int ny = Math.max(0, Math.min(map.height() - 1, y + dy));

        if (map.isBlocking(nx, ny)) {
            return false;
        }
        for (Entity entity : entities) {
            if (entity != this && entity.blocking() && entity.x() == nx && entity.y() == ny) {
                return false;
            }
        }

        boolean moved = nx != x || ny != y;
        x = nx;
        y = ny;
        return moved;
    }
}
