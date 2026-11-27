package dev.viola.engine.core.camera;
import dev.viola.engine.core.*;

/** Easing curves for smooth movement. Input and output are both 0..1. */
public enum Interpolation {
    /** Constant speed: t maps straight through. */
    LINEAR {
        @Override
        public double apply(double t) {
            return t;
        }
    },
    /** Slow start and slow end, fast in the middle. */
    EASE_IN_OUT {
        @Override
        public double apply(double t) {
            double clamped = Math.max(0, Math.min(1, t));
            return clamped < 0.5
                    ? 2 * clamped * clamped
                    : 1 - Math.pow(-2 * clamped + 2, 2) / 2;
        }
    };

    public abstract double apply(double t);
}
