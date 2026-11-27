package dev.viola.engine.event;

/** Emitted when the terminal window changes size. */
public record ResizeEvent(int width, int height) implements Event {
}
