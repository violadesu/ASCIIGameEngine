package dev.viola.engine.demo.entity;

import dev.viola.engine.world.Entity;

import dev.viola.engine.core.Color;

/** A static blocking tile. */
public final class Wall extends Entity {

    public Wall(int x, int y) {
        super(x, y);
    }

    @Override
    public int glyph() {
        return '#';
    }

    @Override
    public Color color() {
        return Color.DARK_GRAY;
    }

    @Override
    public boolean blocking() {
        return true;
    }
}
