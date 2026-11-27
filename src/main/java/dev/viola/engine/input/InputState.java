package dev.viola.engine.input;

import dev.viola.engine.event.KeyType;

/**
 * Level-triggered input: which keys are held right now. Complements
 * {@code KeyEvent}, which is edge-triggered ("this key was just pressed").
 * Real-time games poll this; turn-based games usually ignore it.
 */
public interface InputState {

    boolean isDown(KeyType key);

    /** Held state of a printable key, e.g. {@code 'w'} or {@code '1'}. */
    boolean isCharDown(int codepoint);

    boolean ctrl();

    boolean shift();

    boolean alt();

    /** Neutral implementation for backends that cannot report key state. */
    InputState NONE = new InputState() {
        @Override
        public boolean isDown(KeyType key) {
            return false;
        }

        @Override
        public boolean isCharDown(int codepoint) {
            return false;
        }

        @Override
        public boolean ctrl() {
            return false;
        }

        @Override
        public boolean shift() {
            return false;
        }

        @Override
        public boolean alt() {
            return false;
        }
    };
}
