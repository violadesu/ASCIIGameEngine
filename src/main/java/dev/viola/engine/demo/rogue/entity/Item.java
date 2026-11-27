package dev.viola.engine.demo.rogue.entity;

import dev.viola.engine.core.Color;

/** A walk-through pickup: gold or a healing potion. */
public final class Item extends RogueEntity {

    public enum Kind { GOLD, POTION }

    private final Kind kind;

    public Item(Kind kind, int x, int y) {
        super(x, y);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    @Override
    public int glyph() {
        return kind == Kind.GOLD ? '$' : '!';
    }

    @Override
    public Color color() {
        return Color.YELLOW;
    }
}
