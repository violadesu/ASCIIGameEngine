package dev.viola.engine.game.ticker;

import java.util.function.DoubleConsumer;

/**
 * Fixed-timestep accumulator. Simulation sees a constant delta regardless of
 * frame timing, which keeps physics stable. Long frames are clamped so a hitch
 * does not trigger a spiral of death.
 */
public final class FixedStepTicker implements Ticker {

    private static final double MAX_FRAME = 0.25;

    private final double step;
    private double accumulator;
    private int stepsThisFrame;

    public FixedStepTicker(double stepSeconds) {
        this.step = Math.max(1e-4, stepSeconds);
    }

    @Override
    public void tick(double frameDelta, DoubleConsumer update) {
        accumulator += Math.min(Math.max(0, frameDelta), MAX_FRAME);
        stepsThisFrame = 0;
        while (accumulator >= step) {
            update.accept(step);
            accumulator -= step;
            stepsThisFrame++;
        }
    }

    /** Length of one simulation step in seconds. */
    public double step() {
        return step;
    }

    /** Fraction of the next step already elapsed, in 0..1. For render interpolation. */
    public double alpha() {
        return accumulator / step;
    }

    public int stepsThisFrame() {
        return stepsThisFrame;
    }
}
