package dev.viola.engine.demo.rogue.entity;

import dev.viola.engine.core.Color;
import dev.viola.engine.event.TickEvent;

/** A hostile creature that blocks movement and chases the player. */
public final class Monster extends RogueEntity {

    private final int glyph;
    private final String name;
    private final double actionInterval;
    private int hp;
    private double actionTimer;

    public Monster(char glyph, String name, int hp, int x, int y) {
        this(glyph, name, hp, x, y, 0.5);
    }

    public Monster(char glyph, String name, int hp, int x, int y, double actionInterval) {
        super(x, y);
        this.glyph = glyph;
        this.name = name;
        this.hp = hp;
        this.actionInterval = Math.max(0.05, actionInterval);
        // Stagger the first action a little so a fresh floor does not move as one block.
        this.actionTimer = this.actionInterval * 0.4;
    }

    @Override
    public void onTick(TickEvent e) {
        actionTimer += e.delta();
    }

    /** True once enough simulated time passed for this monster to act. */
    public boolean readyToAct() {
        return actionTimer >= actionInterval;
    }

    /** Resets the action timer after the AI has taken its step. */
    public void acted() {
        actionTimer = 0;
    }

    @Override
    public int glyph() {
        return glyph;
    }

    @Override
    public Color color() {
        return Color.RED;
    }

    @Override
    public boolean blocking() {
        return true;
    }

    public String name() {
        return name;
    }

    public int hp() {
        return hp;
    }

    /** @return true if this hit killed the monster */
    public boolean damage(int amount) {
        hp -= amount;
        return hp <= 0;
    }
}
