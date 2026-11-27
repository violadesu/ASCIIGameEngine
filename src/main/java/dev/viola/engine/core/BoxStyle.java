package dev.viola.engine.core;

/** Glyphs used to draw a rectangular frame. */
public record BoxStyle(int topLeft, int topRight, int bottomLeft, int bottomRight,
                       int horizontal, int vertical) {

    public static final BoxStyle SINGLE =
            new BoxStyle('┌', '┐', '└', '┘', '─', '│');
    public static final BoxStyle DOUBLE =
            new BoxStyle('╔', '╗', '╚', '╝', '═', '║');
    public static final BoxStyle ROUNDED =
            new BoxStyle('╭', '╮', '╰', '╯', '─', '│');

    public static BoxStyle ascii() {
        return new BoxStyle('+', '+', '+', '+', '-', '|');
    }
}
