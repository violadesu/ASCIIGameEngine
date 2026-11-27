package dev.viola.engine.event;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * Minimal synchronous publish/subscribe bus. Handlers registered for a supertype
 * receive subtypes too, so {@code on(Event.class)} sees everything.
 */
public final class EventBus {

    private static final Logger log = LogManager.getLogger(EventBus.class);

    public interface Subscription extends AutoCloseable {
        @Override
        void close();
    }

    private final Map<Class<?>, List<Consumer<?>>> handlers = new LinkedHashMap<>();

    public <T extends Event> Subscription on(Class<T> type, Consumer<T> handler) {
        // Copy-on-write: emit runs every tick, so iteration must not allocate a
        // defensive copy of the handler list each time.
        List<Consumer<?>> list = handlers.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>());
        list.add(handler);
        return () -> list.remove(handler);
    }

    @SuppressWarnings("unchecked")
    public void emit(Event event) {
        if (log.isTraceEnabled()) {
            // TickEvent fires at the simulation rate; keep it at trace level.
            log.trace("Event emitted: {}", event);
        }
        for (Map.Entry<Class<?>, List<Consumer<?>>> entry : handlers.entrySet()) {
            if (!entry.getKey().isInstance(event)) {
                continue;
            }
            for (Consumer<?> handler : entry.getValue()) {
                ((Consumer<Event>) handler).accept(event);
            }
        }
    }

    public void clear() {
        handlers.clear();
    }
}
