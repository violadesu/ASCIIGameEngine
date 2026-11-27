package dev.viola.engine.render;

import dev.viola.engine.core.grid.Grid;

/**
 * Presents a finished {@link Grid} to some output surface. Implementations are
 * free to diff into an ANSI terminal, blit sprites through OpenGL, or anything
 * else. The engine core never knows which one is in use.
 */
public interface GridRenderer {

    void present(Grid grid);
}
