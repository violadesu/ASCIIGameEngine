package dev.viola.event;

/** A human-readable game notification, e.g. for a HUD message log. */
public record NotifyEvent(String message) implements Event {
}
