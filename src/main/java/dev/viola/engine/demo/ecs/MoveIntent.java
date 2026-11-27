package dev.viola.engine.demo.ecs;

import dev.viola.engine.ecs.Component;

/**
 * One-shot movement request dropped onto an entity by input handling. The
 * movement system consumes and removes it, which keeps input and simulation
 * decoupled: input writes intent, systems decide what happens.
 */
public record MoveIntent(int dx, int dy) implements Component {
}
