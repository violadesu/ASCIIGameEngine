package dev.viola.engine.ui;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;
import dev.viola.engine.core.TextWidth;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.event.KeyType;
import dev.viola.engine.scene.Scene;

import java.util.List;

/**
 * An Undertale-style dialogue bar drawn on the UI layer (fixed scale). Enter /
 * Space / Right / PageDown advances; the last page dismisses. Esc closes.
 */
public final class DialogueBox extends Scene {

    public enum Anchor { TOP, BOTTOM }

    private static final int BAR_HEIGHT = 8;
    private static final int MARGIN = 1;
    private static final String MORE_MARKER = "v";
    private static final String CLOSE_MARKER = "x";

    private final Anchor anchor;
    private final Rect fixedRect;
    private final Rect container;
    private final String speaker;
    private final List<String> lines;
    private final Theme theme;

    private Pager pager;
    private int pageSize = -1;

    public DialogueBox(String speaker, List<String> lines) {
        this(Anchor.BOTTOM, null, null, speaker, lines);
    }

    public DialogueBox(Anchor anchor, String speaker, List<String> lines) {
        this(anchor, null, null, speaker, lines);
    }

    public static DialogueBox at(Rect rect, String speaker, List<String> lines) {
        return new DialogueBox(Anchor.BOTTOM, rect, null, speaker, lines);
    }

    public static DialogueBox in(Rect container, String speaker, List<String> lines) {
        return new DialogueBox(Anchor.BOTTOM, null, container, speaker, lines);
    }

    private DialogueBox(Anchor anchor, Rect fixedRect, Rect container,
                        String speaker, List<String> lines) {
        this.anchor = anchor;
        this.fixedRect = fixedRect;
        this.container = container;
        this.speaker = speaker;
        this.lines = List.copyOf(lines);
        this.theme = Theme.DEFAULT;
    }

    @Override
    public void render(Grid grid, double dt) {
        // UI-only scene.
    }

    @Override
    public void renderUi(Grid ui, double dt) {
        Rect rect = rectFor(ui);
        int available = Math.max(1, rect.h() - 3);
        if (pager == null || pageSize != available) {
            pager = new Pager(lines, available);
            pageSize = available;
        }

        new Box(rect).theme(theme).title(speaker).draw(ui);

        int ly = rect.y() + 1;
        int textLimit = rect.bottom() - 1;
        for (String line : pager.current()) {
            if (ly >= textLimit) {
                break;
            }
            ui.drawText(rect.x() + 2, ly++, line, theme.text(), theme.background());
        }

        String marker = pager.isLast() ? CLOSE_MARKER : MORE_MARKER;
        ui.drawTextCentered(rect, rect.bottom() - 2, marker, theme.highlight(), theme.background());

        if (pager.count() > 1) {
            String indicator = pager.displayIndex() + "/" + pager.count();
            int ix = rect.right() - 2 - TextWidth.ofString(indicator);
            ui.drawText(ix, rect.bottom() - 2, indicator, theme.dim(), theme.background());
        }
    }

    private Rect rectFor(Grid ui) {
        if (fixedRect != null) {
            return fixedRect;
        }
        Rect bounds = container != null ? container : ui.bounds();
        int w = Math.max(10, bounds.w() - 2 * MARGIN);
        int h = Math.min(BAR_HEIGHT, Math.max(4, bounds.h() - 2));
        int y = anchor == Anchor.TOP
                ? bounds.y() + MARGIN
                : bounds.y() + bounds.h() - MARGIN - h;
        return new Rect(bounds.x() + MARGIN, y, w, h);
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        if (event.is(KeyType.ESCAPE)) {
            ctx.scenes().pop();
            return true;
        }
        if (event.is(KeyType.LEFT) || event.is(KeyType.PAGE_UP)) {
            if (pager != null) {
                pager.previous();
            }
            return true;
        }
        if (event.is(KeyType.ENTER) || event.is(KeyType.RIGHT) || event.is(KeyType.PAGE_DOWN)
                || event.isChar(' ')) {
            if (pager != null && !pager.isLast()) {
                pager.next();
            } else {
                ctx.scenes().pop();
            }
            return true;
        }
        return true;
    }
}
