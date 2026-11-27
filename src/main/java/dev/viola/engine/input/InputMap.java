package dev.viola.engine.input;

import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Binds key presses to named actions so scenes never hard-code {@link KeyType}.
 * Bindings are checked in insertion order; the first match wins.
 */
public final class InputMap {

    private final Map<String, List<KeyType>> keyBindings = new LinkedHashMap<>();
    private final Map<String, List<Integer>> charBindings = new LinkedHashMap<>();

    public InputMap bind(String action, KeyType type) {
        keyBindings.computeIfAbsent(action, k -> new ArrayList<>()).add(type);
        return this;
    }

    public InputMap bindChar(String action, int codepoint) {
        charBindings.computeIfAbsent(action, k -> new ArrayList<>()).add(codepoint);
        return this;
    }

    /** Returns the action bound to this event, or {@code null}. */
    public String actionFor(KeyEvent event) {
        if (event.type == KeyType.CHAR) {
            for (Map.Entry<String, List<Integer>> entry : charBindings.entrySet()) {
                if (entry.getValue().contains(event.codepoint)) {
                    return entry.getKey();
                }
            }
            return null;
        }
        for (Map.Entry<String, List<KeyType>> entry : keyBindings.entrySet()) {
            if (entry.getValue().contains(event.type)) {
                return entry.getKey();
            }
        }
        return null;
    }
}
