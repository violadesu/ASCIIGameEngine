package dev.viola.engine.game;
import dev.viola.engine.game.ticker.*;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TickerTest {

    @Test
    void variableTickerCallsUpdateOnce() {
        VariableTicker ticker = new VariableTicker();
        AtomicInteger calls = new AtomicInteger();

        ticker.tick(0.016, dt -> calls.incrementAndGet());

        assertEquals(1, calls.get());
    }

    @Test
    void fixedStepAccumulatesAcrossFrames() {
        FixedStepTicker ticker = new FixedStepTicker(0.1);
        List<Double> steps = new ArrayList<>();

        ticker.tick(0.05, steps::add);
        assertEquals(0, steps.size(), "0.05 is below one step");

        ticker.tick(0.06, steps::add);
        assertEquals(1, steps.size());
        assertEquals(0.1, steps.get(0), 1e-9);
    }

    @Test
    void fixedStepRunsMultipleStepsForLongFrame() {
        FixedStepTicker ticker = new FixedStepTicker(0.1);
        AtomicInteger calls = new AtomicInteger();

        ticker.tick(0.25, dt -> calls.incrementAndGet());

        assertEquals(2, calls.get(), "0.25s fits two 0.1s steps");
    }

    @Test
    void fixedStepClampsRunawayFrame() {
        FixedStepTicker ticker = new FixedStepTicker(0.1);
        AtomicInteger calls = new AtomicInteger();

        ticker.tick(10.0, dt -> calls.incrementAndGet());

        assertEquals(2, calls.get(), "10s frame clamps to 0.25s = 2 steps");
    }

    @Test
    void turnTickerNeverUpdatesAutomatically() {
        TurnTicker ticker = new TurnTicker();
        AtomicInteger calls = new AtomicInteger();

        ticker.tick(1.0, dt -> calls.incrementAndGet());

        assertEquals(0, calls.get());
    }
}
