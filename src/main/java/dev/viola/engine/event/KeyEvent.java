package dev.viola.engine.event;

/**
 * A single key press. For {@link KeyType#CHAR} the {@link #codepoint} carries
 * the typed character; modifier flags are set for control/alt combinations.
 */
public final class KeyEvent implements Event {

    public final KeyType type;
    public final int codepoint;
    public final boolean ctrl;
    public final boolean alt;
    public final boolean shift;

    private KeyEvent(KeyType type, int codepoint, boolean ctrl, boolean alt, boolean shift) {
        this.type = type;
        this.codepoint = codepoint;
        this.ctrl = ctrl;
        this.alt = alt;
        this.shift = shift;
    }

    public static KeyEvent of(KeyType type) {
        return new KeyEvent(type, 0, false, false, false);
    }

    public static KeyEvent of(KeyType type, boolean ctrl, boolean alt, boolean shift) {
        return new KeyEvent(type, 0, ctrl, alt, shift);
    }

    public static KeyEvent ch(int codepoint, boolean ctrl, boolean alt, boolean shift) {
        return new KeyEvent(KeyType.CHAR, codepoint, ctrl, alt, shift);
    }

    public boolean is(KeyType t) {
        return type == t;
    }

    public boolean isChar(int cp) {
        return type == KeyType.CHAR && codepoint == cp;
    }

    public boolean isChar(int cp, boolean withCtrl) {
        return isChar(cp) && ctrl == withCtrl;
    }

    @Override
    public String toString() {
        if (type == KeyType.CHAR) {
            StringBuilder sb = new StringBuilder();
            if (ctrl) sb.append("Ctrl+");
            if (alt) sb.append("Alt+");
            if (shift) sb.append("Shift+");
            sb.appendCodePoint(codepoint);
            return sb.toString();
        }
        return type.name();
    }
}
