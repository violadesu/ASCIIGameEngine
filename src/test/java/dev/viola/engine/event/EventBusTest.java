package dev.viola.engine.event;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class EventBusTest {

    @Test
    void deliversToHandlerOfExactType() {
        EventBus bus = new EventBus();
        AtomicInteger hits = new AtomicInteger();
        bus.on(KeyEvent.class, e -> hits.incrementAndGet());

        bus.emit(KeyEvent.of(KeyType.ENTER));

        assertEquals(1, hits.get());
    }

    @Test
    void supertypeHandlerReceivesSubtypes() {
        EventBus bus = new EventBus();
        AtomicInteger hits = new AtomicInteger();
        bus.on(Event.class, e -> hits.incrementAndGet());

        bus.emit(KeyEvent.of(KeyType.ENTER));
        bus.emit(new ResizeEvent(80, 24));

        assertEquals(2, hits.get());
    }

    @Test
    void handlerReceivesTheSameEventInstance() {
        EventBus bus = new EventBus();
        AtomicReference<Event> seen = new AtomicReference<>();
        bus.on(KeyEvent.class, seen::set);

        KeyEvent event = KeyEvent.of(KeyType.RIGHT);
        bus.emit(event);

        assertSame(event, seen.get());
    }

    @Test
    void closingSubscriptionStopsDelivery() {
        EventBus bus = new EventBus();
        AtomicInteger hits = new AtomicInteger();
        EventBus.Subscription sub = bus.on(KeyEvent.class, e -> hits.incrementAndGet());

        bus.emit(KeyEvent.of(KeyType.UP));
        sub.close();
        bus.emit(KeyEvent.of(KeyType.DOWN));

        assertEquals(1, hits.get());
    }
}
