package dev.viola.engine.ecs;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorldTest {

    private record Pos(int x, int y) implements Component {
    }

    private record Tag() implements Component {
    }

    @Test
    void createdEntitiesHaveUniqueIds() {
        World world = new World();
        int a = world.create();
        int b = world.create();
        assertNotEquals(a, b);
        assertTrue(world.isAlive(a));
        assertTrue(world.isAlive(b));
    }

    @Test
    void componentsRoundTrip() {
        World world = new World();
        int e = world.create();
        world.add(e, new Pos(3, 4));

        assertTrue(world.has(e, Pos.class));
        assertEquals(new Pos(3, 4), world.get(e, Pos.class));
        assertFalse(world.has(e, Tag.class));
        assertNull(world.get(e, Tag.class));
    }

    @Test
    void queryRequiresEveryComponent() {
        World world = new World();
        int both = world.create();
        world.add(both, new Pos(1, 1));
        world.add(both, new Tag());

        int onlyPos = world.create();
        world.add(onlyPos, new Pos(2, 2));

        assertArrayEquals(new int[]{both}, world.query(Pos.class, Tag.class));
        assertEquals(2, world.query(Pos.class).length);
    }

    @Test
    void destroyRemovesEntityAndComponents() {
        World world = new World();
        int e = world.create();
        world.add(e, new Pos(0, 0));

        world.destroy(e);

        assertFalse(world.isAlive(e));
        assertNull(world.get(e, Pos.class));
        assertEquals(0, world.query(Pos.class).length);
    }

    @Test
    void removeDropsOnlyThatComponent() {
        World world = new World();
        int e = world.create();
        world.add(e, new Pos(7, 8));
        world.add(e, new Tag());

        world.remove(e, Tag.class);

        assertFalse(world.has(e, Tag.class));
        assertTrue(world.has(e, Pos.class));
        assertNotNull(world.get(e, Pos.class));
    }
}
