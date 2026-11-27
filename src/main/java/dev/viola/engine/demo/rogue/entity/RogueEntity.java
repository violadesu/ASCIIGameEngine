package dev.viola.engine.demo.rogue.entity;

import dev.viola.engine.world.Entity;

/** Base class for everything that lives on the Rogue dungeon. */
public abstract class RogueEntity extends Entity {

    protected RogueEntity(int x, int y) {
        super(x, y);
    }
}
