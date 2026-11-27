package dev.viola.engine.backend.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import dev.viola.engine.game.Game;
import dev.viola.engine.input.InputState;

import java.util.HashSet;
import java.util.Set;

/**
 * Translates libGDX input into engine key events and also exposes level-triggered
 * key state. The held-key set is maintained from our own keyDown/keyUp
 * callbacks, so it stays consistent with the events the game already receives
 * (and does not depend on window focus quirks of {@code isKeyPressed}).
 */
public final class GdxInput extends InputAdapter implements InputState {

    private final Game game;
    private final java.util.function.IntConsumer onZoom;
    private final Runnable onToggleFullscreen;
    private final Set<Integer> pressed = new HashSet<>();

    public GdxInput(Game game, java.util.function.IntConsumer onZoom, Runnable onToggleFullscreen) {
        this.game = game;
        this.onZoom = onZoom;
        this.onToggleFullscreen = onToggleFullscreen;
    }

    @Override
    public boolean keyDown(int keycode) {
        pressed.add(keycode);

        // Window mode changes are deferred to the render loop by the backend;
        // calling GLFW directly from an input callback crashes on Windows.
        if (keycode == Input.Keys.F11) {
            onToggleFullscreen.run();
            return true;
        }
        if (keycode == Input.Keys.EQUALS || keycode == Input.Keys.PLUS
                || keycode == Input.Keys.NUMPAD_ADD) {
            onZoom.accept(1);
            return true;
        }
        if (keycode == Input.Keys.MINUS || keycode == Input.Keys.NUMPAD_SUBTRACT) {
            onZoom.accept(-1);
            return true;
        }

        KeyEvent special = mapSpecial(keycode);
        if (special != null) {
            game.keyDown(special);
            return true;
        }
        if (ctrl() || alt()) {
            int ch = charFor(keycode);
            if (ch != 0) {
                game.keyDown(KeyEvent.ch(ch, ctrl(), alt(), shift()));
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        pressed.remove(keycode);
        return false;
    }

    @Override
    public boolean keyTyped(char c) {
        if (c >= 32 && c != 127) {
            game.keyDown(KeyEvent.ch(c, false, false, false));
            return true;
        }
        return false;
    }

    // ---- InputState ----

    @Override
    public boolean isDown(KeyType key) {
        int code = codeFor(key);
        if (code < 0) {
            return false;
        }
        // Own set first; libGDX's polled state as a belt-and-braces fallback.
        return pressed.contains(code) || Gdx.input.isKeyPressed(code);
    }

    @Override
    public boolean isCharDown(int codepoint) {
        int code = charCodeFor(codepoint);
        if (code < 0) {
            return false;
        }
        return pressed.contains(code) || Gdx.input.isKeyPressed(code);
    }

    private static int charCodeFor(int codepoint) {
        if (codepoint >= 'a' && codepoint <= 'z') {
            return Input.Keys.A + (codepoint - 'a');
        }
        if (codepoint >= 'A' && codepoint <= 'Z') {
            return Input.Keys.A + (codepoint - 'A');
        }
        if (codepoint >= '0' && codepoint <= '9') {
            return Input.Keys.NUM_0 + (codepoint - '0');
        }
        if (codepoint == ' ') {
            return Input.Keys.SPACE;
        }
        return -1;
    }

    @Override
    public boolean ctrl() {
        return pressed.contains(Input.Keys.CONTROL_LEFT)
                || pressed.contains(Input.Keys.CONTROL_RIGHT);
    }

    @Override
    public boolean shift() {
        return pressed.contains(Input.Keys.SHIFT_LEFT)
                || pressed.contains(Input.Keys.SHIFT_RIGHT);
    }

    @Override
    public boolean alt() {
        return pressed.contains(Input.Keys.ALT_LEFT)
                || pressed.contains(Input.Keys.ALT_RIGHT);
    }

    private KeyEvent mapSpecial(int code) {
        KeyType type = switch (code) {
            case Input.Keys.UP -> KeyType.UP;
            case Input.Keys.DOWN -> KeyType.DOWN;
            case Input.Keys.LEFT -> KeyType.LEFT;
            case Input.Keys.RIGHT -> KeyType.RIGHT;
            case Input.Keys.ENTER -> KeyType.ENTER;
            case Input.Keys.ESCAPE -> KeyType.ESCAPE;
            case Input.Keys.TAB -> KeyType.TAB;
            case Input.Keys.BACKSPACE -> KeyType.BACKSPACE;
            case Input.Keys.FORWARD_DEL -> KeyType.DELETE;
            case Input.Keys.INSERT -> KeyType.INSERT;
            case Input.Keys.HOME -> KeyType.HOME;
            case Input.Keys.END -> KeyType.END;
            case Input.Keys.PAGE_UP -> KeyType.PAGE_UP;
            case Input.Keys.PAGE_DOWN -> KeyType.PAGE_DOWN;
            case Input.Keys.F1 -> KeyType.F1;
            case Input.Keys.F2 -> KeyType.F2;
            case Input.Keys.F3 -> KeyType.F3;
            case Input.Keys.F4 -> KeyType.F4;
            case Input.Keys.F5 -> KeyType.F5;
            case Input.Keys.F6 -> KeyType.F6;
            case Input.Keys.F7 -> KeyType.F7;
            case Input.Keys.F8 -> KeyType.F8;
            case Input.Keys.F9 -> KeyType.F9;
            case Input.Keys.F10 -> KeyType.F10;
            case Input.Keys.F12 -> KeyType.F12;
            default -> null;
        };
        return type == null ? null : KeyEvent.of(type, ctrl(), alt(), shift());
    }

    private static int charFor(int code) {
        if (code >= Input.Keys.A && code <= Input.Keys.Z) {
            return 'a' + (code - Input.Keys.A);
        }
        if (code >= Input.Keys.NUM_0 && code <= Input.Keys.NUM_9) {
            return '0' + (code - Input.Keys.NUM_0);
        }
        if (code == Input.Keys.SPACE) {
            return ' ';
        }
        return 0;
    }

    private static int codeFor(KeyType key) {
        return switch (key) {
            case UP -> Input.Keys.UP;
            case DOWN -> Input.Keys.DOWN;
            case LEFT -> Input.Keys.LEFT;
            case RIGHT -> Input.Keys.RIGHT;
            case ENTER -> Input.Keys.ENTER;
            case ESCAPE -> Input.Keys.ESCAPE;
            case TAB -> Input.Keys.TAB;
            case BACKSPACE -> Input.Keys.BACKSPACE;
            case DELETE -> Input.Keys.FORWARD_DEL;
            case INSERT -> Input.Keys.INSERT;
            case HOME -> Input.Keys.HOME;
            case END -> Input.Keys.END;
            case PAGE_UP -> Input.Keys.PAGE_UP;
            case PAGE_DOWN -> Input.Keys.PAGE_DOWN;
            case F1 -> Input.Keys.F1;
            case F2 -> Input.Keys.F2;
            case F3 -> Input.Keys.F3;
            case F4 -> Input.Keys.F4;
            case F5 -> Input.Keys.F5;
            case F6 -> Input.Keys.F6;
            case F7 -> Input.Keys.F7;
            case F8 -> Input.Keys.F8;
            case F9 -> Input.Keys.F9;
            case F10 -> Input.Keys.F10;
            case F11 -> Input.Keys.F11;
            case F12 -> Input.Keys.F12;
            default -> -1;
        };
    }
}
