package dev.viola.engine.demo.ecs;

import dev.viola.engine.ecs.Component;

/** Mutable grid position. Mutable on purpose: movement systems write in place. */
public final class Position implements Component {

    public int x;
    public int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }
}
