package dev.viola.engine.demo.ecs;

import dev.viola.engine.core.Color;
import dev.viola.engine.ecs.Component;

/** Visual representation of an entity. */
public record Glyph(int codepoint, Color fg) implements Component {

    public static Glyph of(char c, Color fg) {
        return new Glyph(c, fg);
    }
}
