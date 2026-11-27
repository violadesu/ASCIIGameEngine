package dev.viola.engine.game.ticker;

import java.util.function.DoubleConsumer;

/**
 * Never advances on its own. Simulation is driven by events (a key press, a turn
 * end), which is the natural model for turn-based games.
 */
public final class TurnTicker implements Ticker {

    @Override
    public void tick(double frameDelta, DoubleConsumer update) {
        // Intentionally empty: turns advance when the game says so.
    }
}
