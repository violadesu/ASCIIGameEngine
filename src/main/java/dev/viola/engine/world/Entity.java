package dev.viola.engine.world;

import dev.viola.engine.core.Color;
import dev.viola.engine.event.EventBus;
import dev.viola.engine.event.TickEvent;

/**
 * Base class for anything placed on a grid world. Intentionally small: a
 * position, appearance, and a few overridable behaviours. Game-specific entity
 * hierarchies extend this.
 */
public abstract class Entity {

    protected int x;
    protected int y;

    protected Entity(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int x() {
        return x;
    }

    public int y() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public void moveBy(int dx, int dy) {
        this.x += dx;
        this.y += dy;
    }

    /** Unicode codepoint used to draw this entity. */
    public abstract int glyph();

    public abstract Color color();

    /** Whether other entities are blocked from entering this cell. */
    public boolean blocking() {
        return false;
    }

    /** Display name, defaulting to the class name. Override for nicer text. */
    public String name() {
        return getClass().getSimpleName();
    }

    /** Per-turn / per-frame hook; no-op by default. */
    public void update(double dt) {
    }

    /**
     * Called for every {@link TickEvent} this entity is subscribed to; see
     * {@link #attachTicks(EventBus)}. Game time follows the ticker's rate, not
     * the render frame rate. No-op by default.
     */
    public void onTick(TickEvent e) {
    }

    /** Subscribes {@link #onTick(TickEvent)} to the bus; close the handle to detach. */
    public final EventBus.Subscription attachTicks(EventBus bus) {
        return bus.on(TickEvent.class, this::onTick);
    }
}
