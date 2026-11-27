package dev.viola.engine.game.ticker;

import java.util.function.DoubleConsumer;

/** One update per frame with the frame's own delta. Good for simple real-time. */
public final class VariableTicker implements Ticker {

    @Override
    public void tick(double frameDelta, DoubleConsumer update) {
        update.accept(frameDelta);
    }
}
