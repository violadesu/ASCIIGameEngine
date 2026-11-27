package dev.viola.engine.ui;

import dev.viola.engine.core.Color;

/** Central palette for every UI element. */
public final class Theme {

    public static final Theme DEFAULT = new Theme(
            Color.BLACK,        // background
            Color.WHITE,        // text
            Color.GRAY,         // border / frame
            Color.CYAN,         // accent (titles, active labels)
            Color.YELLOW,       // highlight (selected option, prompts)
            Color.DARK_GRAY);   // dim

    private final Color background;
    private final Color text;
    private final Color border;
    private final Color accent;
    private final Color highlight;
    private final Color dim;

    public Theme(Color background, Color text, Color border,
                 Color accent, Color highlight, Color dim) {
        this.background = background;
        this.text = text;
        this.border = border;
        this.accent = accent;
        this.highlight = highlight;
        this.dim = dim;
    }

    public Color background() {
        return background;
    }

    public Color text() {
        return text;
    }

    public Color border() {
        return border;
    }

    public Color accent() {
        return accent;
    }

    public Color highlight() {
        return highlight;
    }

    public Color dim() {
        return dim;
    }
}
