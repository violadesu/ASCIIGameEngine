package dev.viola.engine.backend.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;

/** CP437 glyph atlas: loading, codepoint→index mapping, region cache. */
final class Tileset implements Disposable {

    private static final Logger log = LogManager.getLogger(Tileset.class);
    private static final String PATH = "fonts/cp437-8x16.png";
    private static final int COLS = 16;
    static final int TILE_W = 8;
    static final int TILE_H = 16;

    private final Texture texture;
    private final Map<Integer, TextureRegion> regions = new HashMap<>();

    Tileset() {
        Texture loaded;
        try {
            FileHandle handle = Gdx.files.internal(PATH);
            if (!handle.exists()) {
                handle = Gdx.files.classpath(PATH);
            }
            loaded = new Texture(handle);
            loaded.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            log.info("Loaded CP437 tileset {} ({}x{})", PATH, loaded.getWidth(), loaded.getHeight());
        } catch (Exception e) {
            // Missing or corrupt atlas must not prevent the game from starting.
            log.error("Failed to load tileset {}; using a placeholder atlas", PATH, e);
            com.badlogic.gdx.graphics.Pixmap placeholder =
                    new com.badlogic.gdx.graphics.Pixmap(128, 256,
                            com.badlogic.gdx.graphics.Pixmap.Format.RGBA8888);
            placeholder.setColor(0.8f, 0.8f, 0.8f, 1f);
            placeholder.fill();
            loaded = new Texture(placeholder);
            loaded.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
            placeholder.dispose();
        }
        texture = loaded;
    }

    TextureRegion regionFor(int codepoint) {
        return regions.computeIfAbsent(codepoint, cp -> {
            int index = indexOf(cp);
            return new TextureRegion(texture,
                    (index % COLS) * TILE_W, (index / COLS) * TILE_H, TILE_W, TILE_H);
        });
    }

    /** Maps a Unicode codepoint to its CP437 index in the atlas. */
    static int indexOf(int cp) {
        if (cp >= 32 && cp <= 126) {
            return cp;
        }
        return switch (cp) {
            case 0x00A0 -> 255;
            case 0x00A1 -> 173;
            case 0x00A2 -> 155;
            case 0x00A3 -> 156;
            case 0x00A5 -> 157;
            case 0x00A9 -> 184;
            case 0x00B0 -> 248;
            case 0x00B1 -> 241;
            case 0x00B7 -> 250;
            case 0x00D7 -> 158;
            case 0x00F7 -> 246;
            case 0x2500 -> 196;
            case 0x2502 -> 179;
            case 0x250C -> 218;
            case 0x2510 -> 191;
            case 0x2514 -> 192;
            case 0x2518 -> 217;
            case 0x251C -> 195;
            case 0x2524 -> 180;
            case 0x252C -> 194;
            case 0x2534 -> 193;
            case 0x253C -> 197;
            case 0x2550 -> 205;
            case 0x2551 -> 186;
            case 0x2554 -> 201;
            case 0x2557 -> 187;
            case 0x255A -> 200;
            case 0x255D -> 188;
            case 0x2560 -> 204;
            case 0x2563 -> 185;
            case 0x2566 -> 203;
            case 0x2569 -> 202;
            case 0x256C -> 206;
            case 0x256D -> 218;
            case 0x256E -> 191;
            case 0x256F -> 217;
            case 0x2570 -> 192;
            case 0x2580 -> 223;
            case 0x2584 -> 220;
            case 0x2588 -> 219;
            case 0x258C -> 221;
            case 0x2590 -> 222;
            case 0x2591 -> 176;
            case 0x2592 -> 177;
            case 0x2593 -> 178;
            case 0x25B2 -> 30;
            case 0x25BC -> 31;
            default -> '?';
        };
    }

    @Override
    public void dispose() {
        texture.dispose();
    }
}
