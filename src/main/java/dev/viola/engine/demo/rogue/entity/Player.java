package dev.viola.engine.demo.rogue.entity;

import dev.viola.engine.core.Color;

/** The player character. */
public final class Player extends RogueEntity {

    private int hp = 20;
    private final int maxHp = 20;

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

    public int hp() {
        return hp;
    }

    public int maxHp() {
        return maxHp;
    }

    public void damage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    /** Direct assignment for save/load; clamped to the valid range. */
    public void setHp(int hp) {
        this.hp = Math.max(0, Math.min(maxHp, hp));
    }

    public void heal(int amount) {
        hp = Math.min(maxHp, hp + amount);
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public void reset() {
        hp = maxHp;
    }
}
