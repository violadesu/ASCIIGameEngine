package dev.viola.engine.backend.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.FitViewport;
import dev.viola.engine.core.grid.Grid;

/**
 * Composes the frame: game viewport at variable zoom, then the UI layer.
 *
 * <p>Both layers are cached in offscreen framebuffers and compared by content
 * hash. When a layer is unchanged, its cached texture is blitted instead of
 * re-emitting hundreds of glyph quads. Once the whole frame is unchanged the
 * renderer returns early, which keeps a 280 Hz display cheap on static frames.
 */
public final class GdxGridRenderer implements Disposable {

    private final Layout layout;
    private final SpriteBatch batch;
    private final Tileset tileset;
    private final Texture white;
    private final OrthographicCamera camera;
    private final FitViewport viewport;

    private final FrameBuffer gameBuffer;
    private final TextureRegion gameRegion;
    private int lastGameHash = Integer.MIN_VALUE;

    private final FrameBuffer uiBuffer;
    private final TextureRegion uiRegion;
    private int lastUiHash = Integer.MIN_VALUE;

    /** Set after one unchanged frame has been blitted to both buffers. */
    private boolean steadyFrame;

    public GdxGridRenderer(Layout layout) {
        this.layout = layout;
        this.batch = new SpriteBatch();
        this.tileset = new Tileset();

        Pixmap px = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        px.setColor(1f, 1f, 1f, 1f);
        px.fill();
        this.white = new Texture(px);
        this.white.setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        px.dispose();

        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(layout.windowWidth(), layout.windowHeight(), camera);
        this.viewport.apply();
        this.camera.position.set(layout.windowWidth() / 2f, layout.windowHeight() / 2f, 0f);
        this.camera.update();

        this.gameBuffer = new FrameBuffer(Pixmap.Format.RGBA8888,
                layout.windowWidth(), layout.windowHeight(), false);
        this.gameBuffer.getColorBufferTexture().setFilter(
                Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        this.gameRegion = new TextureRegion(gameBuffer.getColorBufferTexture());
        this.gameRegion.flip(false, true);

        this.uiBuffer = new FrameBuffer(Pixmap.Format.RGBA8888,
                layout.windowWidth(), layout.windowHeight(), false);
        this.uiBuffer.getColorBufferTexture().setFilter(
                Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        this.uiRegion = new TextureRegion(uiBuffer.getColorBufferTexture());
        this.uiRegion.flip(false, true);
    }

    public Layout layout() {
        return layout;
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void present(Grid game, Grid ui) {
        int gameHash = game.contentHash();
        int uiHash = ui == null ? 0 : ui.contentHash();
        boolean gameDirty = gameHash != lastGameHash;
        boolean uiDirty = ui != null && uiHash != lastUiHash;

        if (!gameDirty && !uiDirty) {
            if (steadyFrame) {
                // Both buffers already hold this exact frame; nothing to draw.
                return;
            }
            // First unchanged frame: blit once more so the back buffer matches,
            // then subsequent unchanged frames can skip entirely.
            steadyFrame = true;
        } else {
            steadyFrame = false;
            lastGameHash = gameHash;
            if (ui != null) {
                lastUiHash = uiHash;
            }
        }

        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(camera.combined);

        if (gameDirty) {
            gameBuffer.begin();
            Gdx.gl.glClearColor(0f, 0f, 0f, 0f);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            batch.begin();
            drawFrame();
            int gw = Layout.TILE_W * layout.gameScale();
            int gh = Layout.TILE_H * layout.gameScale();
            GridPainter.paint(batch, white, tileset, game,
                    layout.borderPx(), layout.windowHeight() - layout.borderPx(), gw, gh, true);
            batch.end();
            gameBuffer.end();
        }

        batch.begin();
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(gameRegion, 0, 0, layout.windowWidth(), layout.windowHeight());
        batch.end();

        if (ui == null) {
            return;
        }

        if (uiDirty) {
            uiBuffer.begin();
            Gdx.gl.glClearColor(0f, 0f, 0f, 0f);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            int uw = Layout.TILE_W * layout.uiScale();
            int uh = Layout.TILE_H * layout.uiScale();
            GridPainter.paint(batch, white, tileset, ui, 0, layout.windowHeight(), uw, uh, false);
            batch.end();
            uiBuffer.end();
        }

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        batch.setColor(1f, 1f, 1f, 1f);
        batch.draw(uiRegion, 0, 0, layout.windowWidth(), layout.windowHeight());
        batch.end();
    }

    private void drawFrame() {
        int b = layout.borderPx();
        if (b == 0) {
            return;
        }
        int gw = layout.gamePixelWidth();
        int gh = layout.gamePixelHeight();
        int top = layout.windowHeight() - b;
        batch.setColor(140 / 255f, 140 / 255f, 140 / 255f, 1f);
        batch.draw(white, 0, 0, b + gw, b);
        batch.draw(white, 0, top, b + gw, b);
        batch.draw(white, 0, 0, b, b + gh);
        batch.draw(white, b + gw, 0, b, b + gh);
        batch.setColor(1f, 1f, 1f, 1f);
    }

    @Override
    public void dispose() {
        batch.dispose();
        tileset.dispose();
        white.dispose();
        gameBuffer.dispose();
        uiBuffer.dispose();
    }
}
