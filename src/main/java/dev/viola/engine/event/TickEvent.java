package dev.viola.engine.event;

/**
 * Emitted once per simulation tick. {@code delta} is the tick length in
 * seconds and {@code tick} is a monotonically increasing counter. Subscribers
 * (entities, systems, UI) drive logic at the simulation rate, independent of
 * the render frame rate.
 */
public record TickEvent(double delta, long tick) implements Event {
}
