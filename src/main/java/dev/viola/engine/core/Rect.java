package dev.viola.engine.core;

/** Integer rectangle. {@code right()} and {@code bottom()} are exclusive. */
public record Rect(int x, int y, int w, int h) {

    public int right() {
        return x + w;
    }

    public int bottom() {
        return y + h;
    }

    public boolean contains(int px, int py) {
        return px >= x && px < right() && py >= y && py < bottom();
    }

    public Rect inset(int d) {
        return new Rect(x + d, y + d, Math.max(0, w - 2 * d), Math.max(0, h - 2 * d));
    }

    public Rect intersect(Rect o) {
        int nx = Math.max(x, o.x);
        int ny = Math.max(y, o.y);
        int nr = Math.min(right(), o.right());
        int nb = Math.min(bottom(), o.bottom());
        return new Rect(nx, ny, Math.max(0, nr - nx), Math.max(0, nb - ny));
    }

    /** Centered rectangle of the given size within this one. */
    public Rect centered(int cw, int ch) {
        return new Rect(x + (w - cw) / 2, y + (h - ch) / 2, cw, ch);
    }
}
