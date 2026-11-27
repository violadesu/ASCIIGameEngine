package dev.viola.engine.game.ticker;

import java.util.function.DoubleConsumer;

/**
 * Decides how simulation steps are driven from the frame clock. This is the
 * seam that lets the same engine serve turn-based and real-time games.
 */
public interface Ticker {

    /**
     * @param frameDelta seconds since the previous frame
     * @param update     the simulation step; may be called zero or more times
     */
    void tick(double frameDelta, DoubleConsumer update);
}
