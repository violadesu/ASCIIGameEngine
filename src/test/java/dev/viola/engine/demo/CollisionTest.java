package dev.viola.engine.demo;
import dev.viola.engine.demo.rogue.*;
import dev.viola.engine.world.Entity;
import dev.viola.engine.demo.ecs.*;
import dev.viola.engine.demo.entity.*;

import dev.viola.engine.ecs.World;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

/** The Collidable tag decides whether an entity blocks movement. */
class CollisionTest {

    @Test
    void collidableEntityBlocksMovement() {
        World world = new World();
        MovementSystem movement = new MovementSystem();
        movement.setBounds(0, 0, 20, 20);

        int player = world.create();
        Position pos = world.add(player, new Position(5, 5));

        int wall = world.create();
        world.add(wall, new Position(6, 5));
        world.add(wall, new Collidable());

        world.add(player, new MoveIntent(1, 0));
        movement.update(world, 0.016);

        assertEquals(5, pos.x, "player must not enter a collidable cell");
        assertEquals(5, pos.y);
        assertNull(world.get(player, MoveIntent.class), "intent should be consumed");
    }

    @Test
    void nonCollidableEntityDoesNotBlock() {
        World world = new World();
        MovementSystem movement = new MovementSystem();
        movement.setBounds(0, 0, 20, 20);

        int player = world.create();
        Position pos = world.add(player, new Position(5, 5));

        int item = world.create();
        world.add(item, new Position(6, 5));
        // no Collidable: walk-through

        world.add(player, new MoveIntent(1, 0));
        movement.update(world, 0.016);

        assertEquals(6, pos.x, "walk-through entities must not block");
    }

    @Test
    void collidableBlocksApproachFromEverySide() {
        // Wall fixed at (6, 5); approach it from each of the four neighbouring cells.
        int[][] cases = {
                {5, 5, 1, 0},   // from the west, moving east
                {7, 5, -1, 0},  // from the east, moving west
                {6, 4, 0, 1},   // from the north, moving south
                {6, 6, 0, -1},  // from the south, moving north
        };
        for (int[] c : cases) {
            World world = new World();
            MovementSystem movement = new MovementSystem();
            movement.setBounds(0, 0, 20, 20);

            int player = world.create();
            Position pos = world.add(player, new Position(c[0], c[1]));

            int wall = world.create();
            world.add(wall, new Position(6, 5));
            world.add(wall, new Collidable());

            world.add(player, new MoveIntent(c[2], c[3]));
            movement.update(world, 0.016);

            String label = "approach from (" + c[0] + "," + c[1] + ") moving (" + c[2] + "," + c[3] + ")";
            assertEquals(c[0], pos.x, "x blocked: " + label);
            assertEquals(c[1], pos.y, "y blocked: " + label);
        }
    }
}
