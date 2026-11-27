package dev.viola.engine.ecs;

/**
 * Marker for data attached to an entity. Component type identity is the exact
 * runtime class, so {@code get(id, Position.class)} only finds a {@code Position}.
 */
public interface Component {
}
