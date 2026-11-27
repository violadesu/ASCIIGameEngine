package dev.viola.engine.ui;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.core.Rect;
import dev.viola.engine.core.TextWidth;
import dev.viola.engine.event.KeyEvent;
import dev.viola.engine.scene.Scene;

import java.util.List;

/**
 * A modal prompt drawn on the UI layer, so it never scales with the game
 * viewport. Title, paged body, selectable options, no shadow.
 */
public final class Prompt extends Scene {

    private final Rect fixedRect;
    private final Rect container;
    private final String title;
    private final List<String> content;
    private final List<String> options;
    private final Theme theme;

    private java.util.function.Consumer<Integer> onSelect;
    private Pager pager;
    private int pageSize = -1;
    private int selected;

    /** Called with the chosen option index after the prompt closes. */
    public Prompt onSelect(java.util.function.Consumer<Integer> callback) {
        this.onSelect = callback;
        return this;
    }

    public Prompt(String title, List<String> lines, List<String> options) {
        this(null, null, title, lines, options, Theme.DEFAULT);
    }

    public Prompt(Rect fixedRect, String title, List<String> lines, List<String> options) {
        this(fixedRect, null, title, lines, options, Theme.DEFAULT);
    }

    public static Prompt in(Rect container, String title, List<String> lines, List<String> options) {
        return new Prompt(null, container, title, lines, options, Theme.DEFAULT);
    }

    private Prompt(Rect fixedRect, Rect container, String title,
                   List<String> lines, List<String> options, Theme theme) {
        this.fixedRect = fixedRect;
        this.container = container;
        this.title = title;
        this.content = List.copyOf(lines);
        this.options = List.copyOf(options);
        this.theme = theme;
    }

    @Override
    public void render(Grid grid, double dt) {
        // UI-only scene; nothing is drawn into the game viewport.
    }

    @Override
    public void renderUi(Grid ui, double dt) {
        Rect rect = rectFor(ui);
        int available = Math.max(1, rect.h() - 3 - options.size());
        if (pager == null || pageSize != available) {
            pager = new Pager(content, available);
            pageSize = available;
        }

        new Box(rect).theme(theme).title(title).draw(ui);

        int ly = rect.y() + 1;
        int textLimit = rect.bottom() - 1;
        for (String line : pager.current()) {
            if (ly >= textLimit) {
                break;
            }
            ui.drawText(rect.x() + 2, ly++, line, theme.text(), theme.background());
        }

        int optionY = rect.bottom() - 2 - options.size();
        for (int i = 0; i < options.size(); i++) {
            boolean active = i == selected;
            String text = (active ? "> " : "  ") + options.get(i);
            ui.drawText(rect.x() + 2, optionY + i, text,
                    active ? theme.highlight() : theme.dim(), theme.background());
        }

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

        int contentW = TextWidth.ofString(title) + 2;
        for (String line : content) {
            contentW = Math.max(contentW, TextWidth.ofString(line));
        }
        for (String option : options) {
            contentW = Math.max(contentW, TextWidth.ofString(option) + 2);
        }
        int w = Math.min(contentW + 6, Math.max(8, bounds.w() - 4));

        int desiredH = content.size() + options.size() + 4;
        int maxH = Math.max(6, bounds.h() - 4);
        int h = Math.min(desiredH, maxH);

        int x = bounds.x() + Math.max(0, (bounds.w() - w) / 2);
        int y = bounds.y() + Math.max(0, (bounds.h() - h) / 2);
        return new Rect(x, y, w, h);
    }

    @Override
    public boolean handleKey(KeyEvent event) {
        switch (event.type) {
            case PAGE_DOWN -> {
                if (pager != null) {
                    pager.next();
                }
            }
            case PAGE_UP -> {
                if (pager != null) {
                    pager.previous();
                }
            }
            case UP -> moveOption(-1);
            case DOWN -> moveOption(1);
            case ENTER -> {
                int chosen = selected;
                ctx.scenes().pop();
                if (onSelect != null) {
                    onSelect.accept(chosen);
                }
            }
            case ESCAPE -> ctx.scenes().pop();
            default -> {
                // Modal: swallow everything else.
            }
        }
        return true;
    }

    private void moveOption(int delta) {
        if (options.isEmpty()) {
            return;
        }
        selected = (selected + delta + options.size()) % options.size();
    }
}
