package dev.viola.engine.ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Splits a list of lines into fixed-size pages and tracks the current page.
 * Shared by {@link Prompt} and {@link DialogueBox}.
 */
public final class Pager {

    private final List<List<String>> pages;
    private int index;

    public Pager(List<String> lines, int linesPerPage) {
        int perPage = Math.max(1, linesPerPage);
        List<List<String>> built = new ArrayList<>();
        if (lines.isEmpty()) {
            built.add(List.of());
        } else {
            for (int start = 0; start < lines.size(); start += perPage) {
                int end = Math.min(start + perPage, lines.size());
                built.add(List.copyOf(lines.subList(start, end)));
            }
        }
        this.pages = List.copyOf(built);
    }

    public List<String> current() {
        return pages.get(index);
    }

    public int count() {
        return pages.size();
    }

    /** Zero-based page index. */
    public int index() {
        return index;
    }

    /** One-based page number for display. */
    public int displayIndex() {
        return index + 1;
    }

    public boolean isFirst() {
        return index == 0;
    }

    public boolean isLast() {
        return index == pages.size() - 1;
    }

    public boolean hasNext() {
        return index < pages.size() - 1;
    }

    /** Advances one page; returns false if already on the last page. */
    public boolean next() {
        if (!hasNext()) {
            return false;
        }
        index++;
        return true;
    }

    /** Moves back one page; returns false if already on the first page. */
    public boolean previous() {
        if (index == 0) {
            return false;
        }
        index--;
        return true;
    }

    public void reset() {
        index = 0;
    }
}
