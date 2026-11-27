package dev.viola.engine.core;

/**
 * 24-bit RGB color. Immutable value object; rendered as an ANSI truecolor
 * escape sequence.
 */
public record Color(int r, int g, int b) {

    public static final Color BLACK = new Color(0, 0, 0);
    public static final Color WHITE = new Color(230, 230, 230);
    public static final Color GRAY = new Color(140, 140, 140);
    public static final Color DARK_GRAY = new Color(70, 70, 70);
    public static final Color RED = new Color(220, 70, 70);
    public static final Color GREEN = new Color(90, 200, 90);
    public static final Color YELLOW = new Color(230, 200, 80);
    public static final Color BLUE = new Color(90, 140, 230);
    public static final Color CYAN = new Color(90, 210, 210);
    public static final Color MAGENTA = new Color(210, 100, 200);
    public static final Color ORANGE = new Color(230, 150, 60);

    public Color {
        r = clamp(r);
        g = clamp(g);
        b = clamp(b);
    }

    public static Color rgb(int r, int g, int b) {
        return new Color(r, g, b);
    }

    /** Multiply brightness, useful for deriving shades from a base palette. */
    public Color scale(double factor) {
        return new Color((int) (r * factor), (int) (g * factor), (int) (b * factor));
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }
}
