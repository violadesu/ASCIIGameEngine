package dev.viola.engine.core.camera;
import dev.viola.engine.core.*;

/**
 * A rectangular window into a larger world. Converts between world and screen
 * coordinates and can follow a target while clamping to the world bounds.
 *
 * <p>If the world is smaller than the viewport, the view is centered on the
 * world (which may mean a negative origin) so small maps sit in the middle of
 * the screen instead of hugging a corner.
 *
 * <p>Camera is pure geometry: it never draws. A scene maps world cells through
 * {@link #screenX}/{@link #screenY} and skips anything outside
 * {@link #visibleWorldRect()}.
 */
public final class Camera {

    private double viewXf;
    private double viewYf;
    private int viewX;
    private int viewY;
    private int viewWidth;
    private int viewHeight;

    private double glideStartX;
    private double glideStartY;
    private double glideTargetX;
    private double glideTargetY;
    private double glideT = 1.0;
    private double glideDuration = 0.15;
    private Interpolation glideEasing = Interpolation.EASE_IN_OUT;
    private int worldWidth;
    private int worldHeight;

    public Camera(int viewWidth, int viewHeight) {
        this(viewWidth, viewHeight, viewWidth, viewHeight);
    }

    public Camera(int viewWidth, int viewHeight, int worldWidth, int worldHeight) {
        this.viewWidth = Math.max(1, viewWidth);
        this.viewHeight = Math.max(1, viewHeight);
        this.worldWidth = Math.max(1, worldWidth);
        this.worldHeight = Math.max(1, worldHeight);
        clampFloatView();
    }

    public void setViewport(int width, int height) {
        this.viewWidth = Math.max(1, width);
        this.viewHeight = Math.max(1, height);
        clampFloatView();
    }

    public void setWorldSize(int width, int height) {
        this.worldWidth = Math.max(1, width);
        this.worldHeight = Math.max(1, height);
        clampFloatView();
    }

    /** Places the view's top-left corner at a world cell, clamped to the world. */
    public void moveTo(int viewX, int viewY) {
        this.viewXf = viewX;
        this.viewYf = viewY;
        clampFloatView();
        glideT = 1.0;
    }

    /** Converts a fractional view origin to integers after clamping. */
    private void clampFloatView() {
        double cx = clampAxisF(viewXf, viewWidth, worldWidth);
        double cy = clampAxisF(viewYf, viewHeight, worldHeight);
        viewXf = cx;
        viewYf = cy;
        viewX = (int) Math.round(viewXf);
        viewY = (int) Math.round(viewYf);
    }

    private static double clampAxisF(double position, int view, int world) {
        if (world <= view) {
            return (world - view) / 2.0;
        }
        return Math.max(0, Math.min(world - view, position));
    }

    /**
     * Smoothly centers on a world cell over {@code duration} seconds.
     * Call {@link #update} each frame to advance.
     */
    public void glideToCenter(int worldX, int worldY, double duration, Interpolation easing) {
        this.glideDuration = Math.max(0.001, duration);
        this.glideEasing = easing;
        this.glideStartX = viewXf;
        this.glideStartY = viewYf;
        this.glideTargetX = clampAxisF(worldX - viewWidth / 2.0, viewWidth, worldWidth);
        this.glideTargetY = clampAxisF(worldY - viewHeight / 2.0, viewHeight, worldHeight);
        this.glideT = 0.0;
    }

    /** Advances an in-progress glide. Safe to call every frame. */
    public void update(double dt) {
        if (glideT >= 1.0) {
            return;
        }
        glideT = Math.min(1.0, glideT + dt / glideDuration);
        double e = glideEasing.apply(glideT);
        viewXf = glideStartX + (glideTargetX - glideStartX) * e;
        viewYf = glideStartY + (glideTargetY - glideStartY) * e;
        clampFloatView();
    }

    /** Fractional view origin; use this for sub-cell-accurate placement. */
    public double viewXf() {
        return viewXf;
    }

    public double viewYf() {
        return viewYf;
    }

    public void moveBy(int dx, int dy) {
        moveTo(viewX + dx, viewY + dy);
    }

    /** Centers the view on a world cell, clamped to the world bounds. */
    public void centerOn(int worldX, int worldY) {
        moveTo(worldX - viewWidth / 2, worldY - viewHeight / 2);
    }

    /**
     * Dead-zone follow: the view stays put while the target is inside the inner
     * margin, and scrolls only when it nears the edge. This avoids the whole
     * screen jumping on every step.
     */
    /**
     * Like {@link #follow} but takes fractional world coordinates and eases the
     * view toward its target instead of snapping. Call every frame or tick with
     * that step's delta; {@code responsiveness} is how fast the view catches up
     * (higher is snappier, ~10–20 feels smooth in a real-time game).
     */
    public void followSmooth(double worldX, double worldY, int marginX, int marginY,
                             double responsiveness, double dt) {
        double targetX = viewXf;
        double targetY = viewYf;

        double left = viewXf + marginX;
        double right = viewXf + viewWidth - marginX - 1;
        if (worldX < left) {
            targetX = worldX - marginX;
        } else if (worldX > right) {
            targetX = worldX - viewWidth + marginX + 1;
        }

        double top = viewYf + marginY;
        double bottom = viewYf + viewHeight - marginY - 1;
        if (worldY < top) {
            targetY = worldY - marginY;
        } else if (worldY > bottom) {
            targetY = worldY - viewHeight + marginY + 1;
        }

        double k = 1.0 - Math.exp(-Math.max(0.001, responsiveness) * Math.max(0.0, dt));
        viewXf += (targetX - viewXf) * k;
        viewYf += (targetY - viewYf) * k;
        clampFloatView();
    }

    public void follow(int worldX, int worldY, int marginX, int marginY) {
        int nx = viewX;
        int ny = viewY;

        int left = viewX + marginX;
        int right = viewX + viewWidth - marginX - 1;
        if (worldX < left) {
            nx = worldX - marginX;
        } else if (worldX > right) {
            nx = worldX - viewWidth + marginX + 1;
        }

        int top = viewY + marginY;
        int bottom = viewY + viewHeight - marginY - 1;
        if (worldY < top) {
            ny = worldY - marginY;
        } else if (worldY > bottom) {
            ny = worldY - viewHeight + marginY + 1;
        }

        moveTo(nx, ny);
    }

    public int viewX() {
        return viewX;
    }

    public int viewY() {
        return viewY;
    }

    public int viewWidth() {
        return viewWidth;
    }

    public int viewHeight() {
        return viewHeight;
    }

    public int screenX(int worldX) {
        return worldX - viewX;
    }

    public int screenY(int worldY) {
        return worldY - viewY;
    }

    public int worldX(int screenX) {
        return screenX + viewX;
    }

    public int worldY(int screenY) {
        return screenY + viewY;
    }

    public boolean isVisible(int worldX, int worldY) {
        return worldX >= viewX && worldX < viewX + viewWidth
                && worldY >= viewY && worldY < viewY + viewHeight;
    }

    public Rect visibleWorldRect() {
        return new Rect(viewX, viewY, viewWidth, viewHeight);
    }

    public int worldWidth() {
        return worldWidth;
    }

    public int worldHeight() {
        return worldHeight;
    }

    private void clampView() {
        viewX = clampAxis(viewX, viewWidth, worldWidth);
        viewY = clampAxis(viewY, viewHeight, worldHeight);
    }

    private static int clampAxis(int position, int view, int world) {
        if (world <= view) {
            return (world - view) / 2;
        }
        return Math.max(0, Math.min(world - view, position));
    }
}
