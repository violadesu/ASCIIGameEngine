package dev.viola.engine.backend.gdx;

/**
 * Pure layout math: turns a window size and zoom level into grid dimensions and
 * pixel offsets. No side effects, so it can be unit-tested.
 *
 * <p>The window is fixed. The game viewport takes the left area, the HUD is
 * anchored to the right edge, and the UI layer spans the whole window at a fixed
 * scale.
 */
public record Layout(int windowWidth, int windowHeight,
                     int gameCols, int gameRows,
                     int uiCols, int uiRows,
                     int gameScale, int uiScale,
                     int hudCols, int borderPx) {

    public static final int TILE_W = 8;
    public static final int TILE_H = 16;

    public static Layout compute(int windowWidth, int windowHeight, int zoom,
                                 int uiScale, int hudCols, int borderPx) {
        int w = Math.max(64, windowWidth);
        int h = Math.max(64, windowHeight);
        int border = Math.max(0, borderPx);

        int contentW = Math.max(64, w - border * 2);
        int contentH = Math.max(64, h - border * 2);

        int gameCols = Math.max(10,
                (contentW - hudCols * TILE_W * uiScale) / (TILE_W * zoom));
        int gameRows = Math.max(10, contentH / (TILE_H * zoom));
        int uiCols = Math.max(10, w / (TILE_W * uiScale));
        int uiRows = Math.max(10, h / (TILE_H * uiScale));

        return new Layout(w, h, gameCols, gameRows, uiCols, uiRows,
                zoom, uiScale, hudCols, border);
    }

    public int gamePixelWidth() {
        return gameCols * TILE_W * gameScale;
    }

    public int gamePixelHeight() {
        return gameRows * TILE_H * gameScale;
    }

    public int hudPixelWidth() {
        return hudCols * TILE_W * uiScale;
    }

    public int hudOffsetX() {
        return Math.max(borderPx, windowWidth - borderPx - hudPixelWidth());
    }

    /** UI columns available to the game area (everything left of the HUD). */
    public int gameAreaUiCols() {
        return Math.max(0, uiCols - hudCols);
    }
}
