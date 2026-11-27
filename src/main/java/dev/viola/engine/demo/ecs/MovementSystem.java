package dev.viola.engine.demo.ecs;

import dev.viola.engine.ecs.EcsSystem;
import dev.viola.engine.ecs.World;

/**
 * Applies queued {@link MoveIntent}s. A move is rejected when the target cell is
 * occupied by another entity carrying {@link Collidable}; entities without it
 * are walk-through.
 */
public final class MovementSystem implements EcsSystem {

    private int minX = 1;
    private int minY = 1;
    private int maxX = 78;
    private int maxY = 22;

    public void setBounds(int minX, int minY, int maxX, int maxY) {
        this.minX = minX;
        this.minY = minY;
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
    }

    @Override
    public void update(World world, double dt) {
        for (int id : world.query(Position.class, MoveIntent.class)) {
            Position pos = world.get(id, Position.class);
            MoveIntent intent = world.get(id, MoveIntent.class);

            int nx = clamp(pos.x + intent.dx(), minX, maxX);
            int ny = clamp(pos.y + intent.dy(), minY, maxY);

            if (!isBlocked(world, id, nx, ny)) {
                pos.x = nx;
                pos.y = ny;
            }
            world.remove(id, MoveIntent.class);
        }
    }

    private static boolean isBlocked(World world, int mover, int x, int y) {
        for (int id : world.query(Position.class, Collidable.class)) {
            if (id == mover) {
                continue;
            }
            Position occupied = world.get(id, Position.class);
            if (occupied.x == x && occupied.y == y) {
                return true;
            }
        }
        return false;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
