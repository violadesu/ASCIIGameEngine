package dev.viola.engine.core;
import dev.viola.engine.core.grid.*;
import dev.viola.engine.core.camera.*;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InterpolationTest {

    @Test
    void linearIsIdentity() {
        assertEquals(0.0, Interpolation.LINEAR.apply(0.0), 1e-9);
        assertEquals(0.5, Interpolation.LINEAR.apply(0.5), 1e-9);
        assertEquals(1.0, Interpolation.LINEAR.apply(1.0), 1e-9);
    }

    @Test
    void easeInOutHitsTheEndpoints() {
        assertEquals(0.0, Interpolation.EASE_IN_OUT.apply(0.0), 1e-9);
        assertEquals(0.5, Interpolation.EASE_IN_OUT.apply(0.5), 1e-9);
        assertEquals(1.0, Interpolation.EASE_IN_OUT.apply(1.0), 1e-9);
    }

    @Test
    void easeInOutIsSlowAtTheEnds() {
        assertTrue(Interpolation.EASE_IN_OUT.apply(0.25) < 0.25, "slow start");
        assertTrue(Interpolation.EASE_IN_OUT.apply(0.75) > 0.75, "slow end");
    }

    @Test
    void valuesAreClamped() {
        assertEquals(0.0, Interpolation.EASE_IN_OUT.apply(-1.0), 1e-9);
        assertEquals(1.0, Interpolation.EASE_IN_OUT.apply(2.0), 1e-9);
    }
}
