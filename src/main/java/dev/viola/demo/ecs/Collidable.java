package dev.viola.demo.ecs;

import dev.viola.ecs.Component;

/**
 * Marker component: an entity carrying {@code Collidable} blocks movement into
 * its cell. Entities without it can be walked through (items, decorations).
 */
public record Collidable() implements Component {
}
