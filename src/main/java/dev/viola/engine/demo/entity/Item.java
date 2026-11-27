package dev.viola.engine.demo.entity;

import dev.viola.engine.world.Entity;

import dev.viola.engine.core.Color;

/** A walk-through collectible. */
public final class Item extends Entity {

    private final int glyph;
    private final Color color;

    public Item(int glyph, Color color, int x, int y) {
        super(x, y);
        this.glyph = glyph;
        this.color = color;
    }

    @Override
    public int glyph() {
        return glyph;
    }

    @Override
    public Color color() {
        return color;
    }
}
