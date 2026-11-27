package dev.viola.engine.game;

import dev.viola.engine.core.grid.Grid;
import dev.viola.engine.event.TickEvent;
import dev.viola.engine.scene.Scene;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TickEventTest {

    @Test
    void emitsOneTickEventPerSimulationStep() {
        Game game = new Game(10, 10);
        List<TickEvent> events = new ArrayList<>();
        game.bus().on(TickEvent.class, events::add);
        game.setTicksPerSecond(60);
        game.start(new Scene() {
            @Override
            public void render(Grid grid, double dt) {
            }
        });

        game.tick(0.01); // below one step
        assertEquals(0, events.size());

        game.tick(0.01); // accumulator 0.02 -> one step
        assertEquals(1, events.size());
        assertEquals(1.0 / 60.0, events.get(0).delta(), 1e-9);
        assertEquals(1, events.get(0).tick());

        game.tick(1.0 / 60.0);
        assertEquals(2, events.size());
        assertEquals(2, events.get(1).tick());
    }
}
